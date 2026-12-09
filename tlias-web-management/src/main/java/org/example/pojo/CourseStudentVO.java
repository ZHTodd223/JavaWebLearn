package org.example.pojo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 课程报名学员列表的返回对象
 * 只返回报名记录和学员的基本信息，不返回身份证号、地址等敏感字段
 */
@Data
public class CourseStudentVO {
    private Long enrollmentId; //报名记录ID
    private Long studentId; //学员ID
    private String studentName; //学员姓名
    private String studentNo; //学号
    private LocalDateTime createTime; //报名时间
}
