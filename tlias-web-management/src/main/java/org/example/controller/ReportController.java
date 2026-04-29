package org.example.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.pojo.ClazzStudentCount;
import org.example.pojo.Result;
import org.example.pojo.StudentDgreeQueryParam;
import org.example.pojo.jobOption;
import org.example.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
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
        jobOption jobOption = reportService.getEmoJobData();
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
        List<StudentDgreeQueryParam> degreeList = reportService.getStudentDegreeData();
        return Result.success(degreeList);
    }
}
