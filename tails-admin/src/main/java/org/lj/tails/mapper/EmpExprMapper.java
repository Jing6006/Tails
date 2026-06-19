package org.lj.tails.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.lj.tails.pojo.EmpExpr;

import java.util.List;

@Mapper
//员工工作经历
public interface EmpExprMapper {


    void insertBatch(List<EmpExpr> exprList);

    void deleteEmpExpr(List<Integer> ids);
}
