package org.example.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.pojo.Emp;
import org.example.pojo.EmpQueryParam;
import org.example.pojo.PageResult;
import org.example.pojo.Result;
import org.example.service.EmpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/*
员工管理
 */
@Slf4j
@RestController
@RequestMapping("/emps")
public class EmpController {

    @Autowired
    private EmpService empService;
    /*
    分页查询员工数据
     */
    @GetMapping
    public Result list(EmpQueryParam empQueryParam) {
        log.info("员工列表查询，参数：{}", empQueryParam);
        PageResult pageResult = empService.list(empQueryParam);
        return Result.success(pageResult);
    }

    /**
     * 新增员工
     */
    @PostMapping
    public Result add(@RequestBody Emp emp) {
        log.info("新增员工，参数：{}", emp);
        empService.save(emp);
        return Result.success();
    }

    /**
     * 删除员工
     */
    @DeleteMapping
    public Result delete(@RequestParam List<Integer> ids) { // Changed from @RequestParam to @RequestBody
        log.info("删除员工，参数：{}", ids);
        empService.delete(ids);
        return Result.success();
    }

    /*
    查询员工数据
     */
    @GetMapping("/{id}")
    public Result getInfo(@PathVariable Integer id) {
        log.info("查询员工数据，参数：{}", id);
        Emp emp = empService.getInfo(id);
        return Result.success(emp);
    }

    /**
     * 修改员工数据
     */
    @PutMapping
    public Result update(@RequestBody Emp emp) {
        log.info("修改员工数据，参数：{}", emp);
        empService.update(emp);
        return Result.success();
    }

    /**
     * 查询所有员工
     */
    @GetMapping("/list")
    public Result listAll() {
        log.info("查询所有员工数据");
        List<Emp> list = empService.listAll();
        return Result.success(list);
    }


}
