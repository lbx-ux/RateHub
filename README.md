<div align="center">
  <h1>🌟 RateHub Backend (本地生活探店与高并发秒杀平台)</h1>
  <p>
    <em>基于 Spring Boot 3 + Redis + RabbitMQ + Redisson + MySQL 的高并发后端服务</em>
  </p>
  <p>
    <img src="https://img.shields.io/badge/Spring%20Boot-3.2.10-brightgreen.svg?style=flat-square&logo=springboot" alt="Spring Boot">
    <img src="https://img.shields.io/badge/Java-17-ED8B00.svg?style=flat-square&logo=openjdk" alt="Java 17">
    <img src="https://img.shields.io/badge/Redis-7.x-DC382D.svg?style=flat-square&logo=redis" alt="Redis">
    <img src="https://img.shields.io/badge/RabbitMQ-3.x-FF6600.svg?style=flat-square&logo=rabbitmq" alt="RabbitMQ">
    <img src="https://img.shields.io/badge/Redisson-3.27-red.svg?style=flat-square" alt="Redisson">
    <img src="https://img.shields.io/badge/MySQL-8.0+-4479A1.svg?style=flat-square&logo=mysql" alt="MySQL">
    <img src="https://img.shields.io/badge/MinIO-RELEASE-C72C48.svg?style=flat-square&logo=minio" alt="MinIO">
  </p>
</div>

---

## 📖 项目简介

**RateHub** 是一个对标“大众点评”的高性能本地生活服务与社交平台后端工程。涵盖商铺探索、探店日记社交、优惠券秒杀等典型高并发业务场景。

项目核心聚焦于**高并发流量治理、分布式事务与锁生命周期控制、缓存架构设计与多中间件深度协同**。通过全链路异步化、Redis 内存级原子计算以及消息队列削峰填谷，构建了一个高可用、高吞吐、数据强一致的现代化后端架构。

---

## 🏛️ 系统总体技术架构图

```mermaid
graph TD
    Client["客户端 (Web / App / JMeter)"]
    
    subgraph SpringBootApp ["RateHub 后端服务 (Spring Boot 3)"]
        subgraph InterceptorLayer ["拦截器链路 (Interceptor Chain)"]
            I1["RefreshTokenInterceptor (Order: 0)<br>Token解析 / 自动续期 / UV统计"]
            I2["LoginInterceptor (Order: 1)<br>受限资源鉴权 / UserHolder 上下文"]
            I1 --> I2
        end

        subgraph ControllerLayer ["RESTful 控制器层"]
            C_User["UserController"]
            C_Shop["ShopController"]
            C_Order["VoucherOrderController"]
            C_Blog["BlogController"]
            C_UV["UvController"]
        end

        subgraph ServiceLayer ["核心业务层 (Service & Utils)"]
            S_Seckill["SeckillVoucherServiceImpl<br>(Redis+Lua 内存资格校验)"]
            S_Shop["ShopServiceImpl<br>(CacheClient 缓存治理)"]
            S_Blog["BlogServiceImpl<br>(ZSet 点赞 / Feed 流推模式)"]
            S_UV["UvServiceImpl<br>(HyperLogLog 聚合计算)"]
            U_Cache["CacheClient<br>(Mutex / LogicalExpire)"]
        end

        subgraph AsyncLayer ["异步消息与消费层"]
            MQ_Listener["VoucherOrderListener<br>(手动 ACK / Redisson 锁 / TransactionTemplate)"]
        end
    end

    subgraph Middleware ["中间件与存储层"]
        Redis[("Redis 7.x 集群/单机<br>String / Set / ZSet / GEO / Bitmap / HLL / Lua")]
        RabbitMQ["RabbitMQ 3.x<br>DirectExchange: seckill.direct<br>Queue: seckill.order.queue"]
        MySQL[("MySQL 8.0<br>InnoDB / 唯一索引 / CAS乐观锁")]
        MinIO[("MinIO 对象存储<br>商铺与探店日记图片")]
    end

    Client --> I1
    I2 --> ControllerLayer
    ControllerLayer --> ServiceLayer
    S_Seckill -- "1. 预扣库存 & 资格校验" --> Redis
    S_Seckill -- "2. 发送订单消息" --> RabbitMQ
    RabbitMQ -- "3. 异步消费" --> MQ_Listener
    MQ_Listener -- "4. 分布式锁兜底" --> Redis
    MQ_Listener -- "5. 编程式事务落库" --> MySQL
    S_Shop --> U_Cache
    U_Cache --> Redis
    U_Cache --> MySQL
    S_Blog --> Redis
    S_Blog --> MySQL
    S_Blog -- "图片上传" --> MinIO
    S_UV --> Redis
```

