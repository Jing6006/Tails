package org.lj.tails.service;

import org.lj.tails.pojo.Attendance;
import org.lj.tails.pojo.AttendanceCheckRequest;
import org.lj.tails.pojo.PageResult;

import java.time.LocalDate;
import java.util.Map;

public interface AttendanceService {
    void checkAction(AttendanceCheckRequest request);
    Attendance getTodayStatus(Integer studentId);
    PageResult page(Integer page, Integer pageSize, String name, LocalDate date);

    // 获取学生个人月度统计 (移动端使用)
    Map<String, Object> getMonthlyStats(Long studentId, String month);

    // 获取所有学生月度统计 (管理端使用)
    PageResult getAllMonthlyStats(int page, int pageSize, String name, String month);

    // 获取今日考勤统计 (教师端使用，从 Redis 读取)
    Map<String, Object> getTodayStats();

    // 获取当前班级今日考勤统计 (教师首页使用)
    Map<String, Object> getClassTodayStats(Integer clazzId);
}
