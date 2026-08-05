# 论坛分布式系统 - 快速启动指南

## 技术栈
- **后端**: Java 17 + Spring Boot 3.2.4
- **数据库**: MySQL 8.0
- **缓存**: Redis 7
- **消息队列**: RabbitMQ 3.12
- **搜索引擎**: Elasticsearch 8.11
- **对象存储**: MinIO
- **ORM**: MyBatis-Plus 3.5.5
- **安全**: Spring Security + JWT
- **文档**: Knife4j 4.4.0

## 环境要求
- JDK 17+
- Maven 3.8+
- Docker & Docker Compose
- Node.js 18+ (前端开发用)

## 一、中间件启动

### 方式一：Docker Compose (推荐)
```bash
cd forum-parent

# 启动所有中间件
docker-compose up -d

# 查看运行状态
docker-compose ps

# 停止所有服务
docker-compose down
```

### 方式二：手动安装
如果已有现成的中间件，请修改 `application.yml` 中的连接配置。

## 二、数据库初始化

如果使用 Docker Compose，数据库会自动初始化。否则手动执行：
```bash
mysql -u root -p < schema.sql
```

## 三、后端启动

### 1. 修改配置文件
编辑 `forum-api/src/main/resources/application.yml`，确保中间件地址正确：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/forum_db?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: forum_user
    password: forum123
  redis:
    host: localhost
    port: 6379
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest
elasticsearch:
  uris: http://localhost:9200
minio:
  endpoint: http://localhost:9000
```

### 2. 编译打包
```bash
cd forum-parent
mvn clean install -DskipTests
```

### 3. 启动应用
```bash
java -jar forum-api/target/forum-api-1.0.0.jar
```

或者使用 Maven 插件：
```bash
cd forum-api
mvn spring-boot:run
```

## 四、访问验证

### 1. API 文档
访问 Knife4j 文档界面：
```
http://localhost:8080/doc.html
```

### 2. 测试接口
- **注册**: POST `/api/auth/register`
- **登录**: POST `/api/auth/login`
- **获取帖子列表**: GET `/api/posts`
- **文件上传**: POST `/api/file/upload`

### 3. 中间件管理界面
- **RabbitMQ Management**: http://localhost:15672 (guest/guest)
- **MinIO Console**: http://localhost:9001 (minioadmin/minioadmin)
- **Kibana**: http://localhost:5601

## 五、默认账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |

## 六、常见问题

### 1. 端口冲突
如果端口被占用，修改 `docker-compose.yml` 或 `application.yml` 中的端口配置。

### 2. Elasticsearch 启动失败
确保系统内存充足，并设置：
```bash
sysctl -w vm.max_map_count=262144
```

### 3. JWT Token 过期
Token 默认有效期为 2 小时，Refresh Token 为 7 天。可通过配置调整：
```yaml
jwt:
  access-token-expiration: 7200000  # 2小时
  refresh-token-expiration: 604800000  # 7天
```

## 七、项目结构

```
forum-parent/
├── forum-common/        # 公共模块
├── forum-model/         # 数据模型
├── forum-dao/           # 持久层
├── forum-service/       # 服务接口
├── forum-service-impl/  # 服务实现
├── forum-api/           # Web 层
├── forum-job/           # 定时任务
└── forum-mq-consumer/   # 消息消费者
```

## 八、开发建议

1. **代码规范**: 遵循阿里巴巴 Java 开发手册
2. **Git 分支**: 
   - `main`: 生产分支
   - `dev`: 开发分支
   - `feature/*`: 功能分支
3. **API 变更**: 及时更新 Swagger/Knife4j 注解
4. **数据库变更**: 修改 `schema.sql` 并生成迁移脚本

## 九、性能优化建议

1. **Redis 缓存**: 热点数据已自动缓存
2. **异步处理**: 发帖、点赞等操作已异步化
3. **分表策略**: 帖子内容已垂直分表
4. **索引优化**: 关键字段已建立索引

## 十、下一步

1. 完善前端页面 (Vue3 + TypeScript)
2. 部署到生产环境 (Kubernetes/Docker Swarm)
3. 配置监控告警 (Prometheus + Grafana)
4. 实现 CI/CD 流水线

祝开发顺利！🚀
