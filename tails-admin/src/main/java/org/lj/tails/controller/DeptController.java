package org.lj.tails.controller;

import org.lj.tails.anno.OperateLog;
import org.lj.tails.pojo.Dept;
import org.lj.tails.pojo.Result;
import org.lj.tails.service.DeptService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 部门管理控制器，负责部门分页查询、列表查询、新增、修改、删除和详情查询。
 */
@RestController
@RequestMapping("/depts")
public class DeptController {

    private static final Logger log = LoggerFactory.getLogger(DeptController.class);
    @Autowired
    private DeptService deptService;

    //查询所有部门信息
    @GetMapping
    public Result list(){
        log.info("查询所有部门信息");
        List<Dept> depts = (List<Dept>) deptService.findAll();
     return Result.success(depts);
    }
    
    //查询所有部门信息（兼容带list路径的请求）
    @GetMapping("/list")
    public Result listWithListPath(){
        log.info("查询所有部门信息");
        List<Dept> depts = (List<Dept>) deptService.findAll();
     return Result.success(depts);
    }

    //删除部门信息
    @OperateLog
    @DeleteMapping
    public Result delete(Integer id){

        deptService.delete(id);
        return Result.success();
    }

    //新增部门信息
    @OperateLog
    @PostMapping
    public Result addDept(@RequestBody Dept dept){
        deptService.addDept(dept);
        return Result.success(dept); // 返回包含生成ID的部门信息
    }
    //根据Id查询部门信息
    @GetMapping("/{id:\\d+}")
    public Result getInfo(@PathVariable Integer id){
      Dept dept = deptService.getInfo(id);
        return Result.success(dept);
    }

    //修改部门信息
    @OperateLog
    @PutMapping
    public Result upadatePept(@RequestBody Dept dept){
        deptService.updateDept(dept);
        return Result.success();
    }
}
