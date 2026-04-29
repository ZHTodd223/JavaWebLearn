package org.example.service.iml;

import org.example.mapper.EmpMapper;
import org.example.mapper.StudentMapper;
import org.example.pojo.ClazzStudentCount;
import org.example.pojo.StudentDgreeQueryParam;
import org.example.pojo.jobOption;
import org.example.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private EmpMapper empMapper;
    @Autowired
    private StudentMapper StudentMapper;

    @Override
    public jobOption getEmoJobData() {
        //1.调用mapper接口，获取统计数据
        List<Map<String,Object>>List = empMapper.countEmpJobData();//map:pos=教研，主管，num=1
        //2.组装结果，并返回
        List<Object> jobList = List.stream().map(dataMap -> dataMap.get("pos")).toList();
        List<Object> dataList = List.stream().map(dataMap -> dataMap.get("num")).toList();
        return new jobOption(jobList,dataList);
    }

    @Override
    public List<Map<String, Object>> getEmpGenderData() {
        return empMapper.countEmpGenderData();
    }

    @Override
    public ClazzStudentCount getStudentCountData() {
        List<Map<String, Object>> list = StudentMapper.getStudentCountData();
        List<String> clazzList = list.stream().map(dataMap -> (String) dataMap.get("clazzName")).toList();
        List<Integer> dataList = list.stream().map(dataMap -> {
            Object count = dataMap.get("studentCount");
            return count != null ? ((Number) count).intValue() : 0;
        }).toList();
        return new ClazzStudentCount(clazzList, dataList);
    }

    @Override
    public List<StudentDgreeQueryParam> getStudentDegreeData() {
        List<Map<String, Object>> list = StudentMapper.countStudentDegreeData();
        return list.stream().map(dataMap -> {
            String name = (String) dataMap.get("name");
            Object valueObj = dataMap.get("value");
            Integer value = valueObj != null ? ((Number) valueObj).intValue() : 0;
            return new StudentDgreeQueryParam(name, value);
        }).toList();
    }
}
