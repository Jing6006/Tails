package org.lj.tails.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.lj.tails.pojo.Clazz;
import org.lj.tails.pojo.ClazzQueryParam;

import java.util.List;

@Mapper
public interface ClassMapper {
    //查询班级信息
    List<Clazz> getInfo(ClazzQueryParam clazzQueryParam);



    //根据id删除班级信息
    void classDelete(Integer id);

    void classInson(Clazz clazz);

    Clazz getinfo(Integer id);

    void updateClass(Clazz clazz);

    List<Clazz> getAllClasses();

    @Select("select count(*) from clazz")
    long count();
}

