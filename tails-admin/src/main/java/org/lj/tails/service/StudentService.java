package org.lj.tails.service;

import org.lj.tails.pojo.PageResult;
import org.lj.tails.pojo.Student;

import java.util.List;

public interface StudentService {
    PageResult<Student> list(Student student);
    
    // 根据ID获取学生信息
    Student getById(Integer id);

    void delete(List<Integer> ids);

    void add(Student student);


    void update(Student student);

    void violation(Integer id, Integer score);

    // 统计学员总数
    long count();
}