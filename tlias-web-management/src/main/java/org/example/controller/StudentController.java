package org.example.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.pojo.PageResult;
import org.example.pojo.Result;
import org.example.pojo.Student;
import org.example.pojo.StudentQuerParam;
import org.example.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@Slf4j
@RequestMapping("/students")
public class StudentController {

    @Autowired
    private StudentService studentService;
    /**
     * 分页查询学生信息
     */
    @GetMapping
    public Result list(StudentQuerParam studentQuerParam){
        log.info("学生列表查询，参数：{}", studentQuerParam);
        PageResult pageResult = studentService.list(studentQuerParam);
        return Result.success(pageResult);
    }

    /**
     * 添加学生信息
     */
    @PostMapping
    public Result add(@RequestBody Student student){
        log.info("添加学生信息，参数：{}", student);
        studentService.add(student);
        return Result.success();
    }
}
