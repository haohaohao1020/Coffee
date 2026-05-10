# 咖啡店顾客自助点单系统 - 快速启动指南

## ✅ 当前状态

- ✅ **数据库**：MySQL已启动，数据已导入（10个商品、6个分类、门店、优惠券、活动）
- ✅ **代码修改**：已适配JDK 8 + Spring Boot 2.7.18
- ✅ **Redis替代**：使用内存存储验证码，无需Redis
- ✅ **前端修改**：已改为调用真实API而非mock

---

## 🚀 启动步骤

### 第一步：启动后端（推荐用IDEA）

1. **打开 IntelliJ IDEA**
   - File → Open → 选择 `e:\LLMcode\Coffee\CoffeeBackEnd`
   
2. **等待Maven下载依赖**
   - 首次打开会自动下载依赖，需要几分钟
   
3. **运行项目**
   - 找到 `CoffeeBackendApplication.java`
   - 右键 → Run 'CoffeeBackendApplication'
   
4. **验证启动**
   - 控制台出现：`Started CoffeeBackendApplication in X seconds`
   - 浏览器访问：http://localhost:8080/store/info
   - 应该返回门店信息的JSON

---

### 第二步：启动前端（HBuilderX）

1. **打开 HBuilderX**
   - 文件 → 打开目录 → 选择 `e:\LLMcode\Coffee\Customer`
   
2. **运行到浏览器**
   - 右键 `manifest.json` → 运行 → 运行到浏览器 → Chrome
   
3. **测试登录**
   - 手机号：任意（如 13800138000）
   - 验证码：123456（固定测试验证码）
   - 点击登录

---

## 📊 数据库数据（已导入）

### 商品列表（10个）
| ID | 名称 | 分类 | 价格 | 状态 |
|----|------|------|------|------|
| 1 | Americano | 经典咖啡 | ¥18 | 上架 |
| 2 | Latte | 经典咖啡 | ¥25 | 上架 |
| 3 | Caramel Macchiato | 特调咖啡 | ¥32 | 上架 |
| 4 | Oat Milk Latte | 新鲜奶饮 | ¥28 | 上架 |
| 5 | Tiramisu | 精选甜品 | ¥35 | 上架 |
| 6 | Cheesecake | 精选甜品 | ¥28 | 下架 |
| 7 | Croissant | 美味小食 | ¥15 | 上架 |
| 8 | Iced Americano | 经典咖啡 | ¥20 | 上架 |
| 9 | Matcha Latte | 特调咖啡 | ¥26 | 上架 |
| 10 | Mango Smoothie | 新鲜奶饮 | ¥22 | 上架 |

### 商品图片说明
所有商品图片URL与前端mock.js中的完全一致，联调时可以正常显示。

### 测试数据验证
```sql
-- 运行以下SQL验证数据
USE coffee_shop;

-- 查门店
SELECT * FROM store;

-- 查商品（带图片）
SELECT id, name, price, image FROM goods;

-- 查优惠券
SELECT * FROM coupon;
```

---

## 🔧 数据库连接配置

文件：`CoffeeBackEnd/src/main/resources/application.yml`

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/coffee_shop
    username: root
    password: root    # 如有修改请更新这里
```

---

## 📱 测试流程

### 1. 登录测试
- 打开登录页
- 输入手机号：`13800138000`
- 点击"发送验证码"
- 输入验证码：`123456`
- 点击登录 → 应该跳转首页

### 2. 首页测试
- 检查门店Logo是否显示
- 检查商品分类是否显示
- 检查热门商品和新品是否显示图片
- 检查活动弹窗

### 3. 商品点单测试
- 点击商品分类
- 商品列表应该有图片和价格
- 点击商品查看详情
- 选择规格和加料
- 加入购物车

### 4. 购物车测试
- 查看购物车商品
- 修改数量
- 计算金额

### 5. 下单测试
- 选择堂食/外带
- 输入手机号
- 点击支付
- 支付成功后查看订单

### 6. 订单中心
- 查看订单列表
- 查看订单详情
- 可以取消待支付订单

### 7. 个人中心
- 查看用户信息
- 查看积分
- 查看优惠券

---

## 🔍 API 测试（后端启动后）

可以用Postman或浏览器测试：

| 接口 | 方法 | URL | 说明 |
|------|------|-----|------|
| 门店信息 | GET | http://localhost:8080/store/info | 无需登录 |
| 商品分类 | GET | http://localhost:8080/goods/categories | 无需登录 |
| 商品列表 | GET | http://localhost:8080/goods/list | 无需登录 |
| 商品详情 | GET | http://localhost:8080/goods/detail/1 | 无需登录 |
| 热门商品 | GET | http://localhost:8080/goods/hot | 无需登录 |
| 新品商品 | GET | http://localhost:8080/goods/new | 无需登录 |
| 活动信息 | GET | http://localhost:8080/activity/current | 无需登录 |
| 发送验证码 | POST | http://localhost:8080/user/sendCode | body: {"phone":"13800138000"} |
| 登录 | POST | http://localhost:8080/user/login | body: {"phone":"13800138000","code":"123456"} |

---

## ⚠️ 常见问题

### Q: 后端启动报错？
**A:** 检查以下几点：
1. MySQL是否已启动（服务：MySQL80）
2. MySQL密码是否正确（默认root）
3. JDK版本是否为8或更高

### Q: 前端请求失败？
**A:** 检查：
1. 后端是否已启动（端口8080）
2. 浏览器控制台网络请求是否有CORS错误
3. Token是否正确携带

### Q: 商品图片不显示？
**A:** 图片URL是动态生成的，需要确保能访问互联网。

### Q: 验证码登录失败？
**A:** 使用固定验证码 `123456` 测试，任意手机号都可以。

---

## 📁 项目结构

```
Coffee/
├── CoffeeBackEnd/          # 后端项目
│   ├── pom.xml            # Maven配置（已改为Spring Boot 2.7.18）
│   ├── src/main/
│   │   ├── java/com/coffee/
│   │   └── resources/
│   │       ├── application.yml  # 配置文件
│   │       └── init.sql         # 数据库初始化脚本
│   └── start.bat          # Windows启动脚本
│
└── Customer/              # 前端项目（uni-app）
    └── src/
        ├── api/index.js   # API定义（已配置）
        └── utils/request.js # 请求工具
```

---

## 🎯 下一步

1. 打开IDEA，运行后端项目
2. 打开HBuilderX，运行前端到浏览器
3. 登录测试（验证码123456）
4. 完整测试商品浏览、购物车、下单流程

---

**有问题请查看控制台输出或浏览器网络请求！**
