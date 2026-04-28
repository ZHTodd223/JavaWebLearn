package org.example.service.iml;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.example.mapper.StudentMapper;
import org.example.pojo.Emp;
import org.example.pojo.PageResult;
import org.example.pojo.Student;
import org.example.pojo.StudentQuerParam;
import org.example.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class StudentServiceImpl implements StudentService {
    @Autowired
    private StudentMapper studentMapper;
    @Override
    public PageResult list(StudentQuerParam studentQuerParam) {
        //设置分页参数
        PageHelper.startPage(studentQuerParam.getPage(),studentQuerParam.getPageSize());
        //查询学生数据
        List<Student> studentList = studentMapper.list(studentQuerParam);
        log.info("查询结果：{}", studentList);
        //封装成分页结果并返回
        PageInfo<Student> StudentList = new PageInfo<>(studentList);
        return new PageResult<Student>(StudentList.getTotal(),StudentList.getList());

    }

    @Override
    public void add(Student student) {
        student.setCreateTime(LocalDateTime.now());
        student.setUpdateTime(LocalDateTime.now());
        studentMapper.add(student);
    }
}
