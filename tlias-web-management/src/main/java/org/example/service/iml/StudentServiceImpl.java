package org.example.service.iml;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.example.mapper.StudentMapper;
import org.example.exception.StudentException;
import org.example.pojo.PageResult;
import org.example.pojo.Student;
import org.example.pojo.StudentQuerParam;
import org.example.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Override
    public Student getInfoByid(Integer id) {
        return studentMapper.getInfoByid(id);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(Student student) {
        if (student.getId() == null || studentMapper.getInfoByid(student.getId()) == null) {
            throw new StudentException("学员不存在");
        }
        student.setUpdateTime(LocalDateTime.now());
        if (studentMapper.update(student) == 0 && studentMapper.getInfoByid(student.getId()) == null) {
            throw new StudentException("学员不存在");
        }
    }

    @Override
    public void delete(List<Integer> id) {
        studentMapper.delete(id);
    }

    @Override
    public void violation(Integer id, Integer score) {
        studentMapper.violation(id, score);
    }
}
