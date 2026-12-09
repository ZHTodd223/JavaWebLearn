package org.example.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.anno.Log;
import org.example.pojo.*;
import org.example.service.CourseService;
import org.example.service.EnrollmentQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


//课程管理

@Slf4j
@RestController
@RequestMapping("/courses")
public class CourseController {
    @Autowired
    private CourseService courseService;
    @Autowired
    private EnrollmentQueryService enrollmentQueryService;

    @PostMapping
    @Log
    public Result add(@RequestBody CourseCreateDTO dto) {
        log.info("新增课程数据为：{}", dto);
        return Result.success(Map.of("id", courseService.add(dto)));
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.success(courseService.getById(id));
    }

    /**
     * 查询指定课程的报名学员列表
     */
    @GetMapping("/{courseId}/students")
    public Result students(@PathVariable Long courseId) {
        return Result.success(enrollmentQueryService.listStudentsByCourse(courseId));
    }

    @GetMapping
    public Result list(@RequestParam(required = false) String name,
                       @RequestParam(required = false) Integer status,
                       @RequestParam(required = false) Integer teacherId,
                       @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(courseService.list(name, status, teacherId, page, pageSize));
    }

    @PutMapping("/{id}")
    @Log
    public Result update(@PathVariable Long id, @RequestBody CourseUpdateDTO dto) {
        courseService.update(id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Log
    public Result delete(@PathVariable Long id) {
        courseService.delete(id);
        return Result.success();
    }

    @PatchMapping("/{id}/status")
    @Log
    public Result updateStatus(@PathVariable Long id, @RequestBody CourseStatusDTO dto) {
        courseService.updateStatus(id, dto.getStatus());
        return Result.success();
    }
}
