package org.example.controller;


import lombok.extern.slf4j.Slf4j;
import org.example.anno.Log;
import org.example.pojo.Dept;
import org.example.pojo.Result;
import org.example.service.Deptservice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Slf4j
@RequestMapping("/depts")
@RestController
public class DeptController {


    @Autowired
    private Deptservice deptservice;


    /*
    获取部门数据
     */
    @GetMapping
    public Result list() {
        log.info("查询全部部门数据");
        List<Dept> deptList= deptservice.findAll();
        return Result.success(deptList);
    }

    /*
    删除部门数据
     */
    @DeleteMapping
    @Log
    public Result delete(Integer id) {
        log.info("删除部门数据为：{}",id);
        deptservice.deletByid(id);
        return Result.success();
    }

    /*
    新增部门数据
     */
    @PostMapping
    @Log
    public Result add(@RequestBody Dept dept) {
        log.info("新增部门数据为：{}",dept);
        deptservice.add(dept);
        return Result.success();
    }

    /*
    查询部门id
     */
    @GetMapping("/{id}")  // 修改：添加路径参数
    public Result getInfo(@PathVariable("id") Integer id) {
        log.info("根据id查询部门：{}",id);
        Dept dept= deptservice.getById(id);
        return Result.success(dept);
    }

    /*
    更新部门数据
     */
    @PutMapping
    @Log
    public Result update(@RequestBody Dept dept) {
        log.info("更新部门数据为：{}",dept);
        deptservice.update(dept);
        return Result.success();
    }
}