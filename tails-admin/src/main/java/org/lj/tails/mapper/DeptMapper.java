package org.lj.tails.mapper;

import org.apache.ibatis.annotations.*;
import org.lj.tails.pojo.Dept;

import java.util.List;

@Mapper
public interface DeptMapper {

    //查询所有部门信息
    @Select("select id, name, create_time, update_time from dept order by update_time desc ")
    List<Dept> findAll();
    
    @Delete("delete from dept where id=#{id}")
    void delete(Integer id);

    //新增部门信息
    @Insert("INSERT into dept(name,create_time,update_time)values(#{name},#{createTime},#{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void addDept(Dept dept);
    //通过id查询部门信息
    @Select("select id, name, create_time, update_time from dept where id=#{id}")
    Dept getInfo(Integer id);
    //修改部门信息
    @Update("update dept set name=#{name},update_time=#{updateTime} where id=#{id}")
    void updateDept(Dept dept);
}