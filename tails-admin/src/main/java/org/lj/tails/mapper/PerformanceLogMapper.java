package org.lj.tails.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.lj.tails.pojo.PerformanceLog;
import java.util.List;

@Mapper
public interface PerformanceLogMapper {
    @Insert("insert into performance_log(student_id, student_name, score, reason, create_time) " +
            "values(#{studentId}, #{studentName}, #{score}, #{reason}, #{createTime})")
    void insert(PerformanceLog log);

    @Select("select * from performance_log where student_id = #{studentId} order by create_time desc")
    List<PerformanceLog> findByStudentId(Integer studentId);
}