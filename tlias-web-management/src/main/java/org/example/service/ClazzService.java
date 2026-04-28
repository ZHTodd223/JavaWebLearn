package org.example.service;


import org.example.pojo.Clazz;
import org.example.pojo.ClazzQueryParam;
import org.example.pojo.PageResult;

import java.util.List;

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

    /**
     * 根据id查询班级数据
     */
    Clazz getInfo(Integer id);

    /**
     * 修改班级数据
     */
    void update(Clazz clazz);

    /**
     * 删除班级数据
     */
    void delete(Integer id);

    /**
     * 查询所有班级数据
     */
    List<Clazz> listAll();
}
