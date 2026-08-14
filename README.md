# RateHub

> 一个基于 Spring Boot 3 + Vue 3 的本地生活社交平台，提供商铺评价、探店日记、优惠券秒杀等核心功能，后端综合运用 Redis 多数据结构解决高并发、缓存、统计等实际业务场景。

---

## 目录

- [项目简介](#项目简介)
- [技术栈](#技术栈)
- [功能模块](#功能模块)
- [项目结构](#项目结构)
- [核心技术亮点](#核心技术亮点)
- [快速启动](#快速启动)
- [接口文档](#接口文档)
- [环境要求](#环境要求)

---

## 项目简介

RateHub 是一个对标"大众点评"的本地生活服务平台，用户可以：

- 浏览并评价附近商铺
- 发布、点赞、评论探店日记
- 参与优惠券限时秒杀活动
- 关注其他用户，查看好友动态
- 每日签到，记录连续打卡天数

后端专注于高并发场景实战，通过 Redis 多种数据结构（String、HyperLogLog、Bitmap、Set、ZSet）解决缓存穿透/击穿、分布式锁、UV 统计、签到统计等典型业务问题。

---

## 技术栈

### 后端

| 技术 | 版本 | 用途 |
|---|---|---|
| Spring Boot | 3.2.10 | 核心框架 |
| Java | 17 | 运行环境 |
| MySQL | 8.x | 主数据存储 |
| MyBatis-Plus | 3.5.7 | ORM 框架 |
| Redis | 7.x | 缓存、分布式锁、统计 |
| Redisson | 3.27.2 | 分布式锁（WatchDog 自动续期） |
| MinIO | 8.6.0 | 图片/文件对象存储 |
| 阿里云短信 | 2.0.0 | 手机号验证码发送 |
| Hutool | 5.8.26 | 常用工具库 |
| Lombok | — | 简化 POJO 代码 |

### 前端

| 技术 | 版本 | 用途 |
|---|---|---|
| Vue | 3.5.x | 核心框架 |
| Vite | 8.x | 构建工具 |
| Element Plus | 2.9.x | UI 组件库 |
| Vue Router | 4.x | 路由管理 |
| Pinia | 2.x | 全局状态管理（持久化） |
| Axios | 1.7.x | HTTP 请求 |

---

## 功能模块

### 1. 用户模块
- 手机号 + 短信验证码登录/注册（自动注册）
- 手机号 + 密码登录
- 退出登录、修改密码
- 查看/编辑个人资料
- 基于 Redis Bitmap 的每日签到与连续签到统计

### 2. 商铺模块
- 商铺列表展示（按分类筛选）
- 商铺详情查询
- Redis 缓存商铺数据（逻辑过期策略解决缓存击穿）
- 空对象缓存解决缓存穿透

### 3. 优惠券与秒杀模块
- 普通优惠券查询
- 限时秒杀优惠券抢购
- 基于 Redisson 分布式锁实现一人一单，防止超卖

### 4. 探店日记模块
- 发布图文探店笔记（上传至 MinIO）
- 浏览笔记列表（热门笔记）
- 笔记点赞（基于 Redis ZSet，支持排行展示）
- 笔记评论与回复

### 5. 社交关系模块
- 关注 / 取关用户
- 查看共同关注列表（基于 Redis Set 求交集）

### 6. UV 统计模块
- 基于 Redis HyperLogLog 统计全站每日独立访客数
- 支持查询今日、近 7 天、近 30 天累计 UV
- 游客（IP 标识）与登录用户（userId 标识）分别去重

---

## 项目结构

```
RateHub/
├── backend/                      # Spring Boot 后端
│   └── src/main/java/com/lbx/
│       ├── BackendApplication.java
│       ├── config/               # 全局配置（MVC、Redis、MyBatis、MinIO）
│       ├── interceptor/          # 拦截器（Token 刷新 + UV 统计、登录校验）
│       ├── controller/           # REST 接口层
│       ├── service/              # 业务逻辑层
│       │   └── impl/
│       ├── mapper/               # MyBatis-Plus Mapper
│       ├── model/
│       │   ├── entity/           # 数据库实体
│       │   ├── dto/              # 数据传输对象
│       │   ├── vo/               # 视图响应对象
│       │   └── qo/               # 查询/请求参数对象
│       ├── common/
│       │   ├── constant/         # Redis Key 常量等
│       │   ├── result/           # 统一响应封装 Result<T>
│       │   └── exception/        # 全局异常处理
│       └── utils/                # 工具类（UserHolder 等）
│
├── frontend/                     # Vue 3 前端
│   └── src/
│       ├── views/                # 页面组件
│       ├── components/           # 公共组件
│       ├── router/               # 路由配置
│       ├── stores/               # Pinia 状态管理
│       └── utils/                # Axios 封装、工具函数
│
└── api.md                        # 前后端接口文档
```

---

## 核心技术亮点

### 1. 双拦截器 Token 刷新机制

采用两层拦截器设计，职责分离：

- **RefreshTokenInterceptor**（order=0）：拦截全部请求，解析 Token，刷新 Redis TTL，顺带收集 UV 数据。
- **LoginInterceptor**（order=1）：仅拦截需要登录的路径，验证 UserHolder 中是否存在用户信息。

```
请求 → RefreshTokenInterceptor（Token 解析 + UV 记录）
     → LoginInterceptor（鉴权拦截）
     → Controller
```

### 2. 缓存击穿解决方案：逻辑过期

商铺详情采用逻辑过期策略：缓存永不过期，数据附带 `expireTime` 字段。查询时若发现已过期，启动异步线程重建缓存（基于 Redisson 分布式锁保证只有一个线程重建），主线程返回旧数据，保证高可用。

### 3. 分布式锁防超卖

秒杀下单使用 Redisson 可重入锁，配合 WatchDog 机制自动续期，彻底避免锁提前释放导致的并发安全问题。一人一单通过"用户ID + 优惠券ID"的组合锁粒度控制，最大化并发吞吐。

### 4. Redis 多数据结构综合应用

| 数据结构 | 具体应用 |
|---|---|
| String | Token 存储、Shop 缓存 |
| Set | 关注关系、共同关注求交集 |
| ZSet | 点赞排行（以时间戳为分数） |
| Bitmap | 用户每日签到、连续签到统计 |
| HyperLogLog | 全站 UV 独立访客统计 |

### 5. UV 统计设计（仅写每日，查时合并）

每次请求在 `RefreshTokenInterceptor` 中写入当天的 HyperLogLog key（`uv:daily:yyyyMMdd`）。查询时，将多个 daily key 传入 Redis `PFCOUNT`，由 Redis 内部完成合并去重计算，无需额外存储周/月级别的聚合 key，兼顾内存效率与查询灵活性。

---

## 快速启动

### 前置条件

确保以下服务已启动并可访问：

| 服务 | 说明 |
|---|---|
| MySQL 8.0+ | 创建数据库 `ratehub` |
| Redis 6.0+ | 用于缓存、锁、统计 |
| MinIO | 用于图片文件存储 |
| 阿里云短信服务 | 用于短信验证码（可选，本地调试可 mock） |

### 后端启动

1. 修改配置文件 `backend/src/main/resources/application.yaml`，填入你自己的环境信息：

   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/ratehub
       username: your_username
       password: your_password
     data:
       redis:
         host: your_redis_host
         port: 6379
         password: your_redis_password
   minio:
     endpoint: http://your_minio_host:9000
     access-key: your_access_key
     secret-key: your_secret_key
     bucket-name: ratehub-bucket
   ```

2. 在 MySQL 中建库：

   ```sql
   CREATE DATABASE ratehub DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

3. 导入 SQL 建表文件（如有），然后启动：

   ```bash
   cd backend
   mvn spring-boot:run
   ```

   后端默认运行在 `http://localhost:8080`

### 前端启动

```bash
cd frontend
npm install
npm run dev
```

前端默认运行在 `http://localhost:5173`，`vite.config.js` 已配置反向代理将 `/api` 请求转发至后端。

---

## 接口文档

详细的前后端接口规范请查阅根目录下的 [api.md](./api.md)，涵盖以下模块：

| 模块 | 接口数量 |
|---|---|
| 用户模块（登录、签到、资料） | 8 个 |
| 商铺模块（列表、详情、分类） | 4 个 |
| 优惠券及秒杀模块 | 3 个 |
| 探店日记模块（发布、点赞、评论） | 8 个 |
| 社交关系模块（关注、共同关注） | 3 个 |
| 数据统计模块（UV 统计） | 1 个 |

所有接口基础路径为 `/api`，需要鉴权的接口请在请求头中携带：

```
authorization: <登录时返回的 Token>
```

---

## 环境要求

| 环境 | 最低版本 |
|---|---|
| JDK | 17 |
| Maven | 3.6+ |
| Node.js | 18+ |
| MySQL | 8.0+ |
| Redis | 6.0+（推荐 7.x） |
| MinIO | RELEASE.2024+ |
