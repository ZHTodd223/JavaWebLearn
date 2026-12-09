package org.example.pojo;

import lombok.Data;

/**
 * 课程容量利用率统计的返回对象
 */
@Data
public class CourseCapacityVO {
    private Long courseId; //课程ID
    private String courseName; //课程名称
    private Integer capacity; //课程容量
    private Integer enrolledCount; //已报名人数
    private Integer remainingCount; //剩余名额
    private Double utilizationRate; //容量利用率，单位为百分比，保留两位小数
}
