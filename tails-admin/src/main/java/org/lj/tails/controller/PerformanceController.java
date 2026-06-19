package org.lj.tails.controller;

import org.lj.tails.mapper.PerformanceLogMapper;
import org.lj.tails.mapper.StudentMapper;
import org.lj.tails.pojo.PerformanceLog;
import org.lj.tails.pojo.Result;
import org.lj.tails.pojo.Student;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 学员表现分控制器，负责学员扣分记录写入和个人表现分查询。
 */
@RestController
@RequestMapping("/students/performance")
public class PerformanceController {

    @Autowired
    private StudentMapper studentMapper;

    @Autowired
    private PerformanceLogMapper performanceLogMapper;

    @PostMapping("/deduct")
    public Result deduct(@RequestBody Map<String, Object> body) {
        Integer studentId = (Integer) body.get("studentId");
        Integer score = (Integer) body.get("score");
        String reason = (String) body.get("reason");

        Student stu = studentMapper.getById(studentId);
        if (stu == null) return Result.error("学员不存在");

        // 更新学生总分
        studentMapper.violation(studentId, score);

        // 记录日志
        PerformanceLog log = new PerformanceLog(null, studentId, stu.getName(), score, reason, LocalDateTime.now());
        performanceLogMapper.insert(log);

        return Result.success();
    }

    @GetMapping("/my")
    public Result myLogs(@RequestParam Integer studentId) {
        List<PerformanceLog> logs = performanceLogMapper.findByStudentId(studentId);
        return Result.success(logs);
    }
}
