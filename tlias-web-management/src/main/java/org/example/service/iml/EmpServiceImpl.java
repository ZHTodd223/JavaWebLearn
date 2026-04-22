package org.example.service.iml;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.example.mapper.EmpExpMapper;
import org.example.mapper.EmpLogMapper;
import org.example.mapper.EmpMapper;
import org.example.pojo.*;
import org.example.service.EmpService;
import org.example.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class EmpServiceImpl implements EmpService {

    @Autowired
    private EmpMapper empMapper;
    @Autowired
    private EmpExpMapper empExpMapper;
    @Autowired
    private EmpLogMapper empLogMapper;

    /**
     * 分页查询员工数据
     * @param empQueryParam 查询参数
     * @return 分页结果
     */
    @Override
    public PageResult<Emp> list(EmpQueryParam empQueryParam) {
        //设置分页参数
        PageHelper.startPage(empQueryParam.getPage(),empQueryParam.getPageSize());
        //查询员工数据
        List<Emp> empList = empMapper.list(empQueryParam);
        //封装成分页结果并返回
        PageInfo<Emp> p = new PageInfo<>(empList);
        return new PageResult<Emp>(p.getTotal(),p.getList());
    }

    @Transactional(rollbackFor = Exception.class)// 设置回滚,参数为异常类，表示发生任何异常都回滚
    @Override
    public void save(Emp emp) {
        try {
            //1.保存员工基本信息
            emp.setCreateTime(LocalDateTime.now());
            emp.setUpdateTime(LocalDateTime.now());
            empMapper.insert(emp);
            //2.保存员工工作经历
            List<EmpExpr> empExprs = emp.getExprList();
            if (!empExprs.isEmpty()) {
                //遍历，为工作经历设置员工ID
                for (EmpExpr empExpr : empExprs) {
                    empExpr.setEmpId(emp.getId());
                }
                empExpMapper.insertBatch(empExprs);
            }
        } finally {
            //3.保存员工日志
            EmpLog empLog = new EmpLog(null,LocalDateTime.now(),"新增员工："+emp);
            empLogMapper.insert(empLog);
        }


    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<Integer> ids) {
        //1.删除员工基本信息
        empMapper.deleteByIds(ids);
        //2.删除员工工作经历
        empExpMapper.deleteByEmpIds(ids);
    }

    @Override
    public Emp getInfo(Integer id) {
        //1.查询员工基本信息
        return empMapper.getById(id);
    }

    @Override
    public void update(Emp emp) {
        //1.根据员工ID修改员工基本信息
        emp.setUpdateTime(LocalDateTime.now());
        empMapper.updateById(emp);

        //2.根据员工ID删除员工工作经历
        //2.1.先根据员工ID删除原有的的工作经历
        empExpMapper.deleteByEmpIds(Arrays.asList(emp.getId()));

        //2.2.再保存新的工作经历
        List<EmpExpr> empExprs = emp.getExprList();
        if (!empExprs.isEmpty()) {
            //遍历，为工作经历设置员工ID
            for (EmpExpr empExpr : empExprs) {
                empExpr.setEmpId(emp.getId());
            }
            empExpMapper.insertBatch(empExprs);
        }
    }

    @Override
    public List<Emp> listAll() {
        return empMapper.listAll();

    }

    @Override
    public LoginInfo login(Emp emp) {
        //1.调用mapper接口，根据用户名查询员工信息
        Emp e = empMapper.selectByUsernameAndPassword(emp);

        //2.判断员工是否存在
        if (e != null) {
            log.info("员工信息：{}", e);
            // 生成JWT令牌
            Map<String, Object> claims = new HashMap<>();
            claims.put("id", e.getId());
            claims.put("username", e.getUsername());
            String jwt = JwtUtils.generateToken(claims);
            return new LoginInfo(e.getId(), e.getUsername(), e.getName(), jwt);
        }
        return null;
    }
}
