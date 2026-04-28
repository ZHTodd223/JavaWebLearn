package org.example.pojo;

import lombok.Data;

@Data
public class StudentQuerParam {
    private String name;
    private Integer degree;
    private Integer clazzId;
    private Integer page;
    private Integer pageSize;
}
