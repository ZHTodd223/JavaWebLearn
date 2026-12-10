package org.example.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.pojo.ClazzStudentCount;
import org.example.pojo.CourseCapacityVO;
import org.example.pojo.CourseEnrollmentCountVO;
import org.example.pojo.Result;
import org.example.pojo.StudentDegreeQueryParam;
import org.example.pojo.JobOption;
import org.example.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Slf4j
@RequestMapping("/report")
@RestController
public class ReportController {

    @Autowired
    private ReportService reportService;

    /**
     * 统计员工职位人数
     */
    @GetMapping("/empJobData")
    public Result emoJobData(){
        log.info("统计员工职位人数");
        JobOption jobOption = reportService.getEmpJobData();
        return Result.success(jobOption);
    }

    /**
     * 统计员工性别
     * */
    @GetMapping("/empGenderData")
    public Result empGenderData(){
        log.info("统计员工性别");
        List<Map<String,Object>> genderList = reportService.getEmpGenderData();
        return Result.success(genderList);
    }

    /**
     * 统计每一个班级学生数量
     */
    @GetMapping("/studentCountData")
    public Result studentCountData(){
        log.info("统计学生数量");
        ClazzStudentCount studentCountList = reportService.getStudentCountData();
        return Result.success(studentCountList);
    }

    /**
     * 学员学历统计
     */
    @GetMapping("/studentDegreeData")
    public Result studentDegreeData(){
        log.info("统计学员学历");
        List<StudentDegreeQueryParam> degreeList = reportService.getStudentDegreeData();
        return Result.success(degreeList);
    }

    /**
     * 统计各课程报名人数
     */
    @GetMapping("/courseEnrollmentData")
    public Result courseEnrollmentData(){
        log.info("统计课程报名人数");
        List<CourseEnrollmentCountVO> data = reportService.getCourseEnrollmentData();
        return Result.success(data);
    }

    /**
     * 统计课程容量利用率
     */
    @GetMapping("/courseCapacityData")
    public Result courseCapacityData(){
        log.info("统计课程容量利用率");
        List<CourseCapacityVO> data = reportService.getCourseCapacityData();
        return Result.success(data);
    }

    /**
     * 热门课程排行榜
     */
    @GetMapping("/popularCourses")
    public Result popularCourses(@RequestParam(required = false, defaultValue = "5") Integer limit){
        log.info("查询热门课程排行榜，limit={}", limit);
        List<CourseEnrollmentCountVO> data = reportService.getPopularCourses(limit);
        return Result.success(data);
    }
}
