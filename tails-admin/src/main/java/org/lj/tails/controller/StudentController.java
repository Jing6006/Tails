package org.lj.tails.controller;

import org.lj.tails.anno.OperateLog;
import org.lj.tails.pojo.PageResult;
import org.lj.tails.pojo.Result;
import org.lj.tails.pojo.Student;

import org.lj.tails.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 学员管理控制器，负责学员分页查询、列表查询、新增、修改、删除和详情查询。
 */
@RestController
@RequestMapping("/students")
public class StudentController {
    @Autowired
    private StudentService studentService;

    //学员列表查询
    @GetMapping
    public Result list(Student  student){
        PageResult<Student> pageResult = studentService.list(student);
        return Result.success(pageResult);
    }
    
    //学员列表查询（兼容带list路径的请求）
    @GetMapping("/list")
    public Result listWithListPath(Student  student){
        PageResult<Student> pageResult = studentService.list(student);
        return Result.success(pageResult);
    }
    
    //根据ID获取学员信息
    @GetMapping("/{id:\\d+}")
    public Result getById(@PathVariable Integer id) {
        Student student = studentService.getById(id);
        return Result.success(student);
    }

    //删除学员
    @OperateLog
    @DeleteMapping("/{ids}")
    public Result delete(@PathVariable List<Integer> ids){
        studentService.delete(ids);
        return Result.success();
    }

    //添加学员
    @OperateLog
    @PostMapping
    public Result add(@RequestBody Student student){
        studentService.add(student);
        return Result.success();
    }

    //修改学员信息
    @OperateLog
    @PutMapping
    public Result update(@RequestBody Student student){
        studentService.update(student);
        return Result.success();
    }

    //违纪处理
    @PutMapping("/violation/{id}/{score}")
    public Result violation(@PathVariable("id") Integer id, @PathVariable("score") Integer score){
        studentService.violation(id, score);
        return Result.success();
    }

}
