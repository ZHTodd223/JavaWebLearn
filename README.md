# Tlias 学习管理系统

本项目使用 Spring Boot 后端和现成的前端构建包。Nginx 提供前端页面，并将 `/api` 代理到本机后端 8080 端口。

## 目录

- `tlias-web-management/`：Java 21、Spring Boot 和 MyBatis 后端源码。
- `frontend/`：已构建的前端静态文件，不是 Vue 源码，无须 Node.js 或 npm 构建。
- `nginx/nginx.conf`：Nginx 示例配置，监听 90 端口。
- `database/`：按现有代码推导的本地开发建表脚本及虚构示例数据。
- `scripts/`：本机 Windows 启动脚本。

## 本机 Windows 启动

1. 启动 MySQL，确认本地 `tlias` 数据库及其表已存在。原数据库和建表脚本未找到，`database/dev-schema.sql` 是根据代码推导的开发库结构，仅用于新建空库，不会覆盖已有同名数据库。
2. 复制项目根目录的 `.env.example` 为 `.env.local.ps1`，把 `change_me` 替换为本机真实值（至少需要 `DB_PASSWORD`）。`.env.example` 只含占位符，可以提交；`.env.local.ps1` 已被 Git 忽略，不要提交真实凭据。数据库、OSS 的配置项全部通过环境变量读取，`application.yml` 中不保存任何账号密码。
3. 在 PowerShell 中运行 `powershell -ExecutionPolicy Bypass -File .\scripts\start-backend.ps1`；也可以使用 IDEA 中的后端运行配置。
4. 在另一个 PowerShell 窗口运行 `powershell -ExecutionPolicy Bypass -File .\scripts\start-frontend.ps1`，然后访问 `http://localhost:90`。该脚本将静态文件复制到本机 Nginx 并按需启动它。

后端脚本优先使用 PATH 中的 Maven；未找到时尝试本机 IntelliJ IDEA 自带的 Maven。后端退出时在其终端按 Ctrl+C。

## Nginx

本机 Nginx 位于 `nginx/runtime`（该目录不提交到 Git）。也可以在命令提示符中手动启动：

```bat
cd /d D:\desktop\zht\development\tlias-java\cleaned-project\nginx\runtime
nginx.exe -t
nginx.exe
```

停止 Nginx 运行 `nginx.exe -s quit`。其他机器需自行安装 Nginx，使用 `nginx/nginx.conf`，并把 `frontend/` 的内容复制到 Nginx 的 `html/` 目录。

## 数据和账号

初始化脚本不提供默认账号；登录需要在 `emp` 表中创建账号。`database/dev-sample-data.sql` 提供虚构示例数据，仅供空的开发库导入；重复执行会生成重复记录。已在本机单独生成过的开发账号凭据保存在被 Git 忽略的 `.env.local.ps1` 中，是否仍可使用取决于当前数据库。

密码以 BCrypt 哈希存储，登录时通过哈希比对校验，数据库中不保存明文密码。JWT 签名密钥在后端启动时随机生成 256 位（满足 HS256 的最小长度要求），重启后旧令牌失效。文件上传需要配置可用的 OSS 服务及凭据。后端待处理事项见 `待开发清单.md`。
