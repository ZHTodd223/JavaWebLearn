package org.example.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.pojo.EmpExpr;

import java.util.List;

/**
 * 员工工作经历Mapper
 */
@Mapper
public interface EmpExpMapper {
    /**
     * 批量插入员工工作经历数据
     * @param empExprs 员工工作经历数据
     */
    void insertBatch(List<EmpExpr> empExprs);

    /**
     * 根据员工id列表删除员工工作经历数据
     * @param empIds 员工id列表
     */
    void deleteByEmpIds(List<Integer> empIds);
}
