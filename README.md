# ⚡ 高并发秒杀订单系统

基于 Spring Boot 3.2 + Java 17 构建的高并发秒杀订单系统，包含库存防超卖、接口限流、幂等性保障等核心功能。

## 📋 项目简介

本项目是一个简化版的电商秒杀系统，解决了高并发场景下的核心问题：

- **库存防超卖** - 使用数据库原子扣减保证库存一致性
- **接口限流** - 基于 Guava RateLimiter 实现令牌桶限流
- **幂等性保障** - 通过请求ID缓存防止重复下单
- **前后端一体** - 提供完整的 Web 界面

## 🛠️ 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 17 | JDK版本 |
| Spring Boot | 3.2.0 | 核心框架 |
| Spring Data JPA | - | 数据访问层 |
| H2 Database | - | 内存数据库 |
| Guava | 32.1.3-jre | 限流工具 |
| TailwindCSS | - | 前端样式框架 |

## 📁 项目结构

```
src/main/
├── java/com/example/seckill/
│   ├── SeckillApplication.java       # 启动类
│   ├── controller/
│   │   ├── SeckillController.java    # 秒杀API控制器
│   │   └── HomeController.java       # 首页控制器
│   ├── service/
│   │   ├── SeckillService.java       # 服务接口
│   │   └── impl/SeckillServiceImpl.java  # 服务实现
│   ├── repository/
│   │   ├── ProductRepository.java    # 商品仓储
│   │   └── OrderRepository.java      # 订单仓储
│   ├── entity/
│   │   ├── Product.java              # 商品实体
│   │   └── Order.java                # 订单实体
│   ├── config/
│   │   ├── RateLimitConfig.java      # 限流配置
│   │   └── DataInitializer.java      # 数据初始化
│   ├── aspect/RateLimitAspect.java   # 限流切面
│   ├── annotation/RateLimit.java     # 限流注解
│   └── exception/GlobalExceptionHandler.java  # 全局异常处理
└── resources/
    ├── static/index.html             # 前端页面
    └── application.yml               # 配置文件
```

## 🚀 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+

### 启动方式

**方式一：使用 Maven**
```bash
mvn spring-boot:run
```

**方式二：打包运行**
```bash
mvn clean package
java -jar target/seckill-system-1.0.0.jar
```

### 访问地址

启动成功后访问：

- **前端页面**: http://localhost:8081/
- **H2控制台**: http://localhost:8081/h2-console

## 📖 API 接口

### 1. 秒杀下单

```http
POST /api/seckill/{productId}?userId={userId}
Header: X-Request-Id: {uniqueRequestId}
```

**响应示例：**
```json
{
  "code": 200,
  "message": "success",
  "orderNo": "ORD20240513001"
}
```

### 2. 查询订单

```http
GET /api/seckill/order/{orderNo}
```

**响应示例：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "orderNo": "ORD20240513001",
    "userId": 1,
    "productId": 1,
    "price": 100,
    "status": 1
  }
}
```

### 3. 重置库存

```http
POST /api/seckill/reset/{productId}?stock={stock}
```

## 🔧 核心功能实现

### 1. 库存防超卖

使用数据库原子操作扣减库存：

```sql
UPDATE product SET stock = stock - 1 
WHERE id = ? AND stock > 0
```

只有当 `stock > 0` 时才会更新成功，保证不会出现负库存。

### 2. 接口限流

基于 Guava RateLimiter 实现令牌桶算法：

```java
@RateLimit  // 默认 QPS = 100
@PostMapping("/{productId}")
public ResponseEntity<?> seckill(...) { ... }
```

### 3. 幂等性保障

通过请求ID缓存实现：

- 每次请求携带唯一的 `X-Request-Id`
- 服务端缓存已处理的请求ID
- 相同请求ID直接返回之前的结果

## 🧪 压力测试

项目提供 Python 压测脚本：

```bash
python loadtest.py --users 100 --requests-per-user 1
```

**参数说明：**
- `--users`: 并发用户数
- `--requests-per-user`: 每个用户的请求数

## 🌐 局域网访问

如需让同一网络下的其他设备访问：

1. 查看本机IP：
```bash
ipconfig  # Windows
ifconfig  # Mac/Linux
```

2. 其他设备访问：
```
http://{你的IP}:8081/
```

## 📊 测试报告

详细测试报告请查看 [TEST_REPORT.md](TEST_REPORT.md)

## 📝 配置说明

`application.yml` 主要配置：

```yaml
server:
  port: 8081              # 服务端口

spring:
  datasource:
    url: jdbc:h2:mem:seckill  # H2内存数据库
  h2:
    console:
      enabled: true       # 开启H2控制台

seckill:
  rate-limit:
    qps: 100              # 限流QPS
  stock:
    initial: 100          # 初始库存
```

## 🤝 贡献

欢迎提交 Issue 和 Pull Request！

## 📄 许可证

MIT License