---

## 🚀 核心架构与业务流程图

### ⚡ 1. 全链路异步秒杀与削峰填谷（Redis + Lua + RabbitMQ）

#### 业务执行时序图
```mermaid
sequenceDiagram
    autonumber
    actor User as 用户客户端
    participant Controller as VoucherOrderController
    participant Producer as SeckillVoucherServiceImpl
    participant Redis as Redis (Lua 脚本)
    participant MQ as RabbitMQ (seckill.order.queue)
    participant Consumer as VoucherOrderListener
    participant Redisson as Redisson 分布式锁
    participant DB as MySQL 数据库

    User->>Controller: POST /voucher-order/seckill/{id}
    Controller->>Producer: seckillVoucher(voucherId)
    Producer->>Redis: 执行 seckill.lua (校验库存 & SADD 一人一单)
    
    alt 库存不足 (返回 1)
        Redis-->>Producer: 1 (库存不足)
        Producer-->>User: 抛出业务异常: 库存不足
    else 重复下单 (返回 2)
        Redis-->>Producer: 2 (不能重复下单)
        Producer-->>User: 抛出业务异常: 每人限购一单
    else 资格校验通过 (返回 0)
        Redis-->>Producer: 0 (预扣成功)
        Producer->>Producer: 生成雪花算法 orderId
        Producer->>MQ: convertAndSend("seckill.order", order)
        Producer-->>User: 快速响应 200 OK (返回 orderId，耗时 < 5ms)
    end

    Note over MQ,Consumer: 异步削峰消费落库阶段
    MQ->>Consumer: 投递订单消息 (Message)
    Consumer->>Redisson: 尝试获取分布式锁 lock.tryLock(0s)
    alt 获取锁失败 (并发重复)
        Consumer->>MQ: basicNack / basicReject (记录告警)
    else 获取锁成功
        Consumer->>DB: TransactionTemplate 编程式事务开启
        Consumer->>DB: 扣减 MySQL 库存 (CAS 乐观锁: stock > 0)
        Consumer->>DB: 插入订单记录 (唯一索引 user_id + voucher_id)
        Consumer->>DB: 事务提交 (Commit)
        Consumer->>Redisson: 释放锁 (finally unlock)
        Consumer->>MQ: basicAck (手动确认消息完成消费)
    end
```

- **内存级原子判定**：针对瞬时高并发秒杀流量，前端请求不直接触达 MySQL。通过自定义 **Lua 脚本** 在 Redis 内存中原子完成“库存充足性校验与预扣减 (`incrby -1`) + 一人一单资格校验与记录 (`sadd`)”，实现 `< 5ms` 的极速资格判定。
- **消息队列异步解耦**：资格校验通过后生成雪花算法全局唯一订单 ID，通过 **RabbitMQ（持久化交换机与队列）** 异步投递订单消息，瞬间向客户端响应订单 ID。
- **消费端事务与幂等落库**：消费者配置 **手动 ACK（`acknowledge-mode: manual`）**，结合 **Redisson 分布式锁 + `TransactionTemplate` 编程式事务**，严格保证“**事务提交先于锁释放**”，配合 MySQL 唯一联合索引 `(user_id, voucher_id)` 杜绝并发脏读与重复下单，实现 **0 超卖、0 漏单、0 一人多单**。

---

### 🛡️ 2. 通用缓存治理组件 `CacheClient`

