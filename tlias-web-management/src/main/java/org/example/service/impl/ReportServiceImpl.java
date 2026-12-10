package org.example.service.impl;

import org.example.exception.CourseException;
import org.example.mapper.CourseMapper;
import org.example.mapper.EmpMapper;
import org.example.mapper.StudentMapper;
import org.example.pojo.ClazzStudentCount;
import org.example.pojo.CourseCapacityVO;
import org.example.pojo.CourseEnrollmentCountVO;
import org.example.pojo.StudentDegreeQueryParam;
import org.example.pojo.JobOption;
import org.example.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private EmpMapper empMapper;
    @Autowired
    private StudentMapper studentMapper;
    @Autowired
    private CourseMapper courseMapper;

    @Override
    public JobOption getEmpJobData() {
        //1.调用mapper接口，获取统计数据
        List<Map<String,Object>> rawList = empMapper.countEmpJobData();//map:pos=教研，主管，num=1
        //2.组装结果，并返回
        List<Object> jobList = rawList.stream().map(dataMap -> dataMap.get("pos")).toList();
        List<Object> dataList = rawList.stream().map(dataMap -> dataMap.get("num")).toList();
        return new JobOption(jobList, dataList);
    }

    @Override
    public List<Map<String, Object>> getEmpGenderData() {
        return empMapper.countEmpGenderData();
    }

    @Override
    public ClazzStudentCount getStudentCountData() {
        List<Map<String, Object>> list = studentMapper.getStudentCountData();
        List<String> clazzList = list.stream().map(dataMap -> (String) dataMap.get("clazzName")).toList();
        List<Integer> dataList = list.stream().map(dataMap -> {
            Object count = dataMap.get("studentCount");
            return count != null ? ((Number) count).intValue() : 0;
        }).toList();
        return new ClazzStudentCount(clazzList, dataList);
    }

    @Override
    public List<StudentDegreeQueryParam> getStudentDegreeData() {
        List<Map<String, Object>> list = studentMapper.countStudentDegreeData();
        return list.stream().map(dataMap -> {
            String name = (String) dataMap.get("name");
            Object valueObj = dataMap.get("value");
            Integer value = valueObj != null ? ((Number) valueObj).intValue() : 0;
            return new StudentDegreeQueryParam(name, value);
        }).toList();
    }

    @Override
    public List<CourseEnrollmentCountVO> getCourseEnrollmentData() {
        // 直接读取 course 表的已报名人数，没有报名的课程 enrolled_count 为 0，同样参与统计
        return courseMapper.listEnrollmentCountData();
    }

    @Override
    public List<CourseCapacityVO> getCourseCapacityData() {
        List<CourseCapacityVO> list = courseMapper.listCapacityData();
        for (CourseCapacityVO vo : list) {
            // 兼容历史异常数据：容量为 null 时按 0 处理
            int capacity = vo.getCapacity() == null ? 0 : vo.getCapacity();
            int enrolledCount = vo.getEnrolledCount() == null ? 0 : vo.getEnrolledCount();
            vo.setRemainingCount(capacity - enrolledCount);

            // 使用 BigDecimal 做除法，避免整数除法并保留两位小数；容量为 0 时返回 0，避免除零
            double rate = 0;
            if (capacity > 0) {
                rate = BigDecimal.valueOf(enrolledCount)
                        .multiply(BigDecimal.valueOf(100))
                        .divide(BigDecimal.valueOf(capacity), 2, RoundingMode.HALF_UP)
                        .doubleValue();
            }
            vo.setUtilizationRate(rate);
        }
        return list;
    }

    @Override
    public List<CourseEnrollmentCountVO> getPopularCourses(Integer limit) {
        if (limit == null || limit < 1 || limit > 100) {
            throw new CourseException("limit 必须在1到100之间");
        }
        return courseMapper.listPopularCourses(limit);
    }
}
