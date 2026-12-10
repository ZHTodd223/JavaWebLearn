package org.example.pojo;

import lombok.Data;

@Data
public class StudentQueryParam {
    private String name;
    private Integer degree;
    private Integer clazzId;
    // 与 EmpQueryParam/ClazzQueryParam 一致：不传分页参数时用默认值，
    // 否则 PageHelper.startPage(null, null) 会直接抛空指针
    private Integer page = 1;
    private Integer pageSize = 10;
}
