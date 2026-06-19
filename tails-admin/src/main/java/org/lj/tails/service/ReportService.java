package org.lj.tails.service;

import org.lj.tails.pojo.jobOption;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;


public interface ReportService {
    jobOption getEmpJobData();

    List<Map<String, Object>> getEmpGenderData();

    List<Map<String, Object>> studentDegreeData();

    Map<String, Object> getStudentCountData();

    // 获取指定班级的学员统计数据
    Map<String, Object> getClassStudentCountData(Integer clazzId);

    // 获取指定班级的学员学历分布
    List<Map<String, Object>> getClassStudentDegreeData(Integer clazzId);
}