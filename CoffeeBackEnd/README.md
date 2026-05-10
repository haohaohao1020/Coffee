# 咖啡店顾客自助点单系统 - 后端

基于 SpringBoot3 + MySQL + MyBatis-Plus + Redis + JWT 开发的咖啡店顾客自助点单系统后端接口，100% 匹配 uni-app 顾客端。

## 技术栈

- Spring Boot 3.2.0
- MySQL 8.x
- MyBatis-Plus 3.5.5
- Redis
- JWT (jjwt 0.12.3)
- Hutool 5.8.23
- Lombok

## 项目结构

```
CoffeeBackEnd/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/coffee/backend/
│       │       ├── CoffeeBackendApplication.java    # 启动类
│       │       ├── common/                          # 公共类
│       │       │   ├── Result.java                  # 统一返回结果
│       │       │   └── UserContext.java             # 用户上下文
│       │       ├── config/                          # 配置类
│       │       │   ├── JwtInterceptor.java          # JWT拦截器
│       │       │   └── WebConfig.java               # Web配置
│       │       ├── controller/                      # 控制器
│       │       │   ├── UserController.java          # 用户模块
│       │       │   ├── StoreController.java         # 门店模块
│       │       │   ├── GoodsController.java         # 商品模块
│       │       │   ├── CouponController.java        # 优惠券模块
│       │       │   ├── OrderController.java         # 订单模块
│       │       │   └── ActivityController.java      # 活动模块
│       │       ├── dto/                             # 数据传输对象
│       │       ├── entity/                          # 实体类
│       │       ├── exception/                       # 异常处理
│       │       │   ├── BusinessException.java
│       │       │   └── GlobalExceptionHandler.java
│       │       ├── mapper/                          # MyBatis Mapper
│       │       ├── service/                         # 业务层
│       │       │   ├── impl/                        # 实现类
│       │       │   └── *.java                       # 接口
│       │       └── utils/                           # 工具类
│       │           └── JwtUtils.java
│       └── resources/
│           ├── application.yml                      # 应用配置
│           └── sql/
│               └── schema.sql                       # 数据库建表SQL
└── pom.xml
```

## 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.x
- Redis 6.x

## 快速开始

### 1. 准备数据库

1. 创建数据库：

```sql
CREATE DATABASE coffee_shop DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 执行建表脚本：

```bash
mysql -u root -p coffee_shop < src/main/resources/sql/schema.sql
```

或者在 MySQL 客户端中直接执行 `schema.sql` 文件内容。

脚本包含：
- 10张数据表
- 初始化数据（门店、分类、商品、加料、优惠券、活动）

### 2. 配置文件

修改 `src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/coffee_shop?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
    username: root
    password: 你的MySQL密码
  
  data:
    redis:
      host: localhost
      port: 6379
      password: 你的Redis密码（没有则留空）
```

### 3. 启动 Redis

确保 Redis 服务已启动：

```bash
# Windows
redis-server

