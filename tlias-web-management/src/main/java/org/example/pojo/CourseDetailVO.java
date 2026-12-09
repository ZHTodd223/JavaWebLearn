package org.example.pojo;

import lombok.Data;

@Data
public class CourseDetailVO {
    private Long id;
    private String name;
    private String description;
    private Integer teacherId;
    private Integer capacity;
    private Integer enrolledCount;
    private Integer status;
}
