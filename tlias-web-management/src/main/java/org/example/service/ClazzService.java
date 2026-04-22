package org.example.service;


import org.example.pojo.Clazz;
import org.example.pojo.ClazzQueryParam;
import org.example.pojo.PageResult;

public interface ClazzService {
    /**
     * 分页查询班级数据
     * @param clazzQueryParam 查询参数
     * @return 分页查询结果
     */
    PageResult<Clazz> list(ClazzQueryParam clazzQueryParam);

    /**
     * 添加班级
     * @param clazz 添加的班级数据
     */
    void add(Clazz clazz);
}
