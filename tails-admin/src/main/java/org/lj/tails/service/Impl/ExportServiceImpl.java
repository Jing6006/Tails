package org.lj.tails.service.Impl;

import org.lj.tails.mapper.ExportMapper;
import org.lj.tails.service.ExportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ExportServiceImpl implements ExportService {

    private static final String COLUMN_INDEX = "\u5e8f\u53f7";
    private static final String COLUMN_GENDER = "\u6027\u522b";
    private static final String COLUMN_DEGREE = "\u5b66\u5386";
    private static final String COLUMN_JOB = "\u804c\u4f4d";

    @Autowired
    private ExportMapper exportMapper;

    @Override
    public List<Map<String, Object>> getStudentExportData(Integer clazzId, String name) {
        List<Map<String, Object>> students = exportMapper.exportStudents(clazzId, name);
        for (int i = 0; i < students.size(); i++) {
            Map<String, Object> student = students.get(i);
            student.put(COLUMN_INDEX, i + 1);

            Integer gender = (Integer) student.get(COLUMN_GENDER);
            if (gender != null) {
                student.put(COLUMN_GENDER, formatGender(gender));
            }

            Integer degree = (Integer) student.get(COLUMN_DEGREE);
            if (degree != null) {
                student.put(COLUMN_DEGREE, formatDegree(degree));
            }
        }
        return students;
    }

    @Override
    public List<Map<String, Object>> getEmployeeExportData(Integer deptId, String name) {
        List<Map<String, Object>> employees = exportMapper.exportEmployees(deptId, name);
        for (int i = 0; i < employees.size(); i++) {
            Map<String, Object> employee = employees.get(i);
            employee.put(COLUMN_INDEX, i + 1);

            Integer gender = (Integer) employee.get(COLUMN_GENDER);
            if (gender != null) {
                employee.put(COLUMN_GENDER, formatGender(gender));
            }

            Integer job = (Integer) employee.get(COLUMN_JOB);
            if (job != null) {
                employee.put(COLUMN_JOB, formatJob(job));
            }
        }
        return employees;
    }

    @Override
    public List<Map<String, Object>> getAttendanceExportData(String name, String date) {
        List<Map<String, Object>> attendance = exportMapper.exportAttendance(name, date);
        for (int i = 0; i < attendance.size(); i++) {
            Map<String, Object> record = attendance.get(i);
            record.put(COLUMN_INDEX, i + 1);
        }
        return attendance;
    }

    @Override
    public List<Map<String, Object>> getClassExportData() {
        List<Map<String, Object>> classes = exportMapper.exportClasses();
        for (int i = 0; i < classes.size(); i++) {
            Map<String, Object> clazz = classes.get(i);
            clazz.put(COLUMN_INDEX, i + 1);
        }
        return classes;
    }

    @Override
    public List<Map<String, Object>> getDeptExportData() {
        List<Map<String, Object>> depts = exportMapper.exportDepts();
        for (int i = 0; i < depts.size(); i++) {
            Map<String, Object> dept = depts.get(i);
            dept.put(COLUMN_INDEX, i + 1);
        }
        return depts;
    }

    @Override
    public List<Map<String, Object>> getForumExportData() {
        List<Map<String, Object>> forums = exportMapper.exportForums();
        for (int i = 0; i < forums.size(); i++) {
            Map<String, Object> forum = forums.get(i);
            forum.put(COLUMN_INDEX, i + 1);
        }
        return forums;
    }

    @Override
    public List<Map<String, Object>> getLogExportData() {
        List<Map<String, Object>> logs = exportMapper.exportLogs();
        for (int i = 0; i < logs.size(); i++) {
            Map<String, Object> log = logs.get(i);
            log.put(COLUMN_INDEX, i + 1);
        }
        return logs;
    }

    private String formatGender(Integer gender) {
        return gender != null && gender == 1 ? "\u7537" : "\u5973";
    }

    private String formatDegree(Integer degree) {
        if (degree == null) {
            return "";
        }
        switch (degree) {
            case 1:
                return "\u521d\u4e2d";
            case 2:
                return "\u9ad8\u4e2d";
            case 3:
                return "\u5927\u4e13";
            case 4:
                return "\u672c\u79d1";
            case 5:
                return "\u7855\u58eb";
            case 6:
                return "\u535a\u58eb";
            default:
                return "\u5176\u4ed6";
        }
    }

    private String formatJob(Integer job) {
        if (job == null) {
            return "";
        }
        switch (job) {
            case 1:
                return "\u73ed\u4e3b\u4efb";
            case 2:
                return "\u8bb2\u5e08";
            case 3:
                return "\u5b66\u5de5\u4e3b\u7ba1";
            case 4:
                return "\u6559\u7814\u4e3b\u7ba1";
            case 5:
                return "\u54a8\u8be2\u5e08";
            default:
                return "\u5176\u4ed6";
        }
    }
}
