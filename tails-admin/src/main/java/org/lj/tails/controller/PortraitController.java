package org.lj.tails.controller;

import org.lj.tails.pojo.PageResult;
import org.lj.tails.pojo.PortraitDetailVO;
import org.lj.tails.pojo.PortraitOverviewVO;
import org.lj.tails.pojo.PortraitQueryDTO;
import org.lj.tails.pojo.PortraitStudentVO;
import org.lj.tails.pojo.PortraitWarningQueryDTO;
import org.lj.tails.pojo.PortraitWarningVO;
import org.lj.tails.pojo.Result;
import org.lj.tails.service.PortraitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;

import java.util.List;
import java.util.Map;

/**
 * 学员画像控制器，负责画像总览、风险分布、预警趋势、学员画像详情和预警处理接口。
 */
@RestController
@RequestMapping("/portrait")
public class PortraitController {
    @Autowired
    private PortraitService portraitService;

    @GetMapping("/overview")
    public Result overview(PortraitQueryDTO query) {
        PortraitOverviewVO data = portraitService.getOverview(query);
        return Result.success(data);
    }

    @GetMapping("/risk-distribution")
    public Result riskDistribution(PortraitQueryDTO query) {
        List<Map<String, Object>> data = portraitService.getRiskDistribution(query);
        return Result.success(data);
    }

    @GetMapping("/clazz-risk-rank")
    public Result clazzRiskRank(PortraitQueryDTO query) {
        List<Map<String, Object>> data = portraitService.getClazzRiskRank(query);
        return Result.success(data);
    }

    @GetMapping("/warning-trend")
    public Result warningTrend(PortraitQueryDTO query) {
        List<Map<String, Object>> data = portraitService.getWarningTrend(query);
        return Result.success(data);
    }

    @GetMapping("/students")
    public Result students(PortraitQueryDTO query) {
        PageResult<PortraitStudentVO> data = portraitService.listStudents(query);
        return Result.success(data);
    }

    @GetMapping("/students/{studentId}")
    public Result studentDetail(@PathVariable Integer studentId, PortraitQueryDTO query) {
        PortraitDetailVO data = portraitService.getStudentDetail(studentId, query);
        return Result.success(data);
    }

    @GetMapping("/warnings")
    public Result warnings(PortraitWarningQueryDTO query) {
        PageResult<PortraitWarningVO> data = portraitService.listWarnings(query);
        return Result.success(data);
    }

    @PutMapping("/warnings/handle")
    public Result handleWarning(@RequestBody HashMap<String, String> body) {
        portraitService.handleWarning(
                Integer.valueOf(body.get("studentId")),
                body.get("warningType"),
                body.get("warningMonth")
        );
        return Result.success();
    }
}
