package org.example.service.iml;

import org.example.mapper.Deptmapper;
import org.example.pojo.Dept;
import org.example.service.Deptservice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;


@Service
public class DeptServiceImpl implements Deptservice {

    @Autowired
    private  Deptmapper  deptmapper;

    @Override
    public List<Dept> findAll() {
        return deptmapper.findAll();
    }

    @Override
    public void deletByid(Integer id) {
        deptmapper.deletByid(id);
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
