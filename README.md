<div align="center">
  <h1>🌟 RateHub (本地生活社交平台)</h1>
  <p>
    <em>基于 Spring Boot 3 + Vue 3 的高并发场景全栈实战项目</em>
  </p>
  <p>
    <img src="https://img.shields.io/badge/Spring%20Boot-3.2.10-brightgreen.svg?style=flat-square&logo=springboot" alt="Spring Boot">
    <img src="https://img.shields.io/badge/Vue.js-3.5-4FC08D.svg?style=flat-square&logo=vuedotjs" alt="Vue 3">
    <img src="https://img.shields.io/badge/Redis-7.x-DC382D.svg?style=flat-square&logo=redis" alt="Redis">
    <img src="https://img.shields.io/badge/MySQL-8.0+-4479A1.svg?style=flat-square&logo=mysql" alt="MySQL">
    <img src="https://img.shields.io/badge/Java-17-ED8B00.svg?style=flat-square&logo=openjdk" alt="Java 17">
  </p>
</div>

---

## 📖 项目简介

RateHub 是一个对标**"大众点评"**的本地生活服务与社交平台。在这里，用户不仅可以发现身边的优质商铺、参与限时秒杀，还能发布探店日记，与志同道合的好友构建社交圈。

本项目**专注于后端高并发与复杂状态管理的实战**，深入落地了 Redis 的多种高级数据结构（`String`、`Set`、`ZSet`、`Bitmap`、`HyperLogLog`）以及 `Redisson` 分布式锁，从容应对缓存穿透、缓存击穿、高并发超卖等经典业务痛点。

---

## 🚀 核心技术架构与亮点

### ⚡ 1. 优雅的双拦截器鉴权体系
- **全局拦截器 (`RefreshTokenInterceptor`)**：拦截所有请求，负责 Token 解析、Redis 状态续期，并无感记录全站 UV 数据。
- **权限拦截器 (`LoginInterceptor`)**：精准拦截受限资源，基于 `UserHolder` 实现极简的上下文传递与鉴权。
- **优势**：职责单一，彻底解耦"全站访问统计与 Token 续期"和"具体业务鉴权"的逻辑。

### 🛡️ 2. 工业级缓存击穿解决方案
针对高频访问的核心业务（如商铺详情），引入**逻辑过期策略**：
- 缓存永不物理过期，数据实体自带 `expireTime`。
- 查询时若发现数据"逻辑过期"，主线程**直接返回旧数据**以保障极端情况下的高可用性；同时后台开启独立线程，通过 **Redisson 分布式锁**互斥重建缓存，完美平衡强一致性与高可用性。

### 🛒 3. 坚若磐石的秒杀与分布式锁
- 采用 **Redisson 可重入锁**，结合 **WatchDog 看门狗机制**实现锁自动续期，彻底消除业务耗时过长导致的"锁提前释放"灾难。
- **一人一单防超卖**：基于 `userId + voucherId` 细粒度加锁，在保障绝对线程安全的前提下，最大化系统并发吞吐量。

### 📊 4. Redis 多数据结构深度应用
打破简单的 KV 缓存思维，构建了丰富的低延迟业务场景：
- **`String`**：验证码存储、Token 会话管理、商铺对象缓存。
- **`Set`**：用户关注关系、**共同关注求交集**。
- **`ZSet`**：探店日记**点赞排行**（以时间戳为 Score）、Feed 流滚动推送。
- **`Bitmap`**：用户**每日签到**与本月连续签到天数极速位运算统计。
- **`HyperLogLog`**：全站 **UV 独立访客统计**（每日落库，查询聚合），百万级用户仅占 12KB 极小内存。

---

## 🧩 功能模块全览

| 模块名称 | 核心功能点 | 关键技术实现 |
| :--- | :--- | :--- |
| **👤 用户中心** | 手机验证码自动注册/登录、资料管理 | 短信 API、Redis Token 化、Bitmap 签到打卡 |
| **🏪 商铺探索** | 附近商铺检索、分类浏览、详情展示 | Redis 逻辑过期防击穿、缓存空对象防穿透 |
| **🎫 秒杀中心** | 优惠券展示、整点限量秒杀 | Redisson 分布式锁、MySQL CAS 乐观锁防超卖 |
| **📝 探店社区** | 发布图文日记、点赞、评论 | MinIO 对象存储、Redis ZSet 点赞排行榜 |
| **🤝 社交网络** | 关注达人、共同好友发现、达人动态 | Redis Set 交集、推拉结合的 Feed 流分页 |
| **📈 数据大盘** | 平台流量监控、周期性数据汇总 | Redis HyperLogLog 独立访客精准去重 |

---

## 📁 核心工程结构

```text
RateHub/
├── backend/                      # Spring Boot 后端工程
│   └── src/main/java/com/lbx/
│       ├── config/               # 基础设施配置 (Redis / MinIO / MyBatis-Plus)
│       ├── interceptor/          # 拦截器核心链路
│       ├── controller/           # RESTful 接口层
│       ├── service/              # 核心业务逻辑层
│       └── utils/                # 常用工具链 (UserHolder / CacheClient)
├── frontend/                     # Vue 3 前端工程
│   └── src/
│       ├── views/                # 业务视图组件
│       ├── stores/               # Pinia 全局状态
│       └── utils/                # Axios 请求封装与拦截
└── api.md                        # 完整的 API 接口规范定义
```

---

## 🛠️ 极速启动指南

### 环境要求
- **JDK** 17+
- **MySQL** 8.0+
- **Redis** 7.0+ 
- **Node.js** 18+
- **MinIO** 

### 1. 数据库与中间件准备
```sql
-- 创建数据库
CREATE DATABASE ratehub DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```
> 请将项目提供的 SQL 脚本导入至 `ratehub` 库中。

### 2. 后端服务启动
进入 `backend/src/main/resources/application.yaml`，配置您的本地/云端中间件连接信息：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ratehub
    username: root
    password: your_password
  data:
    redis:
      host: 127.0.0.1
      port: 6379
      password: your_password
minio:
  endpoint: http://127.0.0.1:9000
  access-key: your_ak
  secret-key: your_sk
  bucket-name: ratehub-bucket
```
在 `backend` 目录下执行启动命令：
```bash
mvn spring-boot:run
```

### 3. 前端服务启动
在 `frontend` 目录下执行：
```bash
npm install
npm run dev
```
> 前端项目默认运行在 `http://localhost:5173`，已内置请求反向代理，接口自动路由至后端 `8080` 端口。

---

## 📚 接口文档说明
RateHub 提供完善的 RESTful 接口定义，详细规范请参阅根目录下的 [`api.md`](./api.md)。
所有需要身份认证的请求，请在 Header 中携带：
`authorization: <Token>`
