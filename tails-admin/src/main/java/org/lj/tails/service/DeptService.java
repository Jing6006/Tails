package org.lj.tails.service;

import org.lj.tails.pojo.Dept;

import java.util.List;

public interface DeptService {
    List<Dept> findAll();

    void delete(Integer id);

    void addDept(Dept dept);

    Dept getInfo(Integer id);

    void updateDept(Dept dept);
}
