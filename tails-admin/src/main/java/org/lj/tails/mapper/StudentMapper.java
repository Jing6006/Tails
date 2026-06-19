package org.lj.tails.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.lj.tails.pojo.Student;

import java.util.List;

@Mapper
public interface StudentMapper {
    List<Student> list(Student student);

    // 根据ID查询学生信息
    Student getById(Integer id);

    void delete(List<Integer> ids);

    void add(Student student);

    void update(Student student);

    void violation(@Param("id") Integer id, @Param("score") Integer score);

    @Select("select * from student where username = #{username} and password = #{password}")
    Student selectByUsernameAndPassword(String username, String password);

    // 统计学生总数
    @Select("select count(*) from student")
    long count();

    @Select("select count(*) from student where clazz_id = #{clazzId}")
    int countByClazzId(@Param("clazzId") Integer clazzId);
}
