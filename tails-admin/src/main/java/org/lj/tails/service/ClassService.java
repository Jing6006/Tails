package org.lj.tails.service;

import org.lj.tails.pojo.ClazzQueryParam;
import org.lj.tails.pojo.PageResult;
import org.lj.tails.pojo.Clazz;

import java.util.List;

public interface ClassService {
    PageResult<Clazz> getClassInfo(ClazzQueryParam clazzQueryParam);

    void ClassDelete(Integer id);

    void classInson(Clazz clazz);

    Clazz getInfo(Integer id);

    void updateClass(Clazz clazz);
    
    // 获取所有班级列表（用于下拉框选择）
    List<Clazz> getAllClasses();

    long count();
}