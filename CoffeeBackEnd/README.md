# 咖啡店顾客自助点单系统后端接口 - 项目启动指南

## 📋 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.2.5 | 核心框架 |
| Java | 17 | 编程语言 |
| MyBatis-Plus | 3.5.5 | ORM框架 |
| MySQL | 8.0+ | 数据库 |
| Redis | 6.0+ | 缓存（验证码） |
| JWT | 0.12.5 | Token认证 |
| Hutool | 5.8.26 | 工具库 |

---

## 🚀 快速启动

### 1. 环境准备

**必需软件：**
- JDK 17 或更高版本
- MySQL 8.0 或更高版本
- Redis 6.0 或更高版本
- Maven 3.8+

**检查环境：**
```bash
java -version
mysql --version
redis-cli --version
mvn -version
```

---

### 2. 数据库初始化

#### 2.1 创建数据库并导入数据

**方式一：使用命令行**

```bash
# 登录MySQL
mysql -u root -p

# 执行建表脚本
# 将 password 替换为你的MySQL密码
mysql -u root -ppassword < e:\LLMcode\Coffee\CoffeeBackEnd\src\main\resources\schema.sql
```

**方式二：手动执行SQL**

1. 打开MySQL客户端（如Navicat、DBeaver或MySQL Workbench）
2. 执行 `e:\LLMcode\Coffee\CoffeeBackEnd\src\main\resources\schema.sql` 文件

**数据库配置说明：**
- 数据库名：`coffee_shop`
- 字符集：`utf8mb4`
- 默认包含测试数据（门店、分类、商品、优惠券、活动）

#### 2.2 修改数据库配置

编辑 `application.yml` 文件，根据你的本地环境修改：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/coffee_shop?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root           # 修改为你的MySQL用户名
    password: 123456         # 修改为你的MySQL密码
  
  data:
    redis:
      host: localhost
      port: 6379
      password:              # 如果Redis有密码，填在这里
      database: 0
```

---

### 3. 启动Redis

**Windows：**
```bash
# 如果Redis已安装为服务
net start redis

# 或直接运行
cd C:\Program Files\Redis
redis-server.exe
```

**验证Redis是否运行：**
```bash
redis-cli ping
# 返回 PONG 表示正常
```

---

### 4. 启动后端项目

#### 方式一：使用IDEA（推荐）

1. 打开 IntelliJ IDEA
2. File → Open → 选择 `e:\LLMcode\Coffee\CoffeeBackEnd` 文件夹
3. 等待Maven依赖下载完成
4. 找到 `CoffeeBackendApplication.java`，右键 → Run
5. 看到 `Started CoffeeBackendApplication in X seconds` 表示启动成功

#### 方式二：使用命令行

```bash
cd e:\LLMcode\Coffee\CoffeeBackEnd

# 编译打包
mvn clean package -DskipTests

# 运行
java -jar target/coffee-backend-1.0.0.jar
```

---

### 5. 验证启动

访问以下地址验证：

```
# 健康检查
GET http://localhost:8080/store/info

# 商品分类
GET http://localhost:8080/goods/categories

# 登录测试（POST）
POST http://localhost:8080/user/login
Content-Type: application/json

{
    "phone": "13800138000",
    "code": "123456"
}
```

---

## 🔌 API接口列表

### 1. 用户模块

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 发送验证码 | POST | /user/sendCode | 模拟发送验证码 |
| 登录 | POST | /user/login | 手机号验证码登录 |
| 获取用户信息 | GET | /user/info | 需要Token |
| 退出登录 | POST | /user/logout | 清除Token |

### 2. 门店模块

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 获取门店信息 | GET | /store/info | 无需Token |

### 3. 商品模块

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 获取商品分类 | GET | /goods/categories | 无需Token |
| 热门推荐 | GET | /goods/hot | 无需Token |
| 新品上市 | GET | /goods/new | 无需Token |
| 商品列表 | GET | /goods/list | 支持分页和条件查询 |
| 商品详情 | GET | /goods/detail/{id} | 无需Token |

### 4. 购物车模块

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 添加购物车 | POST | /cart/add | 需要Token |
| 购物车列表 | GET | /cart/list | 需要Token |
| 更新数量 | POST | /cart/update | 需要Token |
| 删除商品 | POST | /cart/delete | 需要Token |

### 5. 优惠券模块

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 我的优惠券 | GET | /coupon/list | 需要Token |
| 可用优惠券 | GET | /coupon/available | 需要Token |

### 6. 订单模块

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 创建订单 | POST | /order/create | 需要Token |
| 订单列表 | GET | /order/list | 需要Token |
| 订单详情 | GET | /order/detail/{id} | 需要Token |
| 支付订单 | POST | /order/pay | 需要Token |
| 取消订单 | POST | /order/cancel | 需要Token |
| 申请退款 | POST | /order/refund | 需要Token |

### 7. 活动模块

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 当前活动 | GET | /activity/current | 无需Token |

---

## 🧪 测试指南

### 1. 准备工作

1. **确保后端已启动**：访问 http://localhost:8080/store/info
2. **确保前端已配置**：`Customer/src/utils/request.js` 中的 `BASE_URL` 为 `http://localhost:8080`
3. **启动前端项目**：在 HBuilderX 中运行到浏览器或微信开发者工具

