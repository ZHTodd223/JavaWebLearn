package org.example.service;

import org.example.pojo.PageResult;
import org.example.pojo.Student;
import org.example.pojo.StudentQueryParam;

import java.util.List;

public interface StudentService {

    /**
     * 分页查询学生信息
     */
    PageResult list(StudentQueryParam studentQuerParam);

    /**
     * 添加学生
     */
    void add(Student student);

    /**
     * 根据id查询学生信息
     */
    Student getInfoById(Integer id);

    /**
     * 修改学生信息
     */
    void update(Student student);

    /**
     * 删除学生信息
     */
    void delete(List<Integer> id);

    /**
     * 添加学生违规信息
     */
    void violation(Integer id, Integer score);
}

