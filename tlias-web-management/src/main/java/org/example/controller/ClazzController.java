package org.example.controller;


import lombok.extern.slf4j.Slf4j;
import org.example.pojo.Clazz;
import org.example.pojo.ClazzQueryParam;
import org.example.pojo.PageResult;
import org.example.pojo.Result;
import org.example.service.ClazzService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/clazzs")
@Slf4j


public class ClazzController {

    @Autowired
    private ClazzService clazzService;

    /**
     * 分页查询班级数据
     */
    @GetMapping
    public Result list(ClazzQueryParam clazzQueryParam) {
        log.info("班级列表查询，参数：{}", clazzQueryParam);
        PageResult<Clazz> clazzPageResult = clazzService.list(clazzQueryParam);
        log.info("班级列表查询结果：{}", clazzPageResult);
        return Result.success(clazzPageResult);
    }

    /*
     添加班级
     */
    @PostMapping
    public Result add(@RequestBody Clazz clazz) {
        log.info("添加班级，参数：{}", clazz);
        clazzService.add(clazz);
        return Result.success();
    }

    /**
     * 根据id查询班级
     */
    @GetMapping("/{id}")
    public Result getInfo(@PathVariable Integer id) {
        log.info("查询班级数据，参数：{}", id);
        Clazz clazz = clazzService.getInfo(id);
        return Result.success(clazz);
    }

    /**
     * 修改班级数据
     */
    @PutMapping
    public Result update(@RequestBody Clazz clazz) {
        log.info("修改班级数据，参数：{}", clazz);
        clazzService.update(clazz);
        return Result.success();
    }

    /**
     * 删除班级
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        log.info("删除班级，参数：{}", id);
        clazzService.delete(id);
        return Result.success();
    }
    /**
     * 查询所有班级数据
     */
    @GetMapping("/list")
    public Result listAll() {
        List<Clazz> clazzList = clazzService.listAll();
        return Result.success(clazzList);
    }


}
