package org.lj.tails.controller;

import org.lj.tails.anno.OperateLog;
import org.lj.tails.pojo.Emp;
import org.lj.tails.pojo.EmpQueryParam;
import org.lj.tails.pojo.PageResult;
import org.lj.tails.pojo.Result;
import org.lj.tails.service.EmpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 员工管理控制器，负责员工分页查询、列表查询、班主任查询、新增、修改、删除和详情查询。
 */
@RestController
@RequestMapping("/emps")
public class EmpController {
   @Autowired
   private EmpService empService;

   //分页查询
   @GetMapping
   public Result page(EmpQueryParam empQueryParam){
       PageResult<Emp> pageResult = empService.page(empQueryParam);
       return Result.success(pageResult);

   }
   
   //分页查询（兼容带list路径的请求）
   @GetMapping("/list")
   public Result pageWithListPath(EmpQueryParam empQueryParam){
       PageResult<Emp> pageResult = empService.page(empQueryParam);
       return Result.success(pageResult);
   }
   
   //获取班主任列表
   @GetMapping("/masters")
   public Result getMasters() {
       List<Emp> masters = empService.getMasters();
       return Result.success(masters);
   }
   
    //新增用户
    @OperateLog
    @PostMapping
    public Result save(@RequestBody Emp emp){
       empService.save(emp);
       return Result.success();
    }
    //删除用户
    @OperateLog
    @DeleteMapping
    public Result delete(@RequestParam List<Integer> ids){
       empService.delete(ids);
       return Result.success();
    }
    //查询用户信息

    @GetMapping("/{id:\\d+}")
    public Result getInfo(@PathVariable Integer id){
      Emp emp = empService.getInfo(id);
      return Result.success(emp);
    }

    @OperateLog
    @PutMapping
    public Result update(@RequestBody Emp emp){
       empService.update(emp);
       return Result.success();
    }

}
