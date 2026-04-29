package org.example.service.iml;

import lombok.extern.slf4j.Slf4j;
import org.example.exception.DeletionNotAllowedException;
import org.example.mapper.Deptmapper;
import org.example.pojo.Dept;
import org.example.service.Deptservice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;


@Service
@Slf4j
public class DeptServiceImpl implements Deptservice {

    @Autowired
    private  Deptmapper  deptmapper;

    @Override
    public List<Dept> findAll() {
        return deptmapper.findAll();
    }

    @Override
    public void deletByid(Integer id) {
        log.info("删除部门数据，参数：{}", id);
        int empCount = deptmapper.countEmpByDeptId(id);
        if (empCount > 0) {
            log.warn("删除失败：部门ID {} 下有 {} 名员工", id, empCount);
            throw new DeletionNotAllowedException("对不起，当前部门下有员工，不能直接删除！");
        }
        deptmapper.deletByid(id);
        log.info("部门删除成功：{}", id);
    }

    @Override
    public void add(Dept dept) {
        //1.给creat_time和updata_time赋值
        dept.setCreateTime(LocalDateTime.now());
        dept.setUpdateTime(LocalDateTime.now());
        //2.调用mapper填入数据库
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

