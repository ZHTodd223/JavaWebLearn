package org.example.service;

import org.example.pojo.OperateLog;
import org.example.pojo.PageResult;

public interface OperateLogService {
    /**
     * 分页查询操作日志
     * @param page 页码
     * @param pageSize 每页记录数
     * @return 分页查询结果
     */
    PageResult<OperateLog> page(Integer page, Integer pageSize);
}
