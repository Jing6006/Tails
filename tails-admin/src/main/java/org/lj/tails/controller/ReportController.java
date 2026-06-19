package org.lj.tails.controller;

import org.apache.ibatis.annotations.Delete;
import org.lj.tails.pojo.Result;
import org.lj.tails.pojo.jobOption;
import org.lj.tails.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 基础报表统计控制器，负责员工岗位、员工性别、学员学历和学员人数等统计接口。
 */
@RestController
@RequestMapping("/report")
public class ReportController {

    @Autowired
    private ReportService reportService;
    @GetMapping("/empJobData")
    public Result getEmpJobData(){
        jobOption jb= reportService.getEmpJobData();
        return Result.success(jb);
    }

    //统计员工性别
    @GetMapping("/empGenderData")
    public Result getEmpGenderData(){
        List<Map<String,Object>> genderList= reportService.getEmpGenderData();
        return Result.success(genderList);
    }

    //学员学历统计
    @GetMapping("/studentDegreeData")
    public Result getStudentdata(){
        List<Map<String,Object>> studentList=reportService.studentDegreeData();
        return Result.success(studentList);
    }

    //班级人数统计
    @GetMapping("/studentCountData")
    public Result studentCountData() {
        Map<String, Object> data = reportService.getStudentCountData();

        // 构造前端需要的格式
        Map<String, Object> result = new HashMap<>();
        result.put("clazzList", data.get("clazzList"));
        result.put("dataList", data.get("dataList"));

        return Result.success(result);
    }
}
