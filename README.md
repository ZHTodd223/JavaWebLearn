# Tlias 学习管理系统

一个用于练习 Java Web 三层架构的教学管理后端项目：部门、员工、班级、学员、课程的增删改查，以及课程报名/退课、统计报表、操作日志和文件上传。

前端使用已经构建好的静态文件（不是 Vue 源码），由 Nginx 托管页面并把 `/api` 反向代理到本机后端 8080 端口。

## 技术栈

后端按实际 `pom.xml` 与源码统计，未使用任何未列出的框架：

| 类别 | 实际使用 |
| --- | --- |
| 语言 / 运行时 | Java 21 |
| 框架 | Spring Boot 3.3.7（Web + AOP） |
| 持久层 | MyBatis（mybatis-spring-boot-starter 3.0.4），注解与 XML 混用 |
| 分页 | PageHelper 2.1.0 |
| 数据库 | MySQL 8（mysql-connector-j） |
| 令牌 | jjwt 0.11.5（HS256） |
| 密码哈希 | spring-security-crypto 中的 `BCryptPasswordEncoder`（未引入完整 Spring Security） |
| 对象简化 | Lombok |
| 文件存储 | 阿里云 OSS SDK 3.18.4 |
| 前端 | 已构建静态文件 + Nginx 反向代理 |
| 测试 | JUnit 5、Mockito、Spring Boot Test、MyBatis Test、独立 MySQL 测试库 |

## 目录结构

- `tlias-web-management/`：后端源码（Controller → Service → Mapper 三层）。
- `frontend/`：已构建的前端静态文件，无须 Node.js 或 npm 构建。
- `nginx/nginx.conf`：Nginx 示例配置，监听 90 端口。
- `database/dev-schema.sql`：按现有实体和 Mapper 推导的建表脚本，只用于新建空库。
- `database/dev-sample-data.sql`：虚构示例数据，仅供空的开发库导入。
- `scripts/`：本机 Windows 启动脚本（`start-backend.ps1`、`start-frontend.ps1`）。

## 已实现的业务模块

所有接口统一返回 `Result`（`code` 1 成功 / 0 失败，`msg` 提示，`data` 数据）。除 `POST /login` 外，其余接口都要求请求头带 `token`，由 `TokenInterceptor` 校验 JWT。

| 模块 | 主要接口 | 说明 |
| --- | --- | --- |
| 登录 | `POST /login` | 用户名 + 密码换取 JWT |
| 部门 | `GET/POST/PUT /depts`、`GET /depts/{id}`、`DELETE /depts?id=` | 删除前检查部门下是否还有员工 |
| 员工 | `GET /emps`（分页）、`GET /emps/{id}`、`GET /emps/list`、`POST /emps`、`PUT /emps`、`DELETE /emps?ids=` | 含工作经历（`emp_expr`）联动维护，新增/修改写 `emp_log` |
| 班级 | `GET /clazzs`（分页）、`GET /clazzs/{id}`、`GET /clazzs/list`、`POST /clazzs`、`PUT /clazzs`、`DELETE /clazzs/{id}` | 删除前检查班级下是否还有学员 |
| 学员 | `GET /students`（分页）、`GET /students/{id}`、`POST/PUT /students`、`DELETE /students/{id}`、`PUT /students/violation/{id}/{score}` | 违纪扣分累加次数与分数 |
| 课程 | `GET /courses`（分页）、`GET /courses/{id}`、`POST /courses`、`PUT /courses/{id}`、`DELETE /courses/{id}`、`PATCH /courses/{id}/status` | 状态：0 草稿、1 开放报名、2 停止报名 |
| 报名 / 退课 | `POST /enrollments`、`DELETE /enrollments/{id}` | 事务 + 条件更新控制容量，详见下节 |
| 报名查询 | `GET /courses/{courseId}/students`、`GET /students/{studentId}/courses` | 按课程查学员、按学员查课程 |
| 统计报表 | `GET /report/empJobData`、`empGenderData`、`studentCountData`、`studentDegreeData`、`courseEnrollmentData`、`courseCapacityData`、`popularCourses?limit=` | 均为聚合查询，`limit` 限制在 1–100 |
| 操作日志 | `GET /log/page` | 分页查看 `operate_log`，由 `@Log` 注解 + AOP 写入 |
| 文件上传 | `POST /upload` | 上传到阿里云 OSS，需要配置 OSS 凭据 |

