package org.lj.tails.service.Impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.lj.tails.mapper.StudentMapper;
import org.lj.tails.pojo.PageResult;
import org.lj.tails.pojo.Student;
import org.lj.tails.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class StudentServiceimpl implements StudentService {
    @Autowired
    private StudentMapper studentMapper;
    @Override
    public PageResult<Student> list(Student student) {
        //设置分页查询
        PageHelper.startPage(student.getPage(), student.getPageSize());
        //执行查询
        Page<Student> p = (Page<Student>) studentMapper.list(student);
        //封装
        return new PageResult<>(p.getTotal(), p.getResult());
    }
    //根据id查询学生信息
    @Override
    public Student getById(Integer id) {
        return studentMapper.getById(id);
    }

    //删除学员信息
    @Override
    public void delete(List<Integer> ids) {
        studentMapper.delete(ids);
    }
    //添加学员
    @Override
    public void add(Student student) {
        student.setUpdateTime(LocalDateTime.now());
        student.setCreateTime(LocalDateTime.now());
        studentMapper.add(student);
    }

    @Override
    public void update(Student student) {
        if (student.getId() == null) {
            throw new IllegalArgumentException("学员ID不能为空");
        }
        student.setUpdateTime(LocalDateTime.now());
        studentMapper.update(student);
    }
    //违纪情况学分
    @Override
    public void violation(Integer id, Integer score) {
        studentMapper.violation(id, score);
    }

    //统计学员总数
    @Override
    public long count() {
        return studentMapper.count();
    }

}