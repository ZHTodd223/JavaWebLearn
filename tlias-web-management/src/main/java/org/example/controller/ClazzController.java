package org.example.controller;


import lombok.extern.slf4j.Slf4j;
import org.example.pojo.Clazz;
import org.example.pojo.ClazzQueryParam;
import org.example.pojo.PageResult;
import org.example.pojo.Result;
import org.example.service.ClazzService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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
    public Result list(ClazzQueryParam clazzQuerParam) {
        log.info("班级列表查询，参数：{}", clazzQuerParam);
        PageResult<Clazz> clazzPageResult = clazzService.list(clazzQuerParam);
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


}
