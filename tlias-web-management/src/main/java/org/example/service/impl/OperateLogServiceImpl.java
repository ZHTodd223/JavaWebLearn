package org.example.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.example.mapper.OperateLogMapper;
import org.example.pojo.OperateLog;
import org.example.pojo.PageResult;
import org.example.service.OperateLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class OperateLogServiceImpl implements OperateLogService {

    @Autowired
    private OperateLogMapper operateLogMapper;

    /**
     * 分页查询操作日志
     * @param page 页码
     * @param pageSize 每页记录数
     * @return 分页查询结果
     */
    @Override
    public PageResult<OperateLog> page(Integer page, Integer pageSize) {
        // 设置分页参数
        PageHelper.startPage(page, pageSize);
        // 查询操作日志数据
        List<OperateLog> operateLogList = operateLogMapper.list();
        log.info("查询操作日志列表，结果：{}", operateLogList);
        // 封装成分页结果并返回
        PageInfo<OperateLog> pageInfo = new PageInfo<>(operateLogList);
        return new PageResult<OperateLog>(pageInfo.getTotal(), pageInfo.getList());
    }
}
