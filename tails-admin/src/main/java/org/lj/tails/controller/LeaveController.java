package org.lj.tails.controller;

import org.lj.tails.exception.BusinessException;
import org.lj.tails.pojo.Result;
import org.lj.tails.service.LeaveService;
import org.lj.tails.utils.CurrentHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/**
 * 移动端请假控制器，负责学员提交请假申请、查询请假列表和查询个人请假记录。
 */
@RestController
@RequestMapping("/mobile/leave")
public class LeaveController {
    @Autowired
    private LeaveService leaveService;

    // 学生提交请假申请
    @PostMapping("/apply")
    public Result apply(@RequestBody Map<String, Object> params) {
        leaveService.add(params);
        return Result.success();
    }

    // 获取所有请假申请 (管理端)
    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer pageSize,
                       @RequestParam(required = false) String name,
                       @RequestParam(required = false) Integer clazzId) {
        Integer scopedClazzId = resolveClazzId(clazzId);
        System.out.println(">>> 管理端查询请假列表: name=" + name + ", page=" + page + ", clazzId=" + scopedClazzId);
        return Result.success(leaveService.page(page, pageSize, name, scopedClazzId));
    }

    // 审批请假申请
    @PutMapping("/audit")
    public Result audit(@RequestBody Map<String, Object> params) {
        leaveService.audit(params);
        return Result.success();
    }

    // 获取个人请假记录 (学生端)
    @GetMapping("/my")
    public Result my(Integer studentId) {
        return Result.success(leaveService.getByStudentId(studentId));
    }

    private Integer resolveClazzId(Integer clazzId) {
        if ("超级管理员".equals(CurrentHolder.getCurrentRoleType())) {
            return clazzId;
        }
        Integer currentClazzId = CurrentHolder.getCurrentClazzId();
        if (currentClazzId == null) {
            throw new BusinessException("当前账号未绑定班级，无法查看请假列表");
        }
        return currentClazzId;
    }
}
