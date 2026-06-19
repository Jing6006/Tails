package org.lj.tails.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface ReportMapper {

    @Select("select (case job when 1 then '班主任' when 2 then '讲师' when 3 then '学工主管' when 4 then '教研主管' else '其他' end) job, count(*) num from emp group by job")
    List<Map<String, Object>> getEmpJobData();

    @Select("select (case gender when 1 then '男' else '女' end) name, count(*) value from emp group by gender")
    List<Map<String, Object>> getEmpGenderData();

    @Select("select t2.name, count(t1.id) num from student t1 right join clazz t2 on t1.clazz_id = t2.id group by t2.name")
    List<Map<String, Object>> getStudentCountData();

    @Select("select (case degree when 1 then '初中' when 2 then '高中' when 3 then '大专' when 4 then '本科' when 5 then '硕士' else '博士' end) name, count(*) value from student group by degree")
    List<Map<String, Object>> getStudentDegreeData();
}