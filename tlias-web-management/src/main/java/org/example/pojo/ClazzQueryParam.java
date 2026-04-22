package org.example.pojo;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
public class ClazzQueryParam {
    private String name;//班级名称
    private Integer page=1;//当前页码
    private Integer pageSize=10;//每页显示数量
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate begin;//开始日期
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate end;//结束日期

}
