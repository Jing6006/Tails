package org.lj.tails.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 数据导出 Mapper
 */
@Mapper
public interface ExportMapper {
    
    /**
     * 导出学员信息
     */
    List<Map<String, Object>> exportStudents(
            @Param("clazzId") Integer clazzId,
            @Param("name") String name
    );
    
    /**
     * 导出员工信息
     */
    List<Map<String, Object>> exportEmployees(
            @Param("deptId") Integer deptId,
            @Param("name") String name
    );
    
    /**
     * 导出考勤记录
     */
    List<Map<String, Object>> exportAttendance(
            @Param("name") String name,
            @Param("date") String date
    );
    
    /**
     * 导出班级信息
     */
    List<Map<String, Object>> exportClasses();
    
    /**
     * 导出部门信息
     */
    List<Map<String, Object>> exportDepts();
    
    /**
     * 导出论坛帖子
     */
    List<Map<String, Object>> exportForums();
    
    /**
     * 导出操作日志
     */
    List<Map<String, Object>> exportLogs();
}
