package org.example.mapper;


import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.example.pojo.Student;
import org.example.pojo.StudentQueryParam;

import java.util.List;
import java.util.Map;

@Mapper
public interface StudentMapper {
    /**
     * 分页查询学生信息
     * @param studentQuerParam 查询参数
     * @return 学生列表
     */
    List<Student> list(StudentQueryParam studentQuerParam);

    /**
     * 新增学生信息
     * @param student 学生信息
     */
    void add(Student student);

    int update(Student student);

    /**
     * 根据id查询学生信息
     * @param id 学生id
     * @return 学生信息
     */
    @Select("select * from student where id = #{id}")
    Student getInfoById(Integer id);

    /**
     * 删除学生信息
     */
    void delete(List<Integer> id);

    /**
     * 扣分
     * @return 影响的行数，0 表示该学员不存在
     */
    @Update("update student set violation_score = violation_score + #{score}, violation_count=violation_count+1 where id = #{id}")
    int violation(Integer id, Integer score);

    /**
     * 查询每个班级学生数量
     */

    List<Map<String, Object>> getStudentCountData();

    /**
     * 查询所有学生信息
     */
    Object listAll();

    /*
     * 统计学员学历信息
     */
    List<Map<String, Object>> countStudentDegreeData();
}
