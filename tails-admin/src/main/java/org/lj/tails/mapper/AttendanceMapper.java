package org.lj.tails.mapper;

import org.apache.ibatis.annotations.*;
import org.lj.tails.pojo.Attendance;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface AttendanceMapper {

    @Select("select * from attendance where student_id = #{studentId} and attendance_date = #{date}")
    Attendance findByStudentIdAndDate(@Param("studentId") Integer studentId, @Param("date") LocalDate date);

    @Insert("insert into attendance(student_id, student_name, clazz_name, attendance_date, check_in_time, " +
            "check_in_longitude, check_in_latitude, check_in_address, check_in_distance, check_in_result) " +
            "values(#{studentId}, #{studentName}, #{clazzName}, #{attendanceDate}, #{checkInTime}, " +
            "#{checkInLongitude}, #{checkInLatitude}, #{checkInAddress}, #{checkInDistance}, #{checkInResult})")
    void insert(Attendance attendance);

    @Update("update attendance set check_out_time = #{checkOutTime}, check_out_longitude = #{checkOutLongitude}, " +
            "check_out_latitude = #{checkOutLatitude}, check_out_address = #{checkOutAddress}, " +
            "check_out_distance = #{checkOutDistance}, check_out_result = #{checkOutResult} where id = #{id}")
    void updateCheckOutTime(Attendance attendance);

    @Select("select count(*) from attendance where student_id = #{studentId} " +
            "and DATE_FORMAT(attendance_date, '%Y-%m') = #{month} and check_in_time is not null")
    Integer countMonthAttendance(@Param("studentId") Long studentId, @Param("month") String month);

    @Select("select attendance_date as date, " +
            "case when check_in_time is not null then '正常' else '缺勤' end as status, " +
            "time(check_in_time) as checkIn, time(check_out_time) as checkOut " +
            "from attendance where student_id = #{studentId} " +
            "and DATE_FORMAT(attendance_date, '%Y-%m') = #{month} order by attendance_date desc")
    List<Map<String, Object>> getMonthlyDetail(@Param("studentId") Long studentId, @Param("month") String month);

    @Select("<script>" +
            "select s.id as studentId, s.name as studentName, c.name as clazzName, #{month} as month, " +
            "count(a.id) as checkCount, " +
            "(CASE WHEN #{month} = DATE_FORMAT(CURDATE(), '%Y-%m') THEN DAY(CURDATE()) - count(a.id) ELSE 22 - count(a.id) END) as absentCount, " +
            "round(count(a.id) / (CASE WHEN #{month} = DATE_FORMAT(CURDATE(), '%Y-%m') THEN DAY(CURDATE()) ELSE 22 END) * 100, 1) as attendanceRate " +
            "from student s " +
            "inner join clazz c on s.clazz_id = c.id " +
            "left join attendance a on s.id = a.student_id and DATE_FORMAT(a.attendance_date, '%Y-%m') = #{month} " +
            "where 1=1 " +
            "<if test='name != null and name != \"\"'> and s.name like concat('%', #{name}, '%') </if>" +
            "group by s.id, s.name, c.name " +
            "order by checkCount desc, attendanceRate desc" +
            "</script>")
    List<Map<String, Object>> getAllMonthlyStats(@Param("name") String name, @Param("month") String month);

    @Select("<script>" +
            "select a.*, s.name as studentName, c.name as clazzName " +
            "from attendance a " +
            "left join student s on a.student_id = s.id " +
            "left join clazz c on s.clazz_id = c.id " +
            "where 1=1 " +
            "<if test='name != null and name != \"\"'> and s.name like concat('%', #{name}, '%') </if>" +
            "<if test='date != null'> and a.attendance_date = #{date} </if>" +
            "order by a.attendance_date desc, a.check_in_time desc" +
            "</script>")
    List<Attendance> list(@Param("name") String name, @Param("date") LocalDate date);

    @Select("select count(*) from attendance where attendance_date = #{date} and check_in_time is not null")
    int countCheckInByDate(@Param("date") LocalDate date);

    @Select("select count(*) from attendance where attendance_date = #{date} and check_out_time is not null")
    int countCheckOutByDate(@Param("date") LocalDate date);

    @Select("select count(*) from attendance a " +
            "inner join student s on a.student_id = s.id " +
            "where s.clazz_id = #{clazzId} and a.attendance_date = #{date} and a.check_in_time is not null")
    int countCheckInByClazzAndDate(@Param("clazzId") Integer clazzId, @Param("date") LocalDate date);

    @Select("select count(*) from attendance a " +
            "inner join student s on a.student_id = s.id " +
            "where s.clazz_id = #{clazzId} and a.attendance_date = #{date} and a.check_out_time is not null")
    int countCheckOutByClazzAndDate(@Param("clazzId") Integer clazzId, @Param("date") LocalDate date);
}
