package org.lj.tails.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.util.List;
import java.util.Map;

@Mapper
public interface LeaveMapper {
    @Insert("insert into leave_apply(student_id, student_name, start_time, end_time, reason, status) " +
            "values(#{studentId}, #{studentName}, #{startTime}, #{endTime}, #{reason}, 0)")
    void insert(Map<String, Object> params);

    @Select("<script>" +
            "select t1.id, t1.student_id as studentId, t2.name as studentName, " +
            "t1.start_time as startTime, t1.end_time as endTime, t1.reason, t1.status, t1.create_time as createTime " +
            "from leave_apply t1 " +
            "left join student t2 on t1.student_id = t2.id " +
            "where 1=1 " +
            "<if test='name != null and name != \"\"'> and t2.name like concat('%', #{name}, '%') </if> " +
            "<if test='clazzId != null'> and t2.clazz_id = #{clazzId} </if> " +
            "order by case when t1.status = 0 then 0 else 1 end, t1.create_time desc" +
            "</script>")
    List<Map<String, Object>> list(String name, Integer clazzId);

    @Update("update leave_apply set status = #{status} where id = #{id}")
    void updateStatus(Map<String, Object> params);

    @Select("select t1.id, t1.student_id as studentId, t2.name as studentName, " +
            "t1.start_time as startTime, t1.end_time as endTime, t1.reason, t1.status, t1.create_time as createTime " +
            "from leave_apply t1 " +
            "left join student t2 on t1.student_id = t2.id " +
            "where t1.student_id = #{studentId} order by t1.create_time desc")
    List<Map<String, Object>> getByStudentId(Integer studentId);

    // 根据ID查询请假记录
    @Select("select id, student_id as studentId from leave_apply where id = #{id}")
    Map<String, Object> getById(Integer id);
}
