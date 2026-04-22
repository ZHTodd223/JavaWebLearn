package org.example.service.iml;

import org.example.mapper.EmpMapper;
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
}
