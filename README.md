# blog-system

一个中等规模的 Spring Boot 后端学习项目，适合练习 Java 21、Spring Boot 3、MyBatis-Plus、MySQL、Redis、JWT 认证，以及 Docker/云服务器部署。

## 技术栈

- Java 21
- Spring Boot 3.3.5
- Maven
- MyBatis-Plus
- MySQL 8
- Redis
- JWT
- BCrypt
- Lombok
- Spring Validation

## 项目结构

```text
src/main/java/com/example/blogsystem
├── config      # 安全、JWT 过滤器、MyBatis-Plus 配置
├── controller  # REST API
├── dto         # 请求参数对象
├── entity      # 数据库实体
├── exception   # 统一异常处理
├── mapper      # MyBatis-Plus Mapper
├── service     # 业务接口
├── service/impl# 业务实现
├── utils       # JWT 工具和登录用户对象
└── vo          # 响应对象
```

## 数据库初始化

建表脚本在：

```text
src/main/resources/db/schema.sql
```

本地 MySQL 初始化示例：

```bash
mysql -uroot -p < src/main/resources/db/schema.sql
```

默认本地配置在 `src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/blog_system
    username: root
    password: 123456
  data:
    redis:
      host: localhost
      port: 6379
```

如果你的 MySQL 密码不是 `123456`，请修改 `application.yml`。

## 本地启动

1. 启动 MySQL 8，并执行 `schema.sql`。
2. 启动 Redis。
3. 在项目根目录执行：

```bash
mvn spring-boot:run
```

服务默认地址：

```text
http://localhost:8080
```

## Maven 打包

```bash
mvn clean package -DskipTests
```

打包后 jar 文件位于：

```text
target/blog-system-0.0.1-SNAPSHOT.jar
```

运行 jar：

```bash
java -jar target/blog-system-0.0.1-SNAPSHOT.jar
```

## API 示例

注册：

```bash
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"alice\",\"email\":\"alice@example.com\",\"password\":\"123456\"}"
```

登录：

```bash
curl -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"alice@example.com\",\"password\":\"123456\"}"
```

创建文章，需要把登录返回的 token 放入 Authorization 请求头：

```bash
curl -X POST http://localhost:8080/api/posts \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d "{\"title\":\"第一篇文章\",\"content\":\"Hello Spring Boot\"}"
```

分页查询文章：

```bash
curl "http://localhost:8080/api/posts?page=1&size=10"
```

查询文章详情：

```bash
curl http://localhost:8080/api/posts/1
```

删除文章，只有作者本人可以删除：

```bash
curl -X DELETE http://localhost:8080/api/posts/1 \
  -H "Authorization: Bearer <token>"
```

发表评论：

```bash
curl -X POST http://localhost:8080/api/comments \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d "{\"postId\":1,\"content\":\"写得不错\"}"
```

查询文章评论：

```bash
curl http://localhost:8080/api/comments/post/1
```

## Docker 部署

项目已包含：

- `Dockerfile`
- `docker-compose.yml`
- `src/main/resources/application-docker.yml`

在项目根目录执行：

```bash
docker compose up -d --build
```

查看容器：

```bash
docker compose ps
```

查看后端日志：

```bash
docker compose logs -f app
```

停止服务：

```bash
docker compose down
```

删除数据库和 Redis 持久化数据：

```bash
docker compose down -v
```

Docker Compose 会自动启动：

- MySQL 8，端口 `3306`
- Redis 7，端口 `6379`
- Spring Boot 后端，端口 `8080`

MySQL 首次启动时会自动执行 `schema.sql`。

## 云服务器部署步骤

1. 购买云服务器，推荐 Ubuntu 22.04/24.04。
2. 安装 Docker 和 Docker Compose。
3. 在安全组/防火墙开放 `8080` 端口。
4. 上传项目到服务器，例如 `/opt/blog-system`。
5. 进入项目目录：

```bash
cd /opt/blog-system
```

6. 修改 `docker-compose.yml` 中的 `JWT_SECRET`，换成更长、更随机的字符串。
7. 启动服务：

```bash
docker compose up -d --build
```

8. 查看启动日志：

```bash
docker compose logs -f app
```

9. 浏览器或 Postman 访问：

```text
http://服务器公网IP:8080/api/posts
```

生产环境建议：

- 不要把 MySQL `3306` 和 Redis `6379` 暴露到公网。
- 修改 MySQL root 密码、业务用户密码和 JWT_SECRET。
- 使用 Nginx 做反向代理，并配置 HTTPS。
- 定期备份 MySQL 数据卷。

## 认证说明

- 注册时密码使用 BCrypt 加密后保存。
- 登录成功后返回 JWT token。
- Redis 会保存当前登录 token，并设置与 JWT 一致的过期时间。
- 创建文章、删除文章、发表评论需要登录。
- 查询文章列表、文章详情、文章评论不需要登录。
