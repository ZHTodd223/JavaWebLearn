package org.example;

import org.example.exception.CourseException;
import org.example.mapper.CourseMapper;
import org.example.mapper.EmpMapper;
import org.example.pojo.*;
import org.example.service.impl.CourseServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class CourseServiceTest {
    @Test
    void checksCreationAndDeletion() {
        CourseMapper mapper = mock(CourseMapper.class);
        CourseServiceImpl service = new CourseServiceImpl();
        ReflectionTestUtils.setField(service, "courseMapper", mapper);
        ReflectionTestUtils.setField(service, "empMapper", mock(EmpMapper.class));
        CourseCreateDTO dto = new CourseCreateDTO();
        dto.setName(" Java ");
        dto.setCapacity(30);
        when(mapper.add(any())).thenAnswer(call -> {
            Course course = call.getArgument(0);
            assertEquals("Java", course.getName());
            course.setId(101L);
            return 1;
        });
        assertEquals(101L, service.add(dto));
        dto.setCapacity(10001);
        assertThrows(CourseException.class, () -> service.add(dto));
        when(mapper.getById(1L)).thenReturn(new Course());
        when(mapper.countEnrollments(1L)).thenReturn(1, 0);
        assertThrows(CourseException.class, () -> service.delete(1L));
        verify(mapper, never()).delete(anyLong());
        when(mapper.delete(1L)).thenThrow(new org.springframework.dao.DataIntegrityViolationException("foreign key"));
        assertThrows(CourseException.class, () -> service.delete(1L));
        assertThrows(CourseException.class, () -> service.list(null, 3, null, 1, 10));
    }

    @Test
    void rejectsCapacityWhenConcurrentUpdateFails() {
        CourseMapper mapper = mock(CourseMapper.class);
        CourseServiceImpl service = new CourseServiceImpl();
        ReflectionTestUtils.setField(service, "courseMapper", mapper);
        ReflectionTestUtils.setField(service, "empMapper", mock(EmpMapper.class));
        Course course = new Course();
        course.setEnrolledCount(5);
        when(mapper.getById(1L)).thenReturn(course);
        when(mapper.update(any())).thenReturn(0);
        CourseUpdateDTO dto = new CourseUpdateDTO();
        dto.setName("Java");
        dto.setCapacity(10);
        assertThrows(CourseException.class, () -> service.update(1L, dto));
    }
}
