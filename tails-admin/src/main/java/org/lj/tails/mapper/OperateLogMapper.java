package org.lj.tails.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.lj.tails.pojo.OperateLog;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface OperateLogMapper {

    //插入日志数据
    @Insert("insert into operate_log (operate_emp_id, operate_time, class_name, method_name, method_params, return_value, cost_time, operate_emp_name) " +
            "values (#{operateEmpId}, #{operateTime}, #{className}, #{methodName}, #{methodParams}, #{returnValue}, #{costTime}, #{operateEmpName});")
    public void insert(OperateLog log);

    //分页查询操作日志
    List<OperateLog> getOperateLogs(@Param("offset") int offset, @Param("pageSize") int pageSize);

    //获取总记录数
    Long getTotalCount();

    //分页查询操作日志
    @Select("SELECT * FROM operate_log ORDER BY operate_time DESC LIMIT #{offset}, #{pageSize}")
    List<OperateLog> selectPage(@Param("offset") int offset, @Param("pageSize") int pageSize);

    //查询总记录数
    @Select("SELECT COUNT(*) FROM operate_log")
    int count();

}