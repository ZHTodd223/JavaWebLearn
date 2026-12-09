package org.example.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.pojo.Emp;
import org.example.pojo.LoginInfo;
import org.example.pojo.Result;
import org.example.service.EmpService;
import org.example.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
public class LoginController {

    @Autowired
    private final EmpService empService;

    public LoginController(EmpService empService) {
        this.empService = empService;
    }

    /**
     * 登录
     *
     * @param emp 登录信息
     * @return 登录结果
     */
    @PostMapping("/login")
    public Result login(@RequestBody Emp emp) {
        log.info("登录请求，用户名：{}", emp.getUsername());
        // 用户名不存在或密码错误时，Service 会直接抛 EmployeeException，
        // 由全局异常处理器统一转成 Result.error，所以这里只处理成功的情况，
        // loginInfo 不会再是 null，原来那个 if 判空已经没有必要了
        LoginInfo loginInfo = empService.login(emp);
        return Result.success(loginInfo);

    }

}
