# Tlias 学习管理系统

本仓库整理了 Spring Boot 后端、Vue 前端以及 Nginx 配置。源目录中的 Nginx 静态资源与前端图片一致；前端开发代理和 Nginx 都将 `/api` 转发到后端 8080 端口。

## 目录

- `tlias-web-management/`：Java 21、Spring Boot 和 MyBatis 后端。
- `frontend/`：Vue 3 和 Vite 前端。
- `nginx/nginx.conf`：Windows Nginx 示例配置，监听 90 端口，将 `/api/` 转发到 8080。

## 启动

需要 Java 21、Maven、Node.js 和 MySQL。创建 `tlias` 数据库并准备相应表结构：原始文件中未发现数据库初始化脚本，需自行提供。

在启动后端的终端设置 `DB_PASSWORD`；可选设置 `DB_URL`（默认 `jdbc:mysql://localhost:3306/tlias`）和 `DB_USERNAME`（默认 `root`）。图片上传需要设置 `OSS_ENDPOINT`、`OSS_BUCKET_NAME`、`OSS_REGION`、`OSS_ACCESS_KEY_ID` 和 `OSS_ACCESS_KEY_SECRET`。不要将真实凭证提交到仓库。

在 `tlias-web-management` 运行 `mvn spring-boot:run`。在 `frontend` 运行 `npm ci` 和 `npm run dev`，访问 Vite 输出的地址。生产构建运行 `npm run build`，把 `frontend/dist` 的内容部署到 Nginx 配置中 `html` 对应的目录，并在 Nginx 的 `conf` 中使用示例配置。

## 当前状态

前后端属于同一业务系统。登录页已接入后端登录接口，令牌保存在浏览器会话中并随请求发送；后端拦截器校验令牌。部分页面仍只有占位内容。JWT 签名密钥由后端进程启动时随机生成，重启后旧令牌失效。当前密码校验及其他安全措施仍需完善，不适合直接用于生产。需要数据库和 OSS 凭据才能验证相关功能。
