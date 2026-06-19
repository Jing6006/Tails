package org.lj.tails.controller;

import lombok.extern.slf4j.Slf4j;
import org.lj.tails.exception.BusinessException;
import org.lj.tails.pojo.Result;
import org.lj.tails.service.ReportService;
import org.lj.tails.utils.CurrentHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 员工报表控制器，负责按当前登录员工权限返回其负责班级的学员统计报表数据。
 */
@Slf4j
@RestController
@RequestMapping("/report")
public class EmpReportController {

    private static final String ROLE_TYPE_SUPER_ADMIN = "超级管理员";

    @Autowired
    private ReportService reportService;

    /**
     * 获取员工负责班级的学员统计数据
     */
    @GetMapping("/empClassStudentCount")
    public Result getEmpClassStudentCount(@RequestParam Integer clazzId) {
        Integer scopedClazzId = resolveClazzId(clazzId);
        log.info("获取班级学员统计, clazzId: {}", scopedClazzId);
        Map<String, Object> data = reportService.getClassStudentCountData(scopedClazzId);
        return Result.success(data);
    }

    /**
     * 获取员工负责班级的学员学历分布
     */
    @GetMapping("/empClassStudentDegree")
    public Result getEmpClassStudentDegree(@RequestParam Integer clazzId) {
        Integer scopedClazzId = resolveClazzId(clazzId);
        log.info("获取班级学员学历分布, clazzId: {}", scopedClazzId);
        return Result.success(reportService.getClassStudentDegreeData(scopedClazzId));
    }

    private Integer resolveClazzId(Integer clazzId) {
        if (ROLE_TYPE_SUPER_ADMIN.equals(CurrentHolder.getCurrentRoleType())) {
            return clazzId;
        }
        Integer currentClazzId = CurrentHolder.getCurrentClazzId();
        if (currentClazzId == null) {
            throw new BusinessException("当前账号未绑定班级，无法查看班级统计数据");
        }
        return currentClazzId;
    }
}
