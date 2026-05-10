# IntelliJ IDEA 启动指南

## 步骤 1：在IDEA中打开项目

1. 打开 IntelliJ IDEA
2. 点击 `File` → `Open`
3. 选择目录：`e:\LLMcode\Coffee\CoffeeBackEnd`
4. 点击 `OK`

## 步骤 2：等待Maven下载依赖

首次打开项目时，IDEA会自动：
- 检测到pom.xml
- 下载所有Maven依赖
- 索引项目文件

**这可能需要5-10分钟，请耐心等待！**

状态栏会显示：
```
正在下载Maven依赖...
正在索引...
```

## 步骤 3：检查项目JDK配置

1. `File` → `Project Structure` → `Project`
2. 确认 SDK 是 `JDK 1.8` 或更高版本
3. 确认 Language level 是 `8`

## 步骤 4：运行项目

方式一：
1. 在项目结构中找到：`src/main/java/com/coffee/CoffeeBackendApplication.java`
2. 右键点击该文件
3. 选择 `Run 'CoffeeBackendApplication'`

方式二：
1. 点击右上角绿色的 ▶ 运行按钮
2. 如果没有运行配置，点击 `Add Configuration...`
3. 添加 `Application` 配置
4. Main class: `com.coffee.CoffeeBackendApplication`
5. 点击运行

## 步骤 5：验证启动

控制台应该显示类似：
```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::        (v2.7.18)

Started CoffeeBackendApplication in X.XXX seconds
```

然后在浏览器访问：
- http://localhost:8080/store/info
- 应该返回门店信息JSON

## 步骤 6：如果遇到问题

### 问题1：Maven依赖下载失败
**解决：**
1. `File` → `Settings` → `Build, Execution, Deployment` → `Build Tools` → `Maven`
2. 确保 Maven home path 正确
3. 或者点击右下角 Maven 面板 → 刷新按钮

### 问题2：JDK版本不匹配
**解决：**
1. `File` → `Project Structure` → `Project`
2. SDK 选择 JDK 1.8 或更高
3. Language level 选择 8

### 问题3：编译错误
**解决：**
1. `Build` → `Rebuild Project`
2. 查看底部 `Build` 面板的错误信息

### 问题4：数据库连接失败
**解决：**
1. 确认MySQL已启动：`net start MySQL80`
2. 确认数据库已创建：运行 `init.sql`
3. 检查 `application.yml` 中的密码是否正确

## 数据库配置

当前配置在 `application.yml`：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/coffee_shop
    username: root
    password: root    # 如果你的密码不同，请修改这里
```

## 前端启动

后端启动成功后：
1. 打开 HBuilderX
2. 打开 `e:\LLMcode\Coffee\Customer` 项目
3. 运行到浏览器
4. 测试登录：
   - 手机号：任意（如 13800138000）
   - 验证码：123456