## 课程报名与退课：事务、并发与一致性

**报名（`EnrollmentServiceImpl.createEnrollment`）**

1. 方法标注 `@Transactional(rollbackFor = Exception.class)`，整个流程在同一个事务内，任意一步失败都整体回滚。
2. 先做业务校验并给出可读提示：课程 ID / 学员 ID 非空、学员 ID 在 int 范围内、课程存在、学员存在、课程状态为 1（开放报名）、无重复报名、已报名人数未达容量。
3. 再用一条带条件的更新占位：

   ```sql
   UPDATE course SET enrolled_count = enrolled_count + 1
   WHERE id = #{courseId} AND status = 1 AND enrolled_count < capacity
   ```

   只有影响行数为 1 才算占位成功，否则抛业务异常。`enrolled_count < capacity` 写在 `WHERE` 里，所以并发下不会出现“两个请求都通过校验后把容量撑爆”的情况——这条更新本身是原子的。
4. 最后插入 `course_enrollment` 记录，影响行数不为 1 同样回滚。

**退课（`deleteEnrollment`）**

1. 先按 id 查报名记录，不存在直接抛异常。
2. 条件更新 `UPDATE course SET enrolled_count = enrolled_count - 1 WHERE id = ? AND enrolled_count > 0`，影响行数不为 1 则回滚。
3. 再删除报名记录，影响行数不为 1 则回滚。

**数据库层的兜底约束**

- `course_enrollment` 上的唯一索引 `(course_id, student_id)`：即使应用层校验被绕过，也不会产生重复报名。
- `course` 上的 `CHECK (capacity > 0)`、`CHECK (status IN (0,1,2))`、`CHECK (enrolled_count BETWEEN 0 AND capacity)`：容量与状态不会被写成非法值。
- `course.teacher_id`、`course_enrollment.course_id`、`course_enrollment.student_id` 的外键：引用的课程/学员必须真实存在。

**修改课程容量**同样走条件更新：`UPDATE course SET ... WHERE id = ? AND enrolled_count <= #{capacity}`，避免“校验通过后有人报名”导致容量小于已报名人数。

以上机制的正确性由 `EnrollmentTransactionTest` 与 `ParameterValidationTest` 覆盖（回滚、异常分支、非法参数）。项目未做压测，也没有分布式锁或乐观锁版本号，因此这里只保证单机 MySQL 事务下的数据一致性，不代表高并发场景下的性能结论。

## 密码安全（BCrypt）

- 存储：`EmpServiceImpl.save()` 在写库前用 `BCryptPasswordEncoder`（强度默认 10）对初始密码做哈希；请求体没有密码时使用项目约定的默认初始密码。`emp.password` 列存的是 60 字符哈希，长度定义为 `VARCHAR(255)` 以便将来更换算法。
- 校验：`login()` 先按 `username` 查出员工，再用 `passwordEncoder.matches(明文, 密文)` 比对。哈希带随机盐，同一明文每次加密结果不同，所以不能把密码拼进 `WHERE` 条件。
- 不泄露：`Emp.password` 上加了 `@JsonProperty(access = WRITE_ONLY)`（响应永不输出、入参仍可接收）和 `@ToString.Exclude`（日志与操作日志不打印哈希）；`list`、`getById`、`listAll` 三处查询 SQL 都不再 SELECT `password` 列。
- 不覆盖：`EmpMapper.updateById` 里已移除 `password` 的更新分支，`PUT /emps` 只改普通信息，客户端传 `password` 也不会写入。
- 迁移工具：`tlias-web-management/src/test/java/org/example/tool/EmpPasswordMigration.java` 可把历史明文密码一次性转成 BCrypt 哈希。默认 dry-run 只打印统计，加程序参数 `--execute` 才写库，并在写库前自动建备份表；已符合 BCrypt 格式的记录会跳过，空密码和超长密码只报告不重置，重复执行不会二次哈希。
- JWT 签名密钥在启动时用 `Keys.secretKeyFor(SignatureAlgorithm.HS256)` 随机生成（256 位，满足 HS256 的最小长度要求），因此后端重启后旧令牌失效。

