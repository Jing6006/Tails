package org.lj.tails.service.Impl;

import org.lj.tails.mapper.OperateLogMapper;
import org.lj.tails.pojo.OperateLog;
import org.lj.tails.pojo.PageResult;
import org.lj.tails.service.OperateLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 操作日志服务实现类
 */
@Service
public class OperateLogServiceImpl implements OperateLogService {

    @Autowired
    private OperateLogMapper operateLogMapper;

    /**
     * 分页查询操作日志
     * @param page 页码
     * @param pageSize 每页记录数
     * @return 分页结果
     */
    @Override
    public PageResult<OperateLog> getOperateLogs(int page, int pageSize) {
        // 计算偏移量
        int offset = (page - 1) * pageSize;

        // 查询总记录数
        int total = operateLogMapper.count();

        // 查询分页数据 (使用刚才优化过的 selectPage)
        List<OperateLog> logs = operateLogMapper.selectPage(offset, pageSize);

        // 返回分页结果
        return new PageResult<>((long)total, logs);
    }
}