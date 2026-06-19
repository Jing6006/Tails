package org.lj.tails.service.Impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.lj.tails.mapper.LeaveMapper;
import org.lj.tails.exception.BusinessException;
import org.lj.tails.pojo.PageResult;
import org.lj.tails.pojo.Student;
import org.lj.tails.service.LeaveService;
import org.lj.tails.utils.CurrentHolder;
import org.lj.tails.websocket.LeaveWebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class LeaveServiceImpl implements LeaveService {

    private static final DateTimeFormatter LEAVE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private LeaveMapper leaveMapper;
    @Autowired
    private org.lj.tails.mapper.StudentMapper studentMapper;
    @Autowired
    private LeaveWebSocketHandler webSocketHandler;

    @Override
    public void add(Map<String, Object> params) {
        LocalDateTime startTime = parseLeaveTime(params.get("startTime"), "开始时间不能为空");
        LocalDateTime endTime = parseLeaveTime(params.get("endTime"), "结束时间不能为空");
        if (startTime.toLocalDate().isBefore(LocalDate.now())) {
            throw new BusinessException("开始日期必须从今日开始");
        }
        if (endTime.isBefore(startTime)) {
            throw new BusinessException("结束时间不能早于开始时间");
        }

        // 1. 确保 studentName 不为 null
        String studentName = (String) params.get("studentName");
        if (studentName == null || studentName.trim().isEmpty()) {
            // 如果前端没传姓名，从数据库查询
            Integer studentId = toInteger(params.get("studentId"));
            if (studentId != null) {
                org.lj.tails.pojo.Student student = studentMapper.getById(studentId);
                if (student != null && student.getName() != null) {
                    params.put("studentName", student.getName());
                } else {
                    params.put("studentName", "未知学员");
                }
            } else {
                params.put("studentName", "未知学员");
            }
        }
        
        // 2. 保存到数据库
        leaveMapper.insert(params);

        // 2. 通过 WebSocket 推送新请假申请通知给教师端
        try {
            Map<String, Object> notification = new HashMap<>();
            notification.put("studentId", params.get("studentId"));
            notification.put("studentName", params.get("studentName"));
            notification.put("reason", params.get("reason"));
            notification.put("startTime", params.get("startTime"));
            notification.put("endTime", params.get("endTime"));
            notification.put("status", 0); // 待审批
            webSocketHandler.notifyTeachersNewLeave(notification);
            log.info("已推送新请假申请通知给教师端");
        } catch (Exception e) {
            log.error("推送请假申请通知失败", e);
        }
    }

    @Override
    public PageResult page(Integer page, Integer pageSize, String name, Integer clazzId) {
        PageHelper.startPage(page, pageSize);
        List<Map<String, Object>> list = leaveMapper.list(name, clazzId);
        Page<Map<String, Object>> p = (Page<Map<String, Object>>) list;
        return new PageResult(p.getTotal(), p.getResult());
    }

    @Override
    public void audit(Map<String, Object> params) {
        Integer leaveId = toInteger(params.get("id"));
        Integer status = toInteger(params.get("status"));

        if (leaveId == null) {
            throw new IllegalArgumentException("请假记录ID不能为空");
        }
        if (status == null) {
            throw new IllegalArgumentException("审批状态不能为空");
        }

        params.put("id", leaveId);
        params.put("status", status);

        Map<String, Object> leaveRecord = leaveMapper.getById(leaveId);
        Integer studentId = null;
        if (leaveRecord != null) {
            studentId = toInteger(leaveRecord.get("studentId"));
        }

        Integer currentClazzId = CurrentHolder.getCurrentClazzId();
        String currentRoleType = CurrentHolder.getCurrentRoleType();
        if (studentId != null && currentClazzId != null && !"超级管理员".equals(currentRoleType)) {
            Student student = studentMapper.getById(studentId);
            if (student == null || student.getClazzId() == null || !currentClazzId.equals(student.getClazzId())) {
                throw new IllegalArgumentException("无权审批其他班级的请假记录");
            }
        }

        leaveMapper.updateStatus(params);

        if (studentId != null) {
            try {
                Map<String, Object> notification = new HashMap<>();
                notification.put("leaveId", leaveId);
                notification.put("status", status);
                webSocketHandler.notifyStudentAuditResult(studentId, notification);
                log.info("已推送审批结果通知给学生: {}", studentId);
            } catch (Exception e) {
                log.error("推送审批结果通知失败", e);
            }
        }
    }

    private Integer toInteger(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Integer) {
            return (Integer) value;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        String str = value.toString().trim();
        if (str.isEmpty()) {
            return null;
        }
        return Integer.valueOf(str);
    }

    private LocalDateTime parseLeaveTime(Object value, String emptyMessage) {
        String text = value == null ? "" : value.toString().trim();
        if (text.isEmpty()) {
            throw new BusinessException(emptyMessage);
        }
        try {
            return LocalDateTime.parse(text, LEAVE_TIME_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new BusinessException("请假时间格式不正确");
        }
    }

    @Override
    public List<Map<String, Object>> getByStudentId(Integer studentId) {
        return leaveMapper.getByStudentId(studentId);
    }
}
