package org.example.service;

import org.example.pojo.PageResult;
import org.example.pojo.Student;
import org.example.pojo.StudentQuerParam;

public interface StudentService {

    /**
     * 分页查询学生信息
     */
    PageResult list(StudentQuerParam studentQuerParam);

    /**
     * 添加学生
     */
    void add(Student student);
}

