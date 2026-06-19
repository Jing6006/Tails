package org.lj.tails.service.Impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.lj.tails.exception.BusinessException;
import org.lj.tails.mapper.AttendanceConfigMapper;
import org.lj.tails.mapper.AttendanceMapper;
import org.lj.tails.mapper.StudentMapper;
import org.lj.tails.pojo.Attendance;
import org.lj.tails.pojo.AttendanceCheckRequest;
import org.lj.tails.pojo.AttendanceConfig;
import org.lj.tails.pojo.PageResult;
import org.lj.tails.pojo.Student;
import org.lj.tails.service.AmapService;
import org.lj.tails.service.AttendanceService;
import org.lj.tails.utils.GeoUtils;
import org.lj.tails.utils.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class AttendanceServiceImpl implements AttendanceService {

    private static final String ATTENDANCE_STATS_KEY = "attendance:stats:";
    private static final String ATTENDANCE_CONFIG_KEY = "attendance:config";
    private static final long CACHE_EXPIRE_HOURS = 24;
    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");

    @Autowired
    private AttendanceMapper attendanceMapper;
    @Autowired
    private StudentMapper studentMapper;
    @Autowired
    private AttendanceConfigMapper attendanceConfigMapper;
    @Autowired
    private AmapService amapService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private String getTodayStatsKey() {
        return ATTENDANCE_STATS_KEY + LocalDate.now();
    }

    private void initTodayStatsIfNeeded() {
        String key = getTodayStatsKey();
        if (!Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            LocalDate today = LocalDate.now();
            long totalStudents = studentMapper.count();
            int checkInCount = attendanceMapper.countCheckInByDate(today);
            int checkOutCount = attendanceMapper.countCheckOutByDate(today);

            Map<String, Object> initData = new HashMap<>();
            initData.put("checkInCount", checkInCount);
            initData.put("checkOutCount", checkOutCount);
            initData.put("totalStudents", totalStudents);
            redisTemplate.opsForHash().putAll(key, initData);
            redisTemplate.expire(key, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
        }
    }

    @Override
    public void checkAction(AttendanceCheckRequest request) {
        if (request == null || request.getStudentId() == null) {
            throw new BusinessException("学员信息不能为空");
        }

        Integer studentId = request.getStudentId();
        Student student = studentMapper.getById(studentId);
        if (student == null) {
            throw new BusinessException("学员不存在");
        }

        AttendanceConfig config = getAttendanceConfig();
        String actionType = resolveActionType(request.getType());

        LocalDate today = LocalDate.now();
        Attendance attendance = attendanceMapper.findByStudentIdAndDate(studentId, today);
        LocationCheckResult locationCheck = checkLocationRule(config, request, actionType);
        String checkAddress = resolveCheckAddress(config, request);

        initTodayStatsIfNeeded();
        String statsKey = getTodayStatsKey();

        if ("IN".equals(actionType)) {
            if (attendance != null && attendance.getCheckInTime() != null) {
                throw new BusinessException("今日已签到，请勿重复提交");
            }

            Attendance next = new Attendance();
            next.setStudentId(studentId);
            next.setStudentName(student.getName() == null ? "未知学员" : student.getName());
            next.setClazzName(student.getClazzName());
            next.setAttendanceDate(today);
            next.setCheckInTime(LocalDateTime.now());
            next.setCheckInLongitude(request.getLongitude());
            next.setCheckInLatitude(request.getLatitude());
            next.setCheckInAddress(checkAddress);
            next.setCheckInDistance(locationCheck.distanceMeters);
            next.setCheckInResult(locationCheck.resultText);
            attendanceMapper.insert(next);
            redisTemplate.opsForHash().increment(statsKey, "checkInCount", 1);
            return;
        }

        if (attendance == null || attendance.getCheckInTime() == null) {
            throw new BusinessException("今日尚未签到，不能直接签退");
        }
        if (attendance.getCheckOutTime() != null) {
            throw new BusinessException("今日已签退，请勿重复提交");
        }

        redisTemplate.opsForHash().increment(statsKey, "checkOutCount", 1);
        attendance.setCheckOutTime(LocalDateTime.now());
        attendance.setCheckOutLongitude(request.getLongitude());
        attendance.setCheckOutLatitude(request.getLatitude());
        attendance.setCheckOutAddress(checkAddress);
        attendance.setCheckOutDistance(locationCheck.distanceMeters);
        attendance.setCheckOutResult(locationCheck.resultText);
        attendanceMapper.updateCheckOutTime(attendance);
    }

    @Override
    public Attendance getTodayStatus(Integer studentId) {
        return attendanceMapper.findByStudentIdAndDate(studentId, LocalDate.now());
    }

    @Override
    public PageResult page(Integer page, Integer pageSize, String name, LocalDate date) {
        PageHelper.startPage(page, pageSize);
        List<Attendance> list = attendanceMapper.list(name, date);
        Page<Attendance> pageResult = (Page<Attendance>) list;
        return new PageResult(pageResult.getTotal(), pageResult.getResult());
    }

    @Override
    public Map<String, Object> getMonthlyStats(Long studentId, String month) {
        Map<String, Object> result = new HashMap<>();
        Student student = studentMapper.getById(studentId.intValue());
        result.put("className", student != null ? student.getClazzName() : "未知班级");

        Integer checkCount = attendanceMapper.countMonthAttendance(studentId, month);
        int count = checkCount == null ? 0 : checkCount;
        result.put("checkCount", count);

        String currentMonth = MONTH_FORMATTER.format(LocalDate.now());
        int totalDays = month.equals(currentMonth) ? LocalDate.now().getDayOfMonth() : 22;
        result.put("absentCount", Math.max(0, totalDays - count));
        result.put("monthlyStats", attendanceMapper.getMonthlyDetail(studentId, month));
        return result;
    }

    @Override
    public PageResult getAllMonthlyStats(int page, int pageSize, String name, String month) {
        PageHelper.startPage(page, pageSize);
        List<Map<String, Object>> list = attendanceMapper.getAllMonthlyStats(name, month);
        Page<Map<String, Object>> pageResult = (Page<Map<String, Object>>) list;
        return new PageResult(pageResult.getTotal(), pageResult.getResult());
    }

    @Override
    public Map<String, Object> getTodayStats() {
        String key = getTodayStatsKey();
        Map<Object, Object> cacheData = redisTemplate.opsForHash().entries(key);
        if (cacheData == null || cacheData.isEmpty()) {
            initTodayStatsIfNeeded();
            cacheData = redisTemplate.opsForHash().entries(key);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("checkInCount", Integer.parseInt(cacheData.get("checkInCount").toString()));
        result.put("checkOutCount", Integer.parseInt(cacheData.get("checkOutCount").toString()));
        result.put("totalStudents", Long.parseLong(cacheData.get("totalStudents").toString()));
        result.put("date", LocalDate.now().toString());
        return result;
    }

    @Override
    public Map<String, Object> getClassTodayStats(Integer clazzId) {
        if (clazzId == null) {
            throw new BusinessException("当前账号未绑定班级，无法查看班级考勤数据");
        }

        LocalDate today = LocalDate.now();
        int totalStudents = studentMapper.countByClazzId(clazzId);
        int checkInCount = attendanceMapper.countCheckInByClazzAndDate(clazzId, today);
        int checkOutCount = attendanceMapper.countCheckOutByClazzAndDate(clazzId, today);

        Map<String, Object> result = new HashMap<>();
        result.put("clazzId", clazzId);
        result.put("totalStudents", totalStudents);
        result.put("checkInCount", checkInCount);
        result.put("checkOutCount", checkOutCount);
        result.put("pendingCheckInCount", Math.max(0, totalStudents - checkInCount));
        result.put("pendingCheckOutCount", Math.max(0, checkInCount - checkOutCount));
        result.put("attendanceRate", totalStudents == 0 ? 0D : Math.round(checkInCount * 1000D / totalStudents) / 10D);
        result.put("checkOutRate", checkInCount == 0 ? 0D : Math.round(checkOutCount * 1000D / checkInCount) / 10D);
        result.put("date", today.toString());
        return result;
    }

    private AttendanceConfig getAttendanceConfig() {
        AttendanceConfig config = attendanceConfigMapper.getConfig();
        if (config == null) {
            Object cached = redisUtil.getCacheObject(ATTENDANCE_CONFIG_KEY);
            if (cached instanceof AttendanceConfig) {
                return normalizeConfig((AttendanceConfig) cached);
            }
        }
        AttendanceConfig normalizedConfig = normalizeConfig(config);
        if (config != null) {
            redisUtil.setCacheObject(ATTENDANCE_CONFIG_KEY, normalizedConfig);
        }
        return normalizedConfig;
    }

    private AttendanceConfig normalizeConfig(AttendanceConfig config) {
        if (config == null) {
            config = new AttendanceConfig();
        }
        if (config.getWorkStartTime() == null || config.getWorkStartTime().trim().isEmpty()) {
            config.setWorkStartTime("09:00");
        }
        if (config.getWorkEndTime() == null || config.getWorkEndTime().trim().isEmpty()) {
            config.setWorkEndTime("18:00");
        }
        if (config.getSignMode() == null || config.getSignMode().trim().isEmpty()) {
            config.setSignMode("TIME");
        } else {
            config.setSignMode(config.getSignMode().trim().toUpperCase(Locale.ROOT));
        }
        if (config.getAllowedRadius() == null || config.getAllowedRadius() <= 0) {
            config.setAllowedRadius(100);
        }
        if (config.getMapProvider() == null || config.getMapProvider().trim().isEmpty()) {
            config.setMapProvider("AMAP");
        }
        return config;
    }

    private String resolveActionType(String type) {
        if (type == null) {
            throw new BusinessException("打卡类型不能为空");
        }
        String normalized = type.trim().toUpperCase(Locale.ROOT);
        if (!"IN".equals(normalized) && !"OUT".equals(normalized)) {
            throw new BusinessException("打卡类型不合法");
        }
        return normalized;
    }

    private LocationCheckResult checkLocationRule(AttendanceConfig config, AttendanceCheckRequest request, String actionType) {
        if (!"LOCATION".equalsIgnoreCase(config.getSignMode())) {
            return new LocationCheckResult(null, "时间签到");
        }
        if (request.getLatitude() == null || request.getLongitude() == null) {
            throw new BusinessException("位置签到需要先获取当前位置");
        }

        if (config.getLatitude() == null || config.getLongitude() == null) {
            throw new BusinessException("管理员尚未配置签到位置");
        }

        LocationCandidate bestLocation = chooseNearestLocation(request, config);
        request.setLongitude(bestLocation.longitude);
        request.setLatitude(bestLocation.latitude);

        int distance = bestLocation.distanceMeters;
        if (distance > config.getAllowedRadius()) {
            throw new BusinessException(("IN".equals(actionType) ? "签到" : "签退") + "位置不在允许范围内，当前距离 " + distance + " 米");
        }
        return new LocationCheckResult(distance, "位置正常");
    }

    private LocationCandidate chooseNearestLocation(AttendanceCheckRequest request, AttendanceConfig config) {
        double rawLongitude = request.getLongitude();
        double rawLatitude = request.getLatitude();
        String coordinateType = request.getCoordinateType() == null
                ? ""
                : request.getCoordinateType().trim().toUpperCase(Locale.ROOT);

        if ("GCJ02".equals(coordinateType) || "WGS84_TO_GCJ02".equals(coordinateType)) {
            int distance = GeoUtils.distanceMeters(rawLatitude, rawLongitude, config.getLatitude(), config.getLongitude());
            return new LocationCandidate(rawLongitude, rawLatitude, distance);
        }

        if ("WGS84".equals(coordinateType)) {
            GeoUtils.Coordinate converted = GeoUtils.wgs84ToGcj02(rawLongitude, rawLatitude);
            int distance = GeoUtils.distanceMeters(
                    converted.getLatitude(),
                    converted.getLongitude(),
                    config.getLatitude(),
                    config.getLongitude()
            );
            return new LocationCandidate(converted.getLongitude(), converted.getLatitude(), distance);
        }

        int rawDistance = GeoUtils.distanceMeters(rawLatitude, rawLongitude, config.getLatitude(), config.getLongitude());

        GeoUtils.Coordinate converted = GeoUtils.wgs84ToGcj02(rawLongitude, rawLatitude);
        int convertedDistance = GeoUtils.distanceMeters(
                converted.getLatitude(),
                converted.getLongitude(),
                config.getLatitude(),
                config.getLongitude()
        );

        if (convertedDistance < rawDistance) {
            return new LocationCandidate(converted.getLongitude(), converted.getLatitude(), convertedDistance);
        }
        return new LocationCandidate(rawLongitude, rawLatitude, rawDistance);
    }

    private String resolveCheckAddress(AttendanceConfig config, AttendanceCheckRequest request) {
        if (!"LOCATION".equalsIgnoreCase(config.getSignMode())) {
            return request.getAddress();
        }
        if (request.getAddress() != null && !request.getAddress().trim().isEmpty()) {
            return request.getAddress();
        }
        String address = amapService.reverseGeocode(request.getLongitude(), request.getLatitude());
        return address == null || address.trim().isEmpty() ? "已通过高德定位" : address;
    }

    private static class LocationCheckResult {
        private final Integer distanceMeters;
        private final String resultText;

        private LocationCheckResult(Integer distanceMeters, String resultText) {
            this.distanceMeters = distanceMeters;
            this.resultText = resultText;
        }
    }

    private static class LocationCandidate {
        private final double longitude;
        private final double latitude;
        private final int distanceMeters;

        private LocationCandidate(double longitude, double latitude, int distanceMeters) {
            this.longitude = longitude;
            this.latitude = latitude;
            this.distanceMeters = distanceMeters;
        }
    }
}
