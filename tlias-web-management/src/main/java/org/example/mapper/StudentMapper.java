package org.example.mapper;


import org.apache.ibatis.annotations.Mapper;
import org.example.pojo.Student;
import org.example.pojo.StudentQuerParam;

import java.util.List;

@Mapper
public interface StudentMapper {
    /**
     * 分页查询学生信息
     * @param studentQuerParam 查询参数
     * @return 学生列表
     */
    List<Student> list(StudentQuerParam studentQuerParam);

    /**
     * 新增学生信息
     * @param student 学生信息
     */
    void add(Student student);
}
