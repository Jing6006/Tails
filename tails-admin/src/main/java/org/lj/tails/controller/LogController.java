package org.lj.tails.controller;

import org.lj.tails.pojo.PageResult;
import org.lj.tails.service.OperateLogService;
import org.lj.tails.pojo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 操作日志控制器，负责后台操作日志的分页查询。
 */
@RestController
@RequestMapping("/log")
public class LogController {
    
    @Autowired
    private OperateLogService operateLogService;
    
    /**
     * 分页查询操作日志
     * @param page 页码
     * @param pageSize 每页记录数
     * @return 分页结果
     */
    @GetMapping("/page")
    public Result getOperateLogs(@RequestParam(defaultValue = "1") int page, 
                                            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult result = operateLogService.getOperateLogs(page, pageSize);
        return Result.success(result);
    }
}
