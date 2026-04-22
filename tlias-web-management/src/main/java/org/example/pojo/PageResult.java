package org.example.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 员工分页查询结果封装类
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
public class PageResult<T> {
    private Long total; //总记录数
    private List<T> rows; //当前页数据
}