### 2. 功能测试流程

#### 步骤1：登录测试
1. 打开登录页面
2. 输入手机号：`13800138000`
3. 点击"发送验证码"
4. 输入验证码：`123456`
5. 点击登录
6. **预期结果**：登录成功，跳转首页，本地存储有token

#### 步骤2：首页测试
1. 登录后进入首页
2. 检查门店信息（logo、名称、营业时间、公告）
3. 检查商品分类
4. 检查热门推荐和新品
5. 检查活动弹窗
6. **预期结果**：所有数据正常显示

#### 步骤3：商品点单测试
1. 点击"点单"或商品分类
2. 浏览商品列表
3. 点击商品查看详情
4. 选择规格（杯型、温度、甜度、冰量）
5. 选择加料
6. 点击"加入购物车"
7. **预期结果**：规格选择正常，加入购物车成功

#### 步骤4：购物车测试
1. 点击底部购物车
2. 查看购物车列表
3. 修改商品数量（+/-）
4. 删除商品
5. 查看金额计算
6. **预期结果**：购物车操作正常，金额计算正确

#### 步骤5：优惠券测试
1. 在购物车或结算页查看可用优惠券
2. 选择优惠券
3. **预期结果**：优惠金额自动计算

#### 步骤6：结算下单测试
1. 选择堂食或外带
2. 输入手机号
3. 填写备注（可选）
4. 选择支付方式（微信/支付宝）
5. 点击"立即支付"
6. **预期结果**：支付成功，跳转订单成功页，显示取餐号

#### 步骤7：订单中心测试
1. 点击"订单"
2. 切换标签（全部/待支付/制作中/已完成/已取消）
3. 查看订单详情
4. 取消待支付订单
5. 申请退款（制作中订单）
6. **预期结果**：订单列表正常显示，状态切换正确

#### 步骤8：个人中心测试
1. 点击"我的"
2. 查看会员信息和积分
3. 查看我的优惠券
4. 查看消费记录/取餐记录
5. 退出登录
6. **预期结果**：所有功能正常

---

## 🐛 常见问题

### Q1: 启动报错：数据库连接失败
**原因**：MySQL未启动或配置错误
**解决**：
1. 检查MySQL服务是否运行：`net start mysql`
2. 检查`application.yml`中的用户名和密码
3. 确认数据库`coffee_shop`已创建

### Q2: 启动报错：Redis连接失败
**原因**：Redis未启动
**解决**：
1. Windows：`net start redis` 或运行 `redis-server.exe`
2. 如果不需要Redis，可以注释掉`UserServiceImpl`中的Redis代码（验证码改用内存存储）

### Q3: 前端无法请求后端（跨域）
**原因**：CORS配置问题
**解决**：
1. 确认后端已配置跨域（`WebConfig.java`）
2. 确认前端`BASE_URL`正确
3. 微信小程序需要在开发者工具中勾选"不校验合法域名"

### Q4: 商品规格无法显示
**原因**：JSON解析问题
**解决**：
1. 检查数据库中`goods`表的`specs`和`toppings`字段是否为有效JSON
2. 查看后端控制台是否有JSON解析错误

### Q5: 订单创建失败
**原因**：事务或数据校验问题
**解决**：
1. 检查商品库存是否充足
2. 检查购物车商品是否存在
3. 查看后端控制台错误信息

---

## 📁 项目结构

```
CoffeeBackEnd/
├── src/main/java/com/coffee/
│   ├── CoffeeBackendApplication.java    # 启动类
│   ├── common/                          # 公共类
│   │   ├── Result.java                  # 统一响应
│   │   └── UserContext.java             # 用户上下文
│   ├── config/                          # 配置类
│   │   ├── WebConfig.java               # Web配置（跨域、拦截器）
│   │   ├── MybatisPlusConfig.java       # MyBatis-Plus配置
│   │   └── MyMetaObjectHandler.java     # 自动填充
│   ├── controller/                      # 控制器层
│   │   ├── UserController.java
│   │   ├── StoreController.java
│   │   ├── GoodsController.java
│   │   ├── CartController.java
│   │   ├── CouponController.java
│   │   ├── OrderController.java
│   │   └── ActivityController.java
│   ├── dto/                             # 数据传输对象
│   ├── entity/                          # 实体类
│   ├── exception/                       # 异常处理
│   │   ├── BusinessException.java
│   │   └── GlobalExceptionHandler.java
│   ├── mapper/                          # Mapper接口
│   ├── security/                        # 安全相关
│   │   └── JwtInterceptor.java          # JWT拦截器
│   ├── service/                         # 服务层
│   │   ├── impl/                        # 实现类
│   │   └── *Service.java                # 接口
│   └── utils/                           # 工具类
│       └── JwtUtils.java
├── src/main/resources/
│   ├── application.yml                  # 应用配置
│   └── schema.sql                       # 数据库脚本
└── pom.xml                              # Maven配置
```

