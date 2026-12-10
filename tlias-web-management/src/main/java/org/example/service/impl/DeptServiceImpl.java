package org.example.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.example.exception.DeptException;
import org.example.exception.DeletionNotAllowedException;
import org.example.mapper.DeptMapper;
import org.example.pojo.Dept;
import org.example.service.DeptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;


@Service
@Slf4j
public class DeptServiceImpl implements DeptService {

    @Autowired
    private DeptMapper deptmapper;

    @Override
    public List<Dept> findAll() {
        return deptmapper.findAll();
    }

    @Override
    public void deleteById(Integer id) {
        log.info("删除部门数据，参数：{}", id);
        int empCount = deptmapper.countEmpByDeptId(id);
        if (empCount > 0) {
            log.warn("删除失败：部门ID {} 下有 {} 名员工", id, empCount);
            throw new DeletionNotAllowedException("对不起，当前部门下有员工，不能直接删除！");
        }
        deptmapper.deleteById(id);
        log.info("部门删除成功：{}", id);
    }

    @Override
    public void add(Dept dept) {
        //1.必填校验：name 是表中唯一的非空字段，缺失或超长原本会变成 SQL 报错
        String name = dept.getName() == null ? null : dept.getName().trim();
        if (name == null || name.isEmpty() || name.length() > 100) {
            throw new DeptException("部门名称去除首尾空格后长度必须为1到100");
        }
        dept.setName(name);
        //2.给 create_time 和 update_time 赋值
        dept.setCreateTime(LocalDateTime.now());
        dept.setUpdateTime(LocalDateTime.now());
        //3.调用mapper填入数据库
        deptmapper.insert(dept);

    }

    @Override
    public Dept getById(Integer id) {
        return  deptmapper.getById(id);
    }

    @Override
    public void update(Dept dept) {
        dept.setUpdateTime(LocalDateTime.now());
        deptmapper.update(dept);
    }
}

