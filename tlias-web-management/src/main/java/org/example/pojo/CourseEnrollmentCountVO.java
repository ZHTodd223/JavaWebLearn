package org.example.pojo;

import lombok.Data;

/**
 * 课程报名人数统计的返回对象
 * 报名人数统计和热门课程排行榜共用
 */
@Data
public class CourseEnrollmentCountVO {
    private Long courseId; //课程ID
    private String courseName; //课程名称
    private Integer enrolledCount; //已报名人数
}
