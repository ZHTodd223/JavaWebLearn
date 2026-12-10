package org.example;

import org.example.exception.CourseException;
import org.example.mapper.CourseMapper;
import org.example.pojo.CourseCapacityVO;
import org.example.pojo.CourseEnrollmentCountVO;
import org.example.service.impl.ReportServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class CourseReportServiceTest {

    private ReportServiceImpl service(CourseMapper courseMapper) {
        ReportServiceImpl service = new ReportServiceImpl();
        ReflectionTestUtils.setField(service, "courseMapper", courseMapper);
        return service;
    }

    @Test
    void calculatesCapacityAndValidatesLimit() {
        CourseMapper courseMapper = mock(CourseMapper.class);
        ReportServiceImpl service = service(courseMapper);

        CourseCapacityVO normal = new CourseCapacityVO();
        normal.setCapacity(30);
        normal.setEnrolledCount(25);
        CourseCapacityVO zeroCapacity = new CourseCapacityVO();
        zeroCapacity.setCapacity(0);
        zeroCapacity.setEnrolledCount(0);
        when(courseMapper.listCapacityData()).thenReturn(List.of(normal, zeroCapacity));

        List<CourseCapacityVO> result = service.getCourseCapacityData();
        assertEquals(5, result.get(0).getRemainingCount());
        assertEquals(83.33, result.get(0).getUtilizationRate());
        assertEquals(0, result.get(1).getRemainingCount());
        assertEquals(0.0, result.get(1).getUtilizationRate());

        assertThrows(CourseException.class, () -> service.getPopularCourses(0));
        assertThrows(CourseException.class, () -> service.getPopularCourses(101));
        verify(courseMapper, never()).listPopularCourses(anyInt());

        CourseEnrollmentCountVO hot = new CourseEnrollmentCountVO();
        when(courseMapper.listPopularCourses(5)).thenReturn(List.of(hot));
        assertSame(hot, service.getPopularCourses(5).get(0));
    }
}