#### 缓存穿透与击穿治理流程图
```mermaid
flowchart TD
    Start([发起商铺查询请求]) --> GetRedis[从 Redis 查询缓存]
    GetRedis --> HitCheck{缓存是否命中?}
    
    HitCheck -- 命中正常数据 --> ReturnData([直接反序列化返回])
    HitCheck -- 命中防穿透空值 '' --> ReturnNull([直接返回 null / 店铺不存在])
    
    HitCheck -- 未命中/Key不存在 --> StrategyBranch{防击穿策略分支}
    
    subgraph MutexFlow [互斥锁模式 queryWithMutex]
        StrategyBranch --> TryLock[尝试获取互斥锁 SETNX]
        TryLock -- 抢锁失败 --> SleepRetry[休眠 50ms 后自旋重试]
        SleepRetry --> GetRedis
        TryLock -- 抢锁成功 --> DoubleCheck{Double Check 再次查缓存}
        DoubleCheck -- 命中 --> Unlock1[释放锁] --> ReturnData
        DoubleCheck -- 未命中 --> QueryDB1[查询 MySQL 数据库]
        QueryDB1 --> DBExist1{DB 是否存在?}
        DBExist1 -- 不存在 --> SetEmpty1[写入空值 TTL=2min 防穿透] --> Unlock1 --> ReturnNull
        DBExist1 -- 存在 --> WriteCache1[写入 Redis 物理缓存] --> Unlock1 --> ReturnData
    end

    subgraph LogicalExpireFlow [逻辑过期模式 queryWithLogicalExpire]
        StrategyBranch --> CheckLogicalExpire{判断 expireTime 是否过期}
        CheckLogicalExpire -- 未过期 --> ReturnData
        CheckLogicalExpire -- 已逻辑过期 --> TryRebuildLock[尝试获取互斥锁]
        TryRebuildLock -- 未抢到锁 --> ReturnOldData([保高可用: 直接返回旧数据])
        TryRebuildLock -- 抢到锁 --> AsyncThread[开启线程池异步任务]
        AsyncThread --> RebuildDB[异步查 MySQL 数据库]
        RebuildDB --> WriteLogicalCache[写入 Redis 逻辑过期数据]
        WriteLogicalCache --> AsyncUnlock[释放互斥锁]
        TryRebuildLock --> ReturnOldData
    end
```

- **防缓存穿透**：采用“**缓存空对象 + 随机短过期时间**”策略，拦截恶意无效 ID 穿透。
- **防缓存击穿（双策略支持）**：
  - **互斥锁（Mutex）模式**：未命中时加分布式锁排队，结合双重检查（Double-Check）保证强一致性。
  - **逻辑过期（Logical Expire）模式**：热点商铺永不物理过期，主线程命中逻辑过期数据直接返回旧值（保高可用），后台通过固定线程池异步获取互斥锁重建缓存（保最终一致）。

---

### 🔐 3. 解耦型双拦截器鉴权与无感数据大盘
- **全局刷新与 UV 统计拦截器 (`RefreshTokenInterceptor`)**：`order = 0` 最先执行，负责全局 Token 解析与 Redis TTL 无感自动续期；同时基于请求来源提取客户端标识，写入 Redis `HyperLogLog` 完成全站日/周/月独立访客（UV）统计。
- **业务鉴权拦截器 (`LoginInterceptor`)**：`order = 1` 执行，仅拦截受限业务接口，基于 `ThreadLocal (UserHolder)` 实现请求上下文安全隔离与自动清理。

---

### 📊 4. Redis 多数据结构深度场景化落地
- **`String`**：Token 会话管理、验证码防刷、商铺实体缓存、秒杀库存预热。
- **`Set`**：达人关注列表、**好友共同关注求交集 (`SINTER`)**。
- **`ZSet`**：探店日记**点赞实时排行榜**（时间戳为 Score）、达人动态 **推模式（Push）Feed 流收件箱**，结合时间戳边界落地**滚动分页（Scroll Pagination）**，杜绝传统 `limit offset` 重复拉取与深分页性能问题。
- **`GEO`**：商铺地理坐标空间索引，支持按用户经纬度与搜索半径进行**附近商铺圆形范围检索及距离智能排序**。
- **`Bitmap`**：用户月度签到打卡，基于位运算（`BITFIELD`）实现**连续签到天数与打卡总量极速统计**。
- **`HyperLogLog`**：全站 **UV 流量监控盘**，每日独立 Key 存储，支持多 Key 联合去重查询，百万级用户仅耗 **12KB** 内存。

---

## 🛠️ 后端技术栈全景

| 分类 | 核心技术选型 | 说明 |
| :--- | :--- | :--- |
| **基础框架** | Spring Boot 3.2.10 | 核心开发框架 (基于 Java 17 LTS) |
| **持久层组件** | MyBatis-Plus 3.5.7 + MySQL 8.0 | ORM 映射、CAS 乐观锁、逻辑删除与分页插件 |
| **缓存与分布式锁** | Spring Data Redis + Redisson 3.27.2 | 内存缓存、Lua 原子脚本、WatchDog 看门狗分布式锁 |
| **消息中间件** | Spring AMQP + RabbitMQ 3.x | 异步秒杀下单解耦、削峰填谷、持久化消息流 |
| **对象存储** | MinIO 8.6.0 | 分布式私有化对象存储，负责商铺与探店图片管理 |
| **第三方云能力** | 阿里云短信服务 (Dysmsapi) | 手机号动态验证码快速登录 |
| **工具库** | Hutool 5.8.26 + Lombok | 字符串处理、Bean 拷贝、雪花 ID 生成器 |

