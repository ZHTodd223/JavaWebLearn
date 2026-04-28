package org.example.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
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

    /**
     * 查询班级数据
     * @param id
     * @return
     */
    @Select("select * from clazz where id = #{id}")
    Clazz getInfo(Integer id);

    /**
     * 修改班级数据
     * @param clazz
     */
    void update(Clazz clazz);

    /**
     * 删除班级数据
     * @param id
     */
    @Delete("delete from clazz where id = #{id}")
    void delete(Integer id);

    /*
    查询班级下面的学生
     */
    @Select("select count(*) from student where clazz_id = #{id}")
    int getStudentCount(Integer id);

    /**
     * 查询所有班级数据
     * @return
     */
    List<Clazz> listAll();
}
