package org.example.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.pojo.PageResult;
import org.example.pojo.Result;
import org.example.pojo.Student;
import org.example.pojo.StudentQueryParam;
import org.example.service.EnrollmentQueryService;
import org.example.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Slf4j
@RequestMapping("/students")
public class StudentController {

    @Autowired
    private StudentService studentService;
    @Autowired
    private EnrollmentQueryService enrollmentQueryService;
    /**
     * 分页查询学生信息
     */
    @GetMapping
    public Result list(StudentQueryParam studentQuerParam){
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

    /**
     * 根据id查询学生信息
     */
    @GetMapping("/{id}")
    public Result getInfoById(@PathVariable Integer id){
        log.info("查询学生信息，参数：{}", id);
        Student student = studentService.getInfoById(id);
        return Result.success(student);
    }

    /**
     * 查询指定学员已报名的课程列表
     */
    @GetMapping("/{studentId}/courses")
    public Result courses(@PathVariable Integer studentId){
        return Result.success(enrollmentQueryService.listCoursesByStudent(studentId));
    }

    /**
     * 修改学生信息
     */
    @PutMapping
    public Result update(@RequestBody Student student){
        log.info("修改学生信息，参数：{}", student);
        studentService.update(student);
        return Result.success();
    }

    /**
     * 删除学生信息
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable List<Integer> id){
        log.info("删除学生信息，参数：{}", id);
        studentService.delete(id);
        return Result.success();
    }

    /**
     * 扣除学生分数
     */
    @PutMapping("/violation/{id}/{score}")
    public Result violation(@PathVariable Integer id, @PathVariable Integer score){
        log.info("扣除学生分数，参数：id={}, score={}", id, score);
        studentService.violation(id, score);
        return Result.success();
    }

}