---

## 📁 后端工程代码架构

```text
backend/
├── src/main/java/com/lbx/
│   ├── common/
│   │   ├── constant/          # Redis/系统全局常量规范
│   │   ├── exception/         # 全局业务异常与 RestControllerAdvice 处理器
│   │   └── result/            # 统一 RESTful 响应封装 (Result/ResultCode)
│   ├── config/                # 基础设施配置 (RabbitMQ/Redisson/MinIO/WebMvc/MyBatis-Plus)
│   │   └── properties/        # 强类型配置属性映射类 (Sms/Minio)
│   ├── controller/            # RESTful 控制器 (用户/商铺/秒杀/博客/社交/UV)
│   ├── interceptor/           # 双拦截器链 (RefreshTokenInterceptor + LoginInterceptor)
│   ├── listener/              # RabbitMQ 异步消费者 (VoucherOrderListener 削峰落库)
│   ├── mapper/                # MyBatis-Plus 数据访问层接口及 XML
│   ├── model/
│   │   ├── dto/               # 数据传输对象 (UserDTO/UserInfoDTO)
│   │   ├── entity/            # 数据库持久化实体类 (PO)
│   │   ├── qo/                # 业务查询入参对象 (Query Object)
│   │   └── vo/                # 视图层出参对象 (View Object)
│   ├── service/               # 业务逻辑接口与实现类 (ServiceImpl)
│   └── utils/                 # 通用工具链 (CacheClient/UserHolder/MinioService/RegexUtils)
└── src/main/resources/
    ├── application.yaml       # 核心应用参数配置文件
    ├── mapper/                # MyBatis 动态 SQL XML 映射文件
    └── seckill.lua            # 秒杀库存预扣与一人一单原子 Lua 脚本
```

---

## 🚦 极速部署与运行指南

### 1. 环境依赖准备
确保本地或服务器已安装并启动以下中间件：
- **JDK**：17+
- **MySQL**：8.0+
- **Redis**：7.0+
- **RabbitMQ**：3.x+
- **MinIO**：RELEASE 版本

### 2. 数据库初始化
```sql
CREATE DATABASE ratehub DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```
> 执行初始化 SQL 脚本，在 `tb_voucher_order` 表中确保建立了 `UNIQUE KEY uk_user_voucher (user_id, voucher_id)` 唯一索引。

### 3. 修改配置文件
打开 `backend/src/main/resources/application.yaml`，调整数据源与中间件连接地址：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ratehub
    username: root
    password: your_password
  data:
    redis:
      host: your_redis_ip
      port: 6379
      password: your_redis_password
  rabbitmq:
    host: your_rabbitmq_ip
    port: 5672
    username: guest
    password: guest
minio:
  endpoint: http://your_minio_ip:9005
  access-key: your_access_key
  secret-key: your_secret_key
  bucket-name: ratehub-bucket
```

### 4. 编译与启动服务
在 `backend` 项目根目录下执行 Maven 命令：

```bash
# 1. 编译工程
mvn clean compile

# 2. 启动 Spring Boot 后端服务 (默认端口 8080)
mvn spring-boot:run
```

---

## 📈 高并发压测对比（JMeter 性能报告）

使用 JMeter 模拟 1000 线程并发抢购秒杀券实测数据：

| 测试场景 | 架构模式 | 吞吐量 (QPS) | 90% 分位响应时间 | 数据库状态 |
| :--- | :--- | :--- | :--- | :--- |
| **初期基线** | MySQL CAS 乐观锁 + Redisson 同步落库 | **250.8 / sec** | 3516 ms | MySQL 行级排他锁竞争排队，出现请求堆积 |
| **重构升级** | **Redis+Lua 内存预扣 + RabbitMQ 异步落库** | **465.5+ / sec** | **1695 ms** | **流量被 Redis 拦截，MySQL 仅平稳异步消费（0 超卖、0 漏单）** |

---

## 📚 接口规范文档
本系统严格遵循 RESTful API 设计风格，完整接口定义请参考根目录下的 [`api.md`](./api.md)。  
认证接口需在 Request Header 中携带：`authorization: <Token>`。
