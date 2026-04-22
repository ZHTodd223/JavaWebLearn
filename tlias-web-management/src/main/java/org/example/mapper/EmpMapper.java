package org.example.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.example.pojo.Emp;
import org.example.pojo.EmpQueryParam;

import java.util.List;
import java.util.Map;

/*
 * 员工信息
 */
@Mapper
public interface EmpMapper {
    /*
    查询所有员工和部门信息
     */
    public List<Emp> list(EmpQueryParam empQueryParam);

    /*
    添加员工信息
     */
    @Options(useGeneratedKeys = true, keyProperty = "id")// 设置主键回填
    @Insert("INSERT INTO emp (username, name, gender, phone, job, salary, image, entry_date, dept_id, create_time, update_time) " +
            "VALUES (#{username}, #{name}, #{gender}, #{phone}, #{job}, #{salary}, #{image}, #{entryDate}, #{deptId}, #{createTime}, #{updateTime})")
    void insert(Emp emp);


    /*
    根据批量删除员工信息
     */
    void deleteByIds(List<Integer> ids);

    /*
    根据员工id查询员工信息
     */
    Emp getById(Integer id);

    /*
    修改员工信息
     */
    void updateById(Emp emp);

    /*
    统计员工职位人数

     */
    List<Map<String, Object>>countEmpJobData();

    /*
    统计员工性别人数
     */
    List<Map<String, Object>> countEmpGenderData();

    /*
    查询所有员工信息
     */
    List<Emp> listAll();

    /*
    根据用户名查询员工信息
     */
    @Select("SELECT id, username, name  FROM emp WHERE username = #{username} and password=#{password}")
    Emp selectByUsernameAndPassword(Emp emp);
}
