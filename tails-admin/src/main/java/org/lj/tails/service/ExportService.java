package org.lj.tails.service;

import java.util.List;
import java.util.Map;

/**
 * 数据导出服务接口
 */
public interface ExportService {
    
    /**
     * 获取学员导出数据
     */
    List<Map<String, Object>> getStudentExportData(Integer clazzId, String name);
    
    /**
     * 获取员工导出数据
     */
    List<Map<String, Object>> getEmployeeExportData(Integer deptId, String name);
    
    /**
     * 获取考勤导出数据
     */
    List<Map<String, Object>> getAttendanceExportData(String name, String date);
    
    /**
     * 获取班级导出数据
     */
    List<Map<String, Object>> getClassExportData();
    
    /**
     * 获取部门导出数据
     */
    List<Map<String, Object>> getDeptExportData();
    
    /**
     * 获取论坛导出数据
     */
    List<Map<String, Object>> getForumExportData();
    
    /**
     * 获取日志导出数据
     */
    List<Map<String, Object>> getLogExportData();
}
