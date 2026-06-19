package org.lj.tails.controller;

import org.lj.tails.anno.OperateLog;
import org.lj.tails.pojo.ClazzQueryParam;
import org.lj.tails.pojo.PageResult;
import org.lj.tails.pojo.Result;
import org.lj.tails.pojo.Clazz;
import org.lj.tails.service.ClassService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 班级管理控制器，负责班级分页查询、列表查询、新增、修改、删除和详情查询。
 */
@RestController
@RequestMapping("/clazzs")
public class ClassController {

    @Autowired
    private ClassService classService;


    //分页查询
    @GetMapping
    public Result getClassInfo(ClazzQueryParam clazzQueryParam){
        PageResult<Clazz> pageResult = classService.getClassInfo(clazzQueryParam);
        return Result.success(pageResult);
    }
    
    //分页查询（兼容带list路径的请求）
    @GetMapping("/list")
    public Result getClassInfoList(ClazzQueryParam clazzQueryParam){
        PageResult<Clazz> pageResult = classService.getClassInfo(clazzQueryParam);
        return Result.success(pageResult);
    }
    
    //根据id删除班级信息
    @OperateLog
    @DeleteMapping("/{id:\\d+}")
    public Result ClassDelete(@PathVariable Integer id){
        classService.ClassDelete(id);
        return Result.success();
    }

    //添加班级信息
    @OperateLog
    @PostMapping
    public Result classInson(@RequestBody Clazz clazz){
        classService.classInson(clazz);
        return Result.success();
    }

    //根据id查询班级信息
    @GetMapping("/{id:\\d+}")
    public Result getInfo(@PathVariable Integer id){
        Clazz clazz = classService.getInfo(id);
        return Result.success(clazz);
    }
    //修改班级信息
    @OperateLog
    @PutMapping
    public Result updateClass(@RequestBody Clazz clazz){
        classService.updateClass(clazz);
        return Result.success();
    }
    
    //获取所有班级列表（用于下拉框）
    @GetMapping("/all")
    public Result getAllClasses() {
        List<Clazz> classes = classService.getAllClasses();
        return Result.success(classes);
    }
}
