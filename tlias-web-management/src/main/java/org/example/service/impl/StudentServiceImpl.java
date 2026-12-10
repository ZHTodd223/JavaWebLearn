package org.example.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.example.mapper.StudentMapper;
import org.example.exception.StudentException;
import org.example.pojo.PageResult;
import org.example.pojo.Student;
import org.example.pojo.StudentQueryParam;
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
    public PageResult list(StudentQueryParam studentQuerParam) {
        // 1. 分页参数：查询串里传空值（如 page=）时绑定结果是 null，这里补默认值再校验，
        //    与 CourseServiceImpl.list 的规则保持一致，避免 pageSize=0 时查出全部数据
        Integer page = studentQuerParam.getPage() == null ? 1 : studentQuerParam.getPage();
        Integer pageSize = studentQuerParam.getPageSize() == null ? 10 : studentQuerParam.getPageSize();
        if (page < 1 || pageSize < 1 || pageSize > 100) {
            throw new StudentException("页码必须大于等于1，每页数量必须在1到100之间");
        }
        studentQuerParam.setPage(page);
        studentQuerParam.setPageSize(pageSize);
        //2.设置分页参数
        PageHelper.startPage(page, pageSize);
        //3.查询学生数据
        List<Student> studentList = studentMapper.list(studentQuerParam);
        log.info("查询结果：{}", studentList);
        //4.封装成分页结果并返回
        PageInfo<Student> pageInfo = new PageInfo<>(studentList);
        return new PageResult<Student>(pageInfo.getTotal(), pageInfo.getList());

    }

    @Override
    public void add(Student student) {
        // 姓名是表中唯一的非空字段，缺失或超长会变成数据库报错，这里提前拦住
        String name = student.getName() == null ? null : student.getName().trim();
        if (name == null || name.isEmpty() || name.length() > 100) {
            throw new StudentException("学员姓名去除首尾空格后长度必须为1到100");
        }
        student.setName(name);
        student.setCreateTime(LocalDateTime.now());
        student.setUpdateTime(LocalDateTime.now());
        studentMapper.add(student);
    }

    @Override
    public Student getInfoById(Integer id) {
        return studentMapper.getInfoById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(Student student) {
        if (student.getId() == null || studentMapper.getInfoById(student.getId()) == null) {
            throw new StudentException("学员不存在");
        }
        student.setUpdateTime(LocalDateTime.now());
        if (studentMapper.update(student) == 0 && studentMapper.getInfoById(student.getId()) == null) {
            throw new StudentException("学员不存在");
        }
    }

    @Override
    public void delete(List<Integer> id) {
        studentMapper.delete(id);
    }

    @Override
    public void violation(Integer id, Integer score) {
        // 扣分必须是正整数：负数会把违纪扣分减回去，0 则会凭空增加一次违纪次数
        if (score == null || score < 1) {
            throw new StudentException("扣分必须为正整数");
        }
        // 更新语句带 where id = ?，影响行数为 0 说明学员不存在，不能静默返回成功
        if (studentMapper.violation(id, score) == 0) {
            throw new StudentException("学员不存在");
        }
    }
}
