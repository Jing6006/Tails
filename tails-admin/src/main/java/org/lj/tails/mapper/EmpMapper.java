package org.lj.tails.mapper;

import org.apache.ibatis.annotations.*;
import org.lj.tails.pojo.Emp;
import org.lj.tails.pojo.EmpQueryParam;

import java.util.List;
import java.util.Map;

@Mapper
public interface EmpMapper {
    //员工列表分页查询
    List<Emp> list(EmpQueryParam empQueryParam);

    //查询班主任列表
    @Select("select id, name, gender, image, job, entry_date, dept_id, create_time, update_time from emp where job = 1")
    List<Emp> getMasters();

    //新增员工
    @Insert("insert into emp(username, password, name, gender, phone, job, salary, image, entry_date, dept_id, role_type, create_time, update_time) " +
            "values(#{username},#{password},#{name},#{gender},#{phone},#{job},#{salary},#{image},#{entryDate},#{deptId},#{roleType},#{createTime},#{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Emp emp);

    //批量删除
    void deleteByIds(List<Integer> ids);

    //根据ID查询员工信息
//    @Select("select id, name, gender, image, job, entry_date, dept_id, create_time, update_time from emp where id = #{id}")
      Emp getById(Integer id);

    //更新员工信息
    void update(Emp emp);

    //统计员工性别
    List<Map<String, Object>> countEmpGenderData();
    
    //按部门统计员工
    List<Map<String, Object>> countByDept();
    
    //学员学历统计
    List<Map<String, Object>> studentDegreeData();
    
    //班级人数统计
    List<Map<String, Object>> studentData();

    //获取班级信息
    @Select("SELECT id, name FROM clazz WHERE id = #{clazzId}")
    Map<String, Object> getClazzInfo(Integer clazzId);

    //统计指定班级的学员数量
    @Select("SELECT COUNT(*) FROM student WHERE clazz_id = #{clazzId}")
    Integer countStudentByClazzId(Integer clazzId);

    //获取指定班级的学员学历分布
    List<Map<String, Object>> getStudentDegreeByClazzId(Integer clazzId);

    //查询员工信息
    @Select("select id, username, name, password, role_type, clazz_id from emp where username = #{username} and password = #{password}")
    Emp slectByNameAndPassword(Emp emp);

    @Select("select count(*) from emp")
    long count();
    
    //获取所有超级管理员
    @Select("select id, username, name, password, phone, image, role_type, create_time, update_time from emp where role_type = '超级管理员'")
    List<Emp> getSuperAdminList();
    
    //根据用户名查询员工
    @Select("select id, username, name, password, phone, image, role_type, create_time, update_time from emp where username = #{username}")
    Emp getByUsername(String username);
}
