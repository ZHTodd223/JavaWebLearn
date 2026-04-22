package org.example.service;

import org.example.pojo.Dept;

import java.util.List;

public interface Deptservice {
    /*
    查询所有部门
     */
    List<Dept> findAll();

    /*
    根据id删除部门信息
     */
    void deletByid(Integer id);

    /*
    新增部门
     */
    void add(Dept dept);

    /*
    根据id查询部门
     */
    Dept getById(Integer id);

    /*
    修改部门信息
     */
    void update(Dept dept);
}
