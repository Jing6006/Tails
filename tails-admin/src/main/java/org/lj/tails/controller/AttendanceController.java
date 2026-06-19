package org.lj.tails.controller;

import org.lj.tails.mapper.AttendanceConfigMapper;
import org.lj.tails.exception.BusinessException;
import org.lj.tails.pojo.Attendance;
import org.lj.tails.pojo.AttendanceCheckRequest;
import org.lj.tails.pojo.AttendanceConfig;
import org.lj.tails.pojo.PageResult;
import org.lj.tails.pojo.Result;
import org.lj.tails.service.AmapService;
import org.lj.tails.service.AttendanceService;
import org.lj.tails.utils.CurrentHolder;
import org.lj.tails.utils.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

/**
 * 移动端考勤控制器，负责学员签到、考勤配置、考勤统计和考勤记录查询。
 */
@RestController
@RequestMapping("/mobile/attendance")
public class AttendanceController {

    private static final String ATTENDANCE_CONFIG_KEY = "attendance:config";

    @Autowired
    private AttendanceService attendanceService;
    @Autowired
    private AttendanceConfigMapper attendanceConfigMapper;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private AmapService amapService;

    @GetMapping("/config")
    public Result getConfig() {
        AttendanceConfig config = attendanceConfigMapper.getConfig();
        if (config == null) {
            config = buildDefaultConfig();
        } else {
            normalizeConfig(config);
        }
        redisUtil.setCacheObject(ATTENDANCE_CONFIG_KEY, config);
        return Result.success(config);
    }

    @PostMapping("/config")
    public Result saveConfig(@RequestBody AttendanceConfig config) {
        normalizeConfig(config);
        validateConfig(config);
        AttendanceConfig exist = attendanceConfigMapper.getConfig();
        if (exist == null) {
            attendanceConfigMapper.insert(config);
        } else {
            config.setId(exist.getId());
            attendanceConfigMapper.update(config);
        }
        redisUtil.deleteObject(ATTENDANCE_CONFIG_KEY);
        redisUtil.setCacheObject(ATTENDANCE_CONFIG_KEY, config);
        return Result.success();
    }

    @PostMapping("/check")
    public Result check(@RequestBody AttendanceCheckRequest request) {
        attendanceService.checkAction(request);
        return Result.success();
    }

    @GetMapping("/today")
    public Result today(Integer studentId) {
        Attendance attendance = attendanceService.getTodayStatus(studentId);
        return Result.success(attendance);
    }

    @GetMapping("/regeo")
    public Result regeo(Double longitude, Double latitude) {
        if (longitude == null || latitude == null) {
            throw new BusinessException("longitude and latitude are required");
        }
        return Result.success(amapService.reverseGeocode(longitude, latitude));
    }

    @GetMapping("/stats")
    public Result stats(Integer studentId, String month) {
        if (studentId == null) {
            throw new BusinessException("studentId is required");
        }
        Map<String, Object> stats = attendanceService.getMonthlyStats(studentId.longValue(), month);
        return Result.success(stats);
    }

    @GetMapping("/monthly-stats")
    public Result monthlyStats(Integer page, Integer pageSize, String name, String month) {
        PageResult pageResult = attendanceService.getAllMonthlyStats(page, pageSize, name, month);
        return Result.success(pageResult);
    }

    @GetMapping("/list")
    public Result list(Integer page, Integer pageSize, String name,
                       @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        PageResult pageResult = attendanceService.page(page, pageSize, name, date);
        return Result.success(pageResult);
    }

    @GetMapping("/today-stats")
    public Result todayStats() {
        Map<String, Object> stats = attendanceService.getTodayStats();
        return Result.success(stats);
    }

    @GetMapping("/class-today-stats")
    public Result classTodayStats() {
        Integer clazzId = CurrentHolder.getCurrentClazzId();
        if (clazzId == null) {
            throw new BusinessException("当前账号未绑定班级，无法查看班级考勤数据");
        }
        return Result.success(attendanceService.getClassTodayStats(clazzId));
    }

    private AttendanceConfig buildDefaultConfig() {
        AttendanceConfig config = new AttendanceConfig();
        config.setId(1);
        config.setWorkStartTime("09:00");
        config.setWorkEndTime("18:00");
        config.setSignMode("TIME");
        config.setAllowedRadius(100);
        config.setMapProvider("AMAP");
        return config;
    }

    private void normalizeConfig(AttendanceConfig config) {
        if (config.getWorkStartTime() == null || config.getWorkStartTime().trim().isEmpty()) {
            config.setWorkStartTime("09:00");
        }
        if (config.getWorkEndTime() == null || config.getWorkEndTime().trim().isEmpty()) {
            config.setWorkEndTime("18:00");
        }
        if (config.getSignMode() == null || config.getSignMode().trim().isEmpty()) {
            config.setSignMode("TIME");
        } else {
            config.setSignMode(config.getSignMode().trim().toUpperCase());
        }
        if (config.getAllowedRadius() == null || config.getAllowedRadius() <= 0) {
            config.setAllowedRadius(100);
        }
        if (config.getMapProvider() == null || config.getMapProvider().trim().isEmpty()) {
            config.setMapProvider("AMAP");
        }
        if (!"LOCATION".equalsIgnoreCase(config.getSignMode())) {
            config.setLocationName(null);
            config.setLocationAddress(null);
            config.setLongitude(null);
            config.setLatitude(null);
        }
    }

    private void validateConfig(AttendanceConfig config) {
        if (!"TIME".equals(config.getSignMode()) && !"LOCATION".equals(config.getSignMode())) {
            throw new BusinessException("打卡模式不合法");
        }
        if ("LOCATION".equals(config.getSignMode())
                && (config.getLongitude() == null || config.getLatitude() == null)) {
            throw new BusinessException("位置签到需要配置签到点经纬度");
        }
    }
}
