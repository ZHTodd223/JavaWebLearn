package org.example.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Course {
    private Long id;
    private String name;
    private String description;
    private Integer teacherId;
    private Integer capacity;
    private Integer enrolledCount;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
