package org.example.pojo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 学员已报名课程列表的返回对象
 */
@Data
public class StudentCourseVO {
    private Long enrollmentId; //报名记录ID
    private Long courseId; //课程ID
    private String courseName; //课程名称
    private Integer teacherId; //讲师ID
    private Integer capacity; //课程容量
    private Integer enrolledCount; //已报名人数
    private Integer status; //课程状态：0草稿、1开放报名、2停止报名
    private LocalDateTime createTime; //报名时间
}
