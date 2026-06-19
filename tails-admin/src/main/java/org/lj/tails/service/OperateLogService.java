package org.lj.tails.service;

import org.lj.tails.pojo.OperateLog;
import org.lj.tails.pojo.PageResult;

import java.util.List;

/**
 * 操作日志服务接口
 */
public interface OperateLogService {
    
    /**
     * 分页查询操作日志
     * @param page 页码
     * @param pageSize 每页记录数
     * @return 分页结果
     */
    PageResult<OperateLog> getOperateLogs(int page, int pageSize);
}