---

## 📝 前端修改说明

为了实现前后端联调，已对以下前端文件进行修改：

### 修改的文件：
1. **`src/pages/index/index.vue`** - 首页
   - 移除 `mockApi` 导入
   - 使用 `this.$api` 调用接口

2. **`src/pages/goods/list.vue`** - 商品列表
   - 移除 `mockApi` 导入
   - 使用 `this.$api` 调用接口

3. **`src/pages/goods/detail.vue`** - 商品详情
   - 移除 `mockApi` 导入
   - 使用 `this.$api` 调用接口

4. **`src/pages/cart/cart.vue`** - 购物车
   - 移除 `mockApi` 导入
   - 使用 `this.$api` 调用接口

5. **`src/pages/order/list.vue`** - 订单列表
   - 移除 `mockApi` 导入
   - 使用 `this.$api` 调用接口

6. **`src/pages/order/detail.vue`** - 订单详情
   - 移除 `mockApi` 导入
   - 使用 `this.$api` 调用接口

7. **`src/pages/order/checkout.vue`** - 结算页
   - 移除 `mockApi` 导入
   - 修改 `handlePay` 方法，调用真实后端接口

8. **`src/utils/request.js`** - 请求工具
   - 修改 `handleResponse`，支持处理不同响应格式

---

## ✅ 接口与前端一一对应

| 前端调用 | 后端接口 | 状态 |
|---------|---------|------|
| `$api.sendCode(phone)` | `POST /user/sendCode` | ✅ 已实现 |
| `$api.login(phone, code)` | `POST /user/login` | ✅ 已实现 |
| `$api.getUserInfo()` | `GET /user/info` | ✅ 已实现 |
| `$api.logout()` | `POST /user/logout` | ✅ 已实现 |
| `$api.getStoreInfo()` | `GET /store/info` | ✅ 已实现 |
| `$api.getCategories()` | `GET /goods/categories` | ✅ 已实现 |
| `$api.getGoodsList(params)` | `GET /goods/list` | ✅ 已实现 |
| `$api.getGoodsDetail(id)` | `GET /goods/detail/{id}` | ✅ 已实现 |
| `$api.getHotGoods()` | `GET /goods/hot` | ✅ 已实现 |
| `$api.getNewGoods()` | `GET /goods/new` | ✅ 已实现 |
| `$api.getCoupons(params)` | `GET /coupon/list` | ✅ 已实现 |
| `$api.getAvailableCoupons(amount)` | `GET /coupon/available` | ✅ 已实现 |
| `$api.createOrder(data)` | `POST /order/create` | ✅ 已实现 |
| `$api.payOrder(id, method)` | `POST /order/pay` | ✅ 已实现 |
| `$api.getOrders(params)` | `GET /order/list` | ✅ 已实现 |
| `$api.getOrderDetail(id)` | `GET /order/detail/{id}` | ✅ 已实现 |
| `$api.cancelOrder(id)` | `POST /order/cancel` | ✅ 已实现 |
| `$api.applyRefund(id, reason)` | `POST /order/refund` | ✅ 已实现 |
| `$api.getActivity()` | `GET /activity/current` | ✅ 已实现 |

---

## 🎯 测试数据

### 默认测试账号
- **手机号**：`13800138000`（任意手机号都可登录）
- **验证码**：`123456`（固定验证码，任意输入都可通过）

### 默认测试数据
- **门店**：咖啡时光旗舰店（1家）
- **商品分类**：6个（热销推荐、经典咖啡、特调咖啡、新鲜奶饮、精选甜品、美味小食）
- **商品**：10个（美式、拿铁、焦糖玛奇朵等）
- **优惠券**：3张（新人券、满减券、折扣券）
- **活动**：开业大酬宾

---

## 📞 支持

如有问题，请检查：
1. MySQL和Redis是否正常运行
2. 配置文件是否正确
3. 后端控制台是否有错误信息
4. 前端开发者工具网络请求是否正常

---

**启动成功后，你就可以完整地测试咖啡店顾客自助点单系统了！** 🎉
