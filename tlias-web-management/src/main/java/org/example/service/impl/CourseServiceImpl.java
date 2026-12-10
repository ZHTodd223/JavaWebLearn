package org.example.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.example.exception.CourseException;
import org.example.mapper.CourseMapper;
import org.example.mapper.EmpMapper;
import org.example.pojo.*;
import org.example.service.CourseService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseServiceImpl implements CourseService {
    @Autowired
    private CourseMapper courseMapper;
    @Autowired
    private EmpMapper empMapper;

    @Override
    public Long add(CourseCreateDTO dto) {
        String name = validate(dto.getName(), dto.getDescription(), dto.getTeacherId(), dto.getCapacity(), true);
        Course course = new Course();
        course.setName(name);
        course.setDescription(dto.getDescription());
        course.setTeacherId(dto.getTeacherId());
        course.setCapacity(dto.getCapacity());
        course.setStatus(0);
        course.setEnrolledCount(0);
        if (courseMapper.add(course) != 1 || course.getId() == null) {
            throw new CourseException("新增课程失败");
        }
        return course.getId();
    }

    @Override
    public CourseDetailVO getById(Long id) {
        CourseDetailVO vo = new CourseDetailVO();
        BeanUtils.copyProperties(requireCourse(id), vo);
        return vo;
    }

    @Override
    public PageResult<Course> list(String name, Integer status, Integer teacherId, Integer page, Integer pageSize) {
        if (page == null || page < 1 || pageSize == null || pageSize < 1 || pageSize > 100) {
            throw new CourseException("页码必须大于等于1，每页数量必须在1到100之间");
        }
        if (status != null) validateStatus(status);
        PageHelper.startPage(page, pageSize);
        List<Course> courses = courseMapper.list(name, status, teacherId);
        PageInfo<Course> result = new PageInfo<>(courses);
        return new PageResult<>(result.getTotal(), result.getList());
    }

    @Override
    public void update(Long id, CourseUpdateDTO dto) {
        Course course = requireCourse(id);
        String name = validate(dto.getName(), dto.getDescription(), dto.getTeacherId(), dto.getCapacity(), false);
        if (dto.getCapacity() < course.getEnrolledCount()) {
            throw new CourseException("课程容量不能小于已报名人数");
        }
        course.setName(name);
        course.setDescription(dto.getDescription());
        course.setTeacherId(dto.getTeacherId());
        course.setCapacity(dto.getCapacity());
        // SQL 再次检查报名人数，防止检查后并发报名导致容量不足。
        if (courseMapper.update(course) == 0) {
            requireCourse(id);
            throw new CourseException("课程容量不能小于已报名人数");
        }
    }

    @Override
    public void delete(Long id) {
        requireCourse(id);
        if (courseMapper.countEnrollments(id) > 0) {
            throw new CourseException("课程已有报名记录，不能删除");
        }
        try {
            if (courseMapper.delete(id) == 0) throw new CourseException("课程不存在");
        } catch (DataIntegrityViolationException e) {
            // 外键约束保护检查后新增报名记录的情况。
            throw new CourseException("课程存在关联记录，不能删除");
        }
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        requireCourse(id);
        validateStatus(status);
        if (courseMapper.updateStatus(id, status) == 0) {
            requireCourse(id);
        }
    }

    private Course requireCourse(Long id) {
        Course course = courseMapper.getById(id);
        if (course == null) throw new CourseException("课程不存在");
        return course;
    }

    private void validateStatus(Integer status) {
        if (status == null || status < 0 || status > 2) throw new CourseException("课程状态只能为0、1或2");
    }

    private String validate(String name, String description, Integer teacherId, Integer capacity, boolean creating) {
        if (name == null || name.trim().isEmpty() || name.trim().length() > 100) {
            throw new CourseException("课程名称去除首尾空格后长度必须为1到100");
        }
        if (description != null && description.length() > 500) throw new CourseException("课程描述不能超过500个字符");
        if (capacity == null || capacity < 1 || (creating && capacity > 10000)) {
            throw new CourseException(creating ? "课程容量必须在1到10000之间" : "课程容量必须为正整数");
        }
        if (teacherId != null && empMapper.getById(teacherId) == null) throw new CourseException("讲师不存在");
        return name.trim();
    }
}
