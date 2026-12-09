package org.example.service;

import org.example.pojo.ClazzStudentCount;
import org.example.pojo.CourseCapacityVO;
import org.example.pojo.CourseEnrollmentCountVO;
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

    /**
     * 统计各课程报名人数
     */
    List<CourseEnrollmentCountVO> getCourseEnrollmentData();

    /**
     * 统计课程容量和利用率
     */
    List<CourseCapacityVO> getCourseCapacityData();

    /**
     * 热门课程排行榜
     */
    List<CourseEnrollmentCountVO> getPopularCourses(Integer limit);
}
