package org.example.pojo;

import lombok.Data;

@Data
public class CourseCreateDTO {
    private String name;
    private String description;
    private Integer teacherId;
    private Integer capacity;
    private Integer status;
}