# Linux/Mac
redis-server
```

### 4. 启动项目

方式一：使用 Maven

```bash
cd CoffeeBackEnd
mvn clean install
mvn spring-boot:run
```

方式二：在 IDE 中运行

在 IDEA 或 Eclipse 中导入 Maven 项目，运行 `CoffeeBackendApplication.java`

### 5. 访问服务

服务启动后，访问：

- 服务地址：http://localhost:8080

## 接口说明

### 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

### 认证方式

除白名单接口外，所有请求需在请求头中携带 Token：

```
Authorization: Bearer {token}
```

### 白名单接口（无需认证）

- `POST /user/login` - 登录
- `POST /user/sendCode` - 发送验证码
- `GET /store/info` - 门店信息
- `GET /goods/categories` - 商品分类
- `GET /goods/list` - 商品列表
- `GET /goods/detail/{id}` - 商品详情
- `GET /goods/hot` - 热门商品
- `GET /goods/new` - 新品商品
- `GET /activity/current` - 活动弹窗

### 1. 用户模块

| 接口 | 方法 | 说明 |
|------|------|------|
| `/user/sendCode?phone=13800138000` | POST | 发送验证码（固定验证码：123456） |
| `/user/login` | POST | 登录（手机号+验证码） |
| `/user/info` | GET | 获取用户信息 |
| `/user/logout` | POST | 退出登录 |
| `/user/record` | GET | 消费/取餐记录 |
| `/user/service` | GET | 客服信息 |

登录请求示例：
```json
{
  "phone": "13800138000",
  "code": "123456"
}
```

### 2. 门店模块

| 接口 | 方法 | 说明 |
|------|------|------|
| `/store/info` | GET | 获取门店信息（logo、营业时间、公告） |

### 3. 商品模块

| 接口 | 方法 | 说明 |
|------|------|------|
| `/goods/categories` | GET | 获取商品分类列表 |
| `/goods/list?categoryId=1` | GET | 按分类获取商品列表 |
| `/goods/list?keyword=拿铁` | GET | 搜索商品 |
| `/goods/detail/{id}` | GET | 获取商品详情（含规格、加料） |
| `/goods/hot` | GET | 获取热门推荐商品 |
| `/goods/new` | GET | 获取新品饮品 |
| `/goods/toppings/{goodsId}` | GET | 获取加料列表 |
| `/goods/checkStock?goodsId=1&quantity=1` | GET | 商品库存校验 |

### 4. 优惠券模块

| 接口 | 方法 | 说明 |
|------|------|------|
| `/coupon/list?status=available` | GET | 获取用户优惠券 |
| `/coupon/available?amount=50` | GET | 获取可用优惠券 |
| `/coupon/validate?couponId=1&amount=50` | POST | 优惠券使用校验 |

### 5. 订单模块

| 接口 | 方法 | 说明 |
|------|------|------|
| `/order/create` | POST | 创建订单 |
| `/order/list?status=pending` | GET | 获取订单列表（全部/待支付/制作中/已完成/已取消） |
| `/order/detail/{orderNo}` | GET | 获取订单详情 |
| `/order/cancel` | POST | 取消待支付订单 |
| `/order/pay` | POST | 模拟支付 |
| `/order/refund` | POST | 申请退款 |
| `/order/sync/{orderNo}` | POST | 订单状态同步 |

创建订单请求示例：
```json
{
  "orderType": "eat",
  "phone": "13800138000",
  "items": [
    {
      "goodsId": 2,
      "specs": "大杯 热饮 半糖",
      "toppings": "奶盖",
      "price": 30.00,
      "quantity": 2
    }
  ],
  "couponId": 1,
  "remark": "少冰"
}
```

支付请求示例：
```json
{
  "id": "2026051012345678",
  "method": "wechat"
}
```

### 6. 活动模块

| 接口 | 方法 | 说明 |
|------|------|------|
| `/activity/current` | GET | 获取活动弹窗信息 |

## 前端联调说明

### 1. 修改前端请求地址

修改 uni-app 项目的 `src/api/index.js`：

```javascript
// 将 baseURL 修改为后端地址
const baseURL = 'http://localhost:8080'
```

或者修改 `vite.config.js` 代理：

```javascript
export default defineConfig({
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, '')
      }
    }
  }
})
```

### 2. 测试流程

1. **登录流程**
   - 调用 `/user/sendCode` 发送验证码
   - 调用 `/user/login` 登录，获取 token
   - 后续请求在 header 中携带 `Authorization: Bearer {token}`

2. **首页流程**
   - `/store/info` 获取门店信息
   - `/goods/categories` 获取分类
   - `/goods/hot` 热门商品
   - `/goods/new` 新品商品
   - `/activity/current` 活动弹窗

3. **点单流程**
   - `/goods/list` 获取商品列表
   - `/goods/detail/{id}` 查看商品详情
   - 加入购物车（前端本地）
   - `/coupon/available` 获取可用优惠券

4. **下单流程**
   - `/order/create` 创建订单
   - `/order/pay` 模拟支付
   - 跳转到取餐号页面

5. **订单中心**
   - `/order/list?status=all` 全部订单
   - `/order/list?status=pending` 待支付
   - `/order/list?status=making` 制作中
   - `/order/list?status=completed` 已完成
   - `/order/list?status=cancelled` 已取消

## 数据库表说明

### 主要数据表

| 表名 | 说明 |
|------|------|
| store | 门店信息 |
| user | 用户会员 |
| category | 商品分类 |
| goods | 商品表 |
| topping | 加料表 |
| coupon | 优惠券表 |
| user_coupon | 用户优惠券关联 |
| orders | 订单表 |
| order_item | 订单商品明细 |
| activity | 活动表 |

## 初始化数据说明

脚本自动创建以下测试数据：

- **门店**：咖啡时光旗舰店
- **商品分类**：热销推荐、经典咖啡、特调咖啡、新鲜奶饮、精选甜品、美味小食
- **商品**：美式咖啡、拿铁咖啡、焦糖玛奇朵、燕麦拿铁、提拉米苏、可颂面包等10款
- **优惠券**：新人专享券（满30减10）、满50减15、8折优惠券
- **活动**：开业大酬宾（弹窗展示）

## 功能特性

✅ 手机号验证码登录（假性验证码：123456）
✅ 自动注册会员
✅ JWT Token 认证
✅ Token 黑名单机制
✅ 商品分类、列表、详情
✅ 规格选项（杯型、温度、甜度、冰量）
✅ 加料列表
✅ 库存校验
✅ 优惠券管理
✅ 订单创建（事务安全）
✅ 库存扣减（事务安全）
✅ 模拟微信/支付宝支付
✅ 取餐号生成
✅ 订单取消、退款
✅ 全局异常处理
✅ 参数校验
✅ 事务管理
✅ 跨域配置

## 注意事项

1. 验证码固定为 `123456`，实际项目需接入短信服务
2. 支付为模拟实现，实际项目需接入微信支付/支付宝SDK
3. 订单状态流转需要人工触发或定时任务自动处理
4. 退款流程为模拟申请，实际需要对接支付平台
5. Redis 主要用于验证码存储和 Token 黑名单

## 测试建议

### 后端接口测试（使用 Postman 或 curl）

1. 发送验证码：
```bash
curl -X POST "http://localhost:8080/user/sendCode?phone=13800138000"
```

2. 登录：
```bash
curl -X POST "http://localhost:8080/user/login" \
  -H "Content-Type: application/json" \
  -d '{"phone":"13800138000","code":"123456"}'
```

3. 获取商品列表：
```bash
curl "http://localhost:8080/goods/list?categoryId=2"
```

4. 创建订单（需要先登录获取 token）：
```bash
curl -X POST "http://localhost:8080/order/create" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {your_token}" \
  -d '{"orderType":"eat","phone":"13800138000","items":[{"goodsId":2,"specs":"大杯 热饮 半糖","toppings":"","price":30.00,"quantity":1}]}'
```

## License

MIT License
