package org.example.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.example.exception.EmployeeException;
import org.example.mapper.EmpExpMapper;
import org.example.mapper.EmpLogMapper;
import org.example.mapper.EmpMapper;
import org.example.pojo.*;
import org.example.service.EmpService;
import org.example.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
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
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    /**
     * 分页查询员工数据
     * @param empQueryParam 查询参数
     * @return 分页结果
     */
    @Override
    public PageResult<Emp> list(EmpQueryParam empQueryParam) {
        // 1.分页参数：EmpQueryParam 自带默认值，但查询串写成 page= 时绑定结果是 null，
        //   这里统一兜底并限制上限，避免 pageSize=0 被 PageHelper 当成"不分页"把整表查出来
        Integer page = empQueryParam.getPage() == null ? 1 : empQueryParam.getPage();
        Integer pageSize = empQueryParam.getPageSize() == null ? 10 : empQueryParam.getPageSize();
        if (page < 1 || pageSize < 1 || pageSize > 100) {
            throw new EmployeeException("页码必须大于等于1，每页数量必须在1到100之间");
        }
        empQueryParam.setPage(page);
        empQueryParam.setPageSize(pageSize);
        //2.设置分页参数
        PageHelper.startPage(page, pageSize);
        //3.查询员工数据
        List<Emp> empList = empMapper.list(empQueryParam);
        //4.封装成分页结果并返回
        PageInfo<Emp> p = new PageInfo<>(empList);
        return new PageResult<Emp>(p.getTotal(),p.getList());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void save(Emp emp) {
        // 0. 必填校验：username 是表中唯一带 UNIQUE NOT NULL 的业务字段，
        //    缺失或超长原本会变成 SQL 报错、前端只看到"程序出错啦~"，这里提前给出可读提示
        String username = emp.getUsername() == null ? null : emp.getUsername().trim();
        if (username == null || username.isEmpty() || username.length() > 100) {
            throw new EmployeeException("用户名去除首尾空格后长度必须为1到100");
        }
        emp.setUsername(username);
        if (emp.getName() != null && emp.getName().length() > 100) {
            throw new EmployeeException("姓名不能超过100个字符");
        }

        // 1. 密码处理：必须在 insert 之前
        String rawPassword = emp.getPassword();
        if (rawPassword == null || rawPassword.isBlank()) {
            rawPassword = "123456";                 // Tlias 默认密码
        }
        emp.setPassword(passwordEncoder.encode(rawPassword));

        // 2. 时间字段
        emp.setCreateTime(LocalDateTime.now());
        emp.setUpdateTime(LocalDateTime.now());

        // 3. 保存员工基本信息
        empMapper.insert(emp);

        // 4. 保存工作经历（注意判空）
        List<EmpExpr> empExprs = emp.getExprList();
        if (empExprs != null && !empExprs.isEmpty()) {
            for (EmpExpr empExpr : empExprs) {
                empExpr.setEmpId(emp.getId());
            }
            empExpMapper.insertBatch(empExprs);
        }

        // 5. 记录日志：业务成功后，不放 finally
        EmpLog empLog = new EmpLog(null, LocalDateTime.now(), "新增员工：" + emp);
        empLogMapper.insert(empLog);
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

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(Emp emp) {
        //0.校验：username 是唯一带 UNIQUE NOT NULL 的业务字段，传了就必须是 1~100 字符，
        //  与 save() 保持一致；传 null 表示本次不修改用户名
        if (emp.getUsername() != null) {
            String username = emp.getUsername().trim();
            if (username.isEmpty() || username.length() > 100) {
                throw new EmployeeException("用户名去除首尾空格后长度必须为1到100");
            }
            emp.setUsername(username);
        }

        //1.根据员工ID修改员工基本信息
        emp.setUpdateTime(LocalDateTime.now());
        if (empMapper.updateById(emp) == 0 && empMapper.getById(emp.getId()) == null) {
            // 用业务异常而不是 IllegalStateException：
            // IllegalStateException 会被兜底处理器捕获，前端只能看到"程序出错啦~"，看不到真实原因
            throw new EmployeeException("员工不存在");
        }

        //2.根据员工ID删除员工工作经历
        //2.1.先根据员工ID删除原有的的工作经历
        empExpMapper.deleteByEmpIds(Arrays.asList(emp.getId()));

        //2.2.再保存新的工作经历
        //  exprList 可能为 null：前端只修改基本信息时不会传工作经历，参考 save() 的判空方式
        List<EmpExpr> empExprs = emp.getExprList();
        if (empExprs != null && !empExprs.isEmpty()) {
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
        // 1. 根据用户名查询员工
        //    注意：SQL 里只按 username 过滤，因为库里存的是 BCrypt 密文，
        //    同一个明文每次加密结果都不同，没法再把 password 拼进 where 条件里比对
        Emp e = empMapper.selectByUsername(emp);

        // 2. 员工不存在：抛业务异常，由 GlobalExceptionHandler 转成 Result.error 返回前端
        //    安全提示：这里的提示语和下面的"密码错误"区分开了，方便内部排查。
        //    如果是对外开放的系统，建议两处统一改成"用户名或密码错误"，
        //    否则攻击者可以拿提示语判断某个账号是否真实存在（账号枚举攻击）
        if (e == null) {
            throw new EmployeeException("员工不存在");
        }

        // 3. 校验密码：matches(用户输入的明文, 数据库里的密文)
        //    BCrypt 自带盐值，必须用 matches 校验，不能拿 encode 后的结果做 equals 比较
        if (!passwordEncoder.matches(emp.getPassword(), e.getPassword())) {
            throw new EmployeeException("密码错误");
        }

        // 4. 校验通过，生成 JWT 令牌
        //    日志只记录 id 和用户名：Emp 用了 @Data，toString 会把 password 字段一起打出来，
        //    直接打印整个对象等于把密码密文写进了日志文件
        log.info("登录成功，员工ID：{}，用户名：{}", e.getId(), e.getUsername());
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", e.getId());
        claims.put("username", e.getUsername());
        String jwt = JwtUtils.generateToken(claims);
        return new LoginInfo(e.getId(), e.getUsername(), e.getName(), jwt);
    }
}