## 数据库表结构与索引

9 张表，字段以 `database/dev-schema.sql` 和业务库实际结构为准。

| 表 | 用途 | 关键约束 / 索引 |
| --- | --- | --- |
| `dept` | 部门 | 主键 `id`；`name` 非空 |
| `emp` | 员工 | 主键 `id`；`username` 唯一索引（登录与新增用）；`password` 非空；`dept_id` 逻辑关联 `dept` |
| `emp_expr` | 员工工作经历 | 主键 `id`；`emp_id` 关联 `emp` |
| `emp_log` | 员工变动日志 | 主键 `id`；`info` 为文本 |
| `clazz` | 班级 | 主键 `id`；`name` 非空；`master_id` 指向 `emp.id` |
| `student` | 学员 | 主键 `id`；`name` 非空；`clazz_id` 关联 `clazz`；`violation_count` / `violation_score` 默认 0 |
| `course` | 课程 | 主键 `id`；`teacher_id` 普通索引 + 外键 `emp.id`；三个 CHECK 约束（容量 > 0、状态取值、已报名人数不超过容量） |
| `course_enrollment` | 报名记录 | 主键 `id`；唯一索引 `(course_id, student_id)`；`student_id` 普通索引；两个外键分别指向 `course`、`student` |
| `operate_log` | 操作日志 | 主键 `id`；记录类名、方法名、参数、返回值、耗时 |

索引设计：除主键外只保留 `emp.username`（唯一）、`course.teacher_id`、`course_enrollment.student_id` 以及 `course_enrollment` 的联合唯一索引。这四类索引分别服务于“按用户名登录/查重”“按讲师筛选课程”“按学员查已报名课程”“防止重复报名”，其余查询的过滤与分页条件都走主键，已用 `EXPLAIN` 人工分析过，暂不新增索引。

## 本地环境配置与启动

1. 启动 MySQL，确认本地 `tlias` 库及其表已存在。新建空库可直接导入脚本：

   ```bash
   mysql -u root -p < database/dev-schema.sql
   mysql -u root -p tlias < database/dev-sample-data.sql   # 可选，虚构演示数据
   ```

   `dev-schema.sql` 会先 `CREATE DATABASE tlias`，库已存在时会报错停止，不会覆盖现有数据；`dev-sample-data.sql` 重复执行会产生重复记录。

2. 复制项目根目录的 `.env.example` 为 `.env.local.ps1`，把 `change_me` 替换为本机真实值（至少要有 `DB_PASSWORD`）。`.env.example` 只含占位符、可以提交；`.env.local.ps1` 已被 Git 忽略，不要把真实凭据提交上去。
   数据库、OSS 的配置项全部通过环境变量读取，`application.yml` 中不保存任何账号密码：`DB_URL` / `DB_USERNAME` / `DB_PASSWORD`，`OSS_ENDPOINT` / `OSS_BUCKET_NAME` / `OSS_REGION`，以及由 OSS SDK 直接读取的 `OSS_ACCESS_KEY_ID` / `OSS_ACCESS_KEY_SECRET`。

3. 启动后端（PowerShell）：

   ```powershell
   powershell -ExecutionPolicy Bypass -File .\scripts\start-backend.ps1
   ```

   也可以用 IDEA 中的后端运行配置。脚本优先使用 PATH 中的 Maven，找不到时回退到本机 IntelliJ IDEA 自带的 Maven；请确保 `JAVA_HOME` 指向 JDK 21（JDK 25 下 Lombok 会编译失败）。

4. 另开一个 PowerShell 窗口启动前端：

   ```powershell
   powershell -ExecutionPolicy Bypass -File .\scripts\start-frontend.ps1
   ```

   然后访问 `http://localhost:90`。该脚本把 `frontend/` 的静态文件复制到本机 Nginx 并按需启动它。

