package org.example.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.pojo.Clazz;
import org.example.pojo.ClazzQueryParam;

import java.util.List;

@Mapper
public interface ClazzMapper {

    /**
     * 分页查询班级数据
     * @param clazzQueryParam 查询参数
     * @return 分页查询结果
     */
    public List<Clazz> list(ClazzQueryParam clazzQueryParam);

    /**
     * 添加班级
     * @param clazz
     */
    void add(Clazz clazz);
}
