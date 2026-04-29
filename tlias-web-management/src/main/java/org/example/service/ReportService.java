package org.example.service;

import org.example.pojo.ClazzStudentCount;
import org.example.pojo.StudentDgreeQueryParam;
import org.example.pojo.jobOption;

import java.util.List;
import java.util.Map;


public interface ReportService {
    /**
     * 生成员工职位
     */
    jobOption getEmoJobData();

    /**
     * 统计员工性别人数
     */
    List<Map<String, Object>> getEmpGenderData();

    /**
     * 统计每一个班级学生数量
     */
    ClazzStudentCount getStudentCountData();

    /**
     * 统计学员学历
     */
    List<StudentDgreeQueryParam> getStudentDegreeData();
}