后端退出时在其终端按 Ctrl+C。Nginx 本机实例位于 `nginx/runtime`（不提交到 Git），也可以手动 `nginx.exe -t` 后用 `nginx.exe` 启动、`nginx.exe -s quit` 停止。换机器时需自行安装 Nginx，使用 `nginx/nginx.conf` 并把 `frontend/` 的内容复制到 Nginx 的 `html/` 目录。

## 自动化测试

测试分两类：不需要数据库的单元测试（Service 逻辑、异常处理器响应内容、JWT 拦截器），以及跑在独立测试库上的集成测试。集成测试对库名有强制校验，不会碰业务库：

- 密码相关：库名必须以 `tlias_pwd_test_` 开头（`TLIAS_PWD_TEST_DB_URL`）。
- 事务与参数校验：库名必须以 `tlias_tx_test_` 开头（`ENROLLMENT_TEST_DB_URL`）。

准备两个空库（表结构用 `dev-schema.sql` 去掉前两行 `CREATE DATABASE` / `USE` 后导入即可），然后执行：

```powershell
$env:JAVA_HOME = 'E:\java'          # JDK 21
$env:DB_URL = 'jdbc:mysql://localhost:3306/tlias'
$env:DB_USERNAME = 'root'
$env:DB_PASSWORD = '本机数据库密码'
$env:TLIAS_PWD_TEST_DB_URL = 'jdbc:mysql://localhost:3306/tlias_pwd_test_local'
$env:TLIAS_PWD_TEST_DB_USERNAME = 'root'
$env:TLIAS_PWD_TEST_DB_PASSWORD = '本机数据库密码'
$env:ENROLLMENT_TEST_DB_URL = 'jdbc:mysql://localhost:3306/tlias_tx_test_local'
$env:ENROLLMENT_TEST_DB_USERNAME = 'root'
$env:ENROLLMENT_TEST_DB_PASSWORD = '本机数据库密码'

cd tlias-web-management
mvn test
```

未设置对应的测试库环境变量时，依赖数据库的集成测试会被 `@EnabledIfEnvironmentVariable` 跳过，单元测试仍然执行。

当前实际结果（JDK 21，收尾整改后执行）：

```
Tests run: 50, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

| 测试类 | 用例数 | 覆盖内容 |
| --- | --- | --- |
| `TliasWebManagementApplicationTests` | 1 | Spring 上下文启动 |
| `CourseServiceTest` | 2 | 课程容量、状态校验 |
| `CourseReportServiceTest` | 1 | 容量利用率计算 |
| `EnrollmentQueryServiceTest` | 1 | 学员已报名课程查询 |
| `EnrollmentTransactionTest` | 2 | 报名/退课的异常分支与回滚 |
| `EmpPasswordSecurityTest` | 14 | BCrypt 入库、哈希不重复、登录成功/失败/账号不存在、迁移幂等、改信息不改密码、查询与 JSON 不返回密码 |
| `GlobalExceptionHandlerTest` | 6 | 异常响应不泄露 SQL、表名、类名；各业务异常走专属处理器 |
| `ParameterValidationTest` | 14 | 员工/学员/班级的分页参数与必填项、报名 ID 校验、扣分校验 |
| `StudentEmpIntegrationTest` | 7 | 学员与员工的增改查、工作经历联动 |
| `TokenInterceptorTest` | 2 | JWT 缺失/非法时返回 401 |

## 已知限制

- 没有注册、找回密码和权限管理功能，账号由管理员在员工模块维护。
- 登录失败提示区分了“员工不存在”和“密码错误”，便于内部排查；对外开放时建议统一为“用户名或密码错误”以避免账号枚举。
- 未配置连接池参数与限流，未做性能压测，也没有 Docker、云服务器部署和 CI/CD 配置。
- `EnrollmentException` 是受检异常，与其余 `RuntimeException` 业务异常不一致；现有事务方法都显式写了 `rollbackFor = Exception.class`，回滚行为正确，暂未重构。
