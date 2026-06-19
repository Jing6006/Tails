package org.lj.tails.service.Impl;

import org.lj.tails.mapper.EmpMapper;
import org.lj.tails.pojo.jobOption;
import org.lj.tails.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportServiceImpl implements ReportService {
    @Autowired
    private EmpMapper empMapper;
    @Override
    public jobOption getEmpJobData() {
        //调用mapper接口，获取统计数据
        List<Map<String,Object>> list =  empMapper.countByDept();

        //组装结果，并返回
        List<Object > jobList = list.stream().map(dataMap -> dataMap.get("pos")).toList();
        List<Object > dataList = list.stream().map(dataMap -> dataMap.get("num")).toList();

        return new jobOption(jobList,dataList);
    }

    @Override
    public List<Map<String, Object>> getEmpGenderData() {

        return empMapper.countEmpGenderData();
    }

    @Override
    public List<Map<String, Object>> studentDegreeData() {
        return empMapper.studentDegreeData();
    }

    @Override
    public Map<String, Object> getStudentCountData() {
        List<Map<String, Object>> list = empMapper.studentData();

        // 构造前端需要的格式
        List<String> clazzList = new ArrayList<>();
        List<Integer> dataList = new ArrayList<>();

        for (Map<String, Object> item : list) {
            clazzList.add((String) item.get("className"));
            dataList.add(((Long) item.get("studentCount")).intValue());
        }

        Map<String, Object> result = new HashMap<>();
        result.put("clazzList", clazzList);
        result.put("dataList", dataList);

        return result;
    }

    @Override
    public Map<String, Object> getClassStudentCountData(Integer clazzId) {
        Map<String, Object> result = new HashMap<>();
        
        if (clazzId == null) {
            result.put("clazzList", new ArrayList<>());
            result.put("dataList", new ArrayList<>());
            return result;
        }

        // 获取班级信息
        Map<String, Object> clazzInfo = empMapper.getClazzInfo(clazzId);
        if (clazzInfo != null) {
            result.put("clazzName", clazzInfo.get("name"));
            result.put("clazzId", clazzId);
            
            // 获取班级总人数
            Integer totalCount = empMapper.countStudentByClazzId(clazzId);
            result.put("totalCount", totalCount);
            
            // 获取班级列表（只包含自己班级）
            result.put("clazzList", List.of((String) clazzInfo.get("name")));
            result.put("dataList", List.of(totalCount));
        } else {
            result.put("clazzList", new ArrayList<>());
            result.put("dataList", new ArrayList<>());
        }
        
        return result;
    }

    @Override
    public List<Map<String, Object>> getClassStudentDegreeData(Integer clazzId) {
        if (clazzId == null) {
            return new ArrayList<>();
        }
        return empMapper.getStudentDegreeByClazzId(clazzId);
    }
}