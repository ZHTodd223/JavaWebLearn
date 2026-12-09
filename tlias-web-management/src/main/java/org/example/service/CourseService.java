package org.example.service;

import org.example.pojo.*;

public interface CourseService {
    Long add(CourseCreateDTO dto);
    CourseDetailVO getById(Long id);
    PageResult<Course> list(String name, Integer status, Integer teacherId, Integer page, Integer pageSize);
    void update(Long id, CourseUpdateDTO dto);
    void delete(Long id);
    void updateStatus(Long id, Integer status);
}
