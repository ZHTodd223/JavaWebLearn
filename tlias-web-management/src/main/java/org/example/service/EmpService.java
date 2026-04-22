package org.example.service;

import org.example.pojo.Emp;
import org.example.pojo.EmpQueryParam;
import org.example.pojo.LoginInfo;
import org.example.pojo.PageResult;

import java.util.List;

public interface EmpService {
    /**
     * 分页查询员工数据
     * @param empQueryParam 查询参数
     * @return 分页查询结果
     */
    PageResult<Emp> list(EmpQueryParam empQueryParam);

    /**
     * 保存员工数据
     * @param emp 员工数据
     */
    void save(Emp emp);

    /**
     * 删除员工数据
     * @param ids 员工id列表
     */
    void delete(List<Integer> ids);

    /**
     * 根据员工id查询员工信息
     * @param id 员工id
     * @return 员工信息
     */
    Emp getInfo(Integer id);

    /**
     * 更新员工数据
     * @param emp 员工数据
     */
    void update(Emp emp);

    /**
     * 查询所有员工数据
     * @return 员工列表
     */
    List<Emp> listAll();

    /**
     * 员工登录
     * @param emp 登录信息
     * @return 登录结果
     */
    LoginInfo login(Emp emp);
}
