# CLAUDE.md - fanlab-etf-push项目文档

## 1. 项目概览

**fanlab-etf-push** 是一个基于Spring Boot的ETF数据推送系统，主要功能包括：

- **数据采集**：定时从新浪财经API和AKShare获取ETF交易数据和指数PE数据
- **数据处理**：整合交易数据和PE数据，计算PE分位和投资建议
- **数据推送**：通过企业微信机器人向指定群组推送每日ETF数据报告
- **数据存储**：将历史数据持久化到MySQL数据库，支持历史查询和分析

**核心价值**：为投资者提供每日ETF市场数据、PE估值分析和投资建议，帮助做出更明智的投资决策。

## 2. 技术栈

### 后端技术
- **Java 21** - 编程语言
- **Spring Boot 2.7.18** - 应用框架
- **MyBatis-Plus 3.5.5** - ORM框架
- **MySQL 8.0** - 数据库
- **Lombok** - 代码简化工具

### 数据源
- **新浪财经API** - ETF实时交易数据
- **AKShare** - 指数PE数据
- **Tushare Pro Java SDK** - 备用数据源

### 工具库
- **Jsoup 1.17.2** - HTML解析
- **Apache POI 5.2.5** - Excel处理
- **FastJSON 2.0.33** - JSON处理

### 开发工具
- **Maven** - 项目构建
- **IntelliJ IDEA** - 推荐IDE
- **Git** - 版本控制

## 3. 项目结构

```
fanlab-etf-push/
├── etf-push/                          # 主模块
│   ├── src/main/java/com/fanlab/push/
│   │   ├── application/              # 应用层
│   │   │   ├── service/             # 应用服务
│   │   │   └── dto/                 # 数据传输对象
│   │   ├── controller/              # 控制层
│   │   │   ├── DailyDataUpdateController.java
│   │   │   ├── EtfPushController.java
│   │   │   └── IndexController.java
│   │   ├── domain/                  # 领域层
│   │   │   ├── constants/           # 常量定义
│   │   │   ├── model/              # 领域模型
│   │   │   │   ├── entity/        # 实体类
│   │   │   │   ├── dto/           # DTO
│   │   │   │   └── valueobject/   # 值对象
│   │   │   ├── repository/         # 仓储接口
│   │   │   ├── service/            # 领域服务接口
│   │   │   └── impl/               # 领域服务实现
│   │   ├── infrastructure/          # 基础设施层
│   │   │   ├── client/             # 外部客户端
│   │   │   │   ├── SinaFinanceClient.java
│   │   │   │   ├── AkShareClient.java
│   │   │   │   └── EtfDataClient.java
│   │   │   └── wechat/             # 微信推送
│   │   │       ├── WeComRobotClient.java
│   │   │       ├── dto/            # 微信DTO
│   │   │       └── exception/      # 微信异常
│   │   ├── scheduler/              # 定时任务（数据更新和推送）
│   │   │   ├── DailyDataUpdateScheduler.java
│   │   │   └── EtfPushScheduler.java
│   │   ├── schedule/               # 定时任务（数据获取）
│   │   │   └── EtfDataSyncTask.java
│   │   ├── config/                 # 配置类
│   │   │   ├── AppConfig.java
│   │   │   ├── EtfConfigProperties.java
│   │   │   └── WeComRobotProperties.java
│   │   └── PushApplication.java    # Spring Boot启动类
│   ├── src/main/resources/
│   │   ├── application.yml         # 主配置文件
│   │   ├── sql/                    # 数据库脚本
│   │   │   └── init_tables.sql
│   │   └── mappers/                # MyBatis映射文件
│   ├── src/main/python/            # Python数据采集脚本
│   │   └── fetch_daily_etf_data.py
│   ├── md/                         # 项目文档
│   │   ├── 编码规范.md
│   │   ├── ETF数据获取接口说明.md
│   │   ├── 异步推送企业微信群机器人消息.md
│   │   └── ETF对应的数据表.md
│   └── pom.xml                     # Maven配置
├── etf_510300_历史数据.xlsx         # 示例数据文件
├── etf_510500_历史数据.xlsx         # 示例数据文件
├── pom.xml                         # 父POM
└── CLAUDE.md                       # 本项目文档
```

## 4. 开发环境配置

### 4.1 环境要求
- **JDK 21**：确保已安装并配置JAVA_HOME环境变量
- **MySQL 8.0+**：数据库服务
- **Maven 3.6+**：项目构建工具
- **Git**：版本控制
- **Python 3.8+**（可选）：用于运行数据采集脚本

### 4.2 IDE配置（IntelliJ IDEA推荐）
1. 安装Lombok插件
2. 启用注解处理：Settings → Build, Execution, Deployment → Compiler → Annotation Processors → 勾选"Enable annotation processing"
3. 配置Maven：Settings → Build, Execution, Deployment → Build Tools → Maven

### 4.3 数据库初始化
1. 创建数据库：
   ```sql
   CREATE DATABASE fanlab_etf_push CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
2. 执行初始化脚本：
   ```bash
   mysql -u root -p fanlab_etf_push < etf-push/src/main/resources/sql/init_tables.sql
   ```

### 4.4 配置文件设置
复制并修改`application.yml`中的配置：
```yaml
# 数据库配置
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/fanlab_etf_push?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: your_username
    password: your_password

# 企业微信机器人配置
wecom:
  robot:
    webhookUrl: "https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=your_webhook_key"
```

## 5. 常用命令

### 5.1 Maven命令
```bash
# 清理并编译项目
mvn clean compile

# 运行测试
mvn test

# 打包项目（跳过测试）
mvn clean package -DskipTests

# 运行Spring Boot应用
mvn spring-boot:run

# 安装到本地仓库
mvn clean install
```

### 5.2 应用运行
```bash
# 方式1：使用Maven插件运行
cd etf-push
mvn spring-boot:run

# 方式2：运行打包后的JAR
java -jar target/etf-push-1.0-SNAPSHOT.jar

# 方式3：指定配置文件运行
java -jar target/etf-push-1.0-SNAPSHOT.jar --spring.config.location=file:/path/to/application.yml
```

### 5.3 Python脚本运行
```bash
# 运行Python数据采集脚本
cd etf-push/src/main/python
python fetch_daily_etf_data.py 510300,510500
```

### 5.4 开发调试
```bash
# 启用调试模式
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=n,address=5005"

# 查看应用日志
tail -f logs/application.log
```

## 6. 代码规范

基于项目中的[编码规范.md](etf-push/md/编码规范.md)，以下是核心规范要点：

### 6.1 实体类规范
- 使用`@Data`注解自动生成getter/setter
- 使用`@TableName`指定数据库表名
- 主键使用`@TableId(type = IdType.AUTO)`自增策略
- 每个字段必须有JavaDoc注释

### 6.2 DTO规范
- DTO类名以`DTO`结尾
- 使用`@Data`注解
- 字段注释清晰说明含义

### 6.3 值对象规范
- 使用`@Value`注解生成不可变对象
- 类名以描述性单词结尾（如`PriceData`、`TradeData`）

### 6.4 Controller规范
- 使用`@RestController`和`@RequestMapping`注解
- 使用构造器注入依赖
- 每个公开接口方法必须有JavaDoc注释
- 统一异常处理和响应格式

### 6.5 Service规范
- 定义接口和实现类分离
- 实现类使用`@Service`注解
- 方法注释包含`@param`和`@return`说明

### 6.6 定时任务规范
- 使用`@Component`和`@Slf4j`注解
- 定时方法使用`@Scheduled`注解
- Cron表达式添加注释说明
- 任务开始、结束、成功、失败都记录日志

### 6.7 日志规范
- 使用`@Slf4j`注解
- 使用占位符`{}`进行参数化日志
- 敏感信息不得记录到日志
- 异常使用`log.error("描述", e)`格式记录堆栈

### 6.8 异常处理规范
- 捕获具体异常类型，不捕获`Exception`或`Throwable`
- 异常必须处理，不能吞掉异常
- 使用`try-with-resources`自动关闭资源

## 7. 数据库配置

### 7.1 数据库表结构
项目包含以下核心表：

1. **etf_fund_info** - ETF基金信息表
   - 存储ETF基金的基本信息（代码、名称、对应指数）
   - 唯一索引：`fund_code`

2. **etf_history_data** - ETF历史数据表
   - 存储每日ETF交易数据（开盘价、收盘价、成交量等）
   - 唯一索引：`fund_code` + `date`

3. **index_pe_history** - 指数PE历史数据表
   - 存储指数每日PE数据（静态PE、滚动PE等）
   - 唯一索引：`index_name` + `date`

详细表结构见[init_tables.sql](etf-push/src/main/resources/sql/init_tables.sql)

### 7.2 数据初始化
系统启动时会自动插入默认ETF配置：
- 510300 - 沪深300ETF
- 510500 - 中证500ETF

### 7.3 数据库管理
```sql
-- 查看ETF数据
SELECT * FROM etf_fund_info;

-- 查看最近7天ETF历史数据
SELECT * FROM etf_history_data
WHERE fund_code = '510300'
AND date >= DATE_SUB(CURDATE(), INTERVAL 7 DAY)
ORDER BY date DESC;

-- 查看指数PE数据
SELECT * FROM index_pe_history
WHERE index_name = '沪深300'
ORDER BY date DESC LIMIT 10;
```

## 8. API文档

### 8.1 健康检查接口
```
GET /health
响应：ok
```

### 8.2 手动触发数据更新
```
POST /api/daily-update/trigger
响应：{
  "success": true,
  "message": "数据更新成功",
  "successCount": 2,
  "failCount": 0,
  "details": "详细更新结果..."
}
```

### 8.3 手动触发推送
```
POST /api/push/trigger
响应：{
  "success": true,
  "message": "推送成功",
  "timestamp": "2026-03-08T10:30:00"
}
```

### 8.4 查询ETF数据
> 注意：当前版本没有提供查询单个ETF数据的REST API端点。数据主要通过定时任务更新和推送，可通过数据库直接查询历史数据。

## 9. 定时任务

### 9.1 定时任务配置
系统包含以下定时任务：

1. **A股ETF数据获取任务** (`EtfDataSyncTask`)
   - 执行时间：每日17:00
   - 功能：获取沪深300ETF(510300)和中证500ETF(510500)的交易数据
   - 配置：`@Scheduled(cron = "0 0 17 * * ?")`

2. **美股ETF数据获取任务** (`EtfDataSyncTask`)
   - 执行时间：每日22:00
   - 功能：获取标普500ETF(513500)和纳指100ETF(159941)的交易数据
   - 配置：`@Scheduled(cron = "0 0 22 * * ?")`

3. **每日数据更新任务** (`DailyDataUpdateScheduler`)
   - 执行时间：每日22:30
   - 功能：执行数据更新逻辑，包括数据处理和存储
   - 配置：`@Scheduled(cron = "0 30 22 * * ?")`

4. **每日数据推送任务** (`EtfPushScheduler`)
   - 执行时间：每日22:45
   - 功能：向企业微信群推送当日ETF数据报告
   - 配置：`@Scheduled(cron = "0 45 22 * * ?")`

### 9.2 定时任务管理
```java
// 定时任务类位置
// etf-push/src/main/java/com/fanlab/push/schedule/EtfDataSyncTask.java
// etf-push/src/main/java/com/fanlab/push/scheduler/DailyDataUpdateScheduler.java
// etf-push/src/main/java/com/fanlab/push/scheduler/EtfPushScheduler.java

// 手动执行定时任务（通过API）
POST /api/daily-update/trigger
POST /api/push/trigger
```

### 9.3 定时任务日志
定时任务执行日志记录在应用日志中，包含：
- 任务开始时间
- 数据获取结果
- 推送结果
- 异常信息

## 10. 企业微信推送配置

### 10.1 企业微信机器人配置
1. 在企业微信中创建群聊
2. 添加群机器人，获取Webhook URL
3. 在`application.yml`中配置Webhook URL：
   ```yaml
   wecom:
     robot:
       webhookUrl: "https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=your_key"
   ```

### 10.2 消息模板
推送消息使用Markdown格式，模板定义在[CommonConstants.java](etf-push/src/main/java/com/fanlab/push/domain/constants/CommonConstants.java)中，包含以下内容：
```
📊 ETF 数据推送
推送时间: {推送时间}
总计: {ETF数量} 只 ETF

ETF 信息
- 名称: {ETF名称}
- 代码: {ETF代码}
- 开盘价: {开盘价}
- 收盘价: {收盘价}
- 最高价: {最高价}
- 最低价: {最低价}
- 当日PE: {PE值}
- PE解读: {投资建议}

---
数据来源: AKShare | Tushare
更新周期: 每日22:45后
```

### 10.3 PE解读逻辑
基于PE分位计算投资建议（定义在CommonConstants.java中）：
- **PE分位 < 30%**：低估区间，建议加大投资
  > 📈 **数据解读**：当前PE分位 {percent}%，处于历史低估区(低于历史30%的时间)。历史上，该区间坚持定投的盈利概率较高。可根据自身情况酌情考虑。

- **30% ≤ PE分位 ≤ 70%**：合理区间，按计划定投
  > ⚖️ **市场温度**：当前PE分位 {percent}%，处于合理区间（位于历史30%-70%区间）。定投计划可按基础金额执行。

- **PE分位 > 70%**：高估区间，谨慎投资
  > ⚠️ **数据提醒**：当前PE分位 {percent}%，处于历史高估区（高于历史70%的区间）。此区间市场波动可能较大，请结合自身情况谨慎决策。

### 10.4 推送频率限制
企业微信机器人限制：
- 每分钟最多20条消息（配置：`rateLimit: 20`）
- 单条消息最大4096字节（配置：`maxMessageBytes: 4096`）
- 连接超时：5000毫秒（配置：`connectTimeout: 5000`）
- 读取超时：10000毫秒（配置：`readTimeout: 10000`）

## 11. 部署指南

### 11.1 本地部署
```bash
# 1. 克隆代码
git clone <repository-url>
cd fanlab-etf-push

# 2. 配置数据库
# 修改application.yml中的数据库连接信息

# 3. 构建项目
cd etf-push
mvn clean package -DskipTests

# 4. 运行应用
java -jar target/etf-push-1.0-SNAPSHOT.jar
```

### 11.2 生产环境部署
```bash
# 1. 使用生产配置文件
java -jar etf-push-1.0-SNAPSHOT.jar \
  --spring.config.location=file:/etc/etf-push/application-prod.yml

# 2. 使用systemd服务（Linux）
# 创建服务文件：/etc/systemd/system/etf-push.service
[Unit]
Description=ETF Push Service
After=network.target

[Service]
User=etfuser
WorkingDirectory=/opt/etf-push
ExecStart=/usr/bin/java -jar etf-push-1.0-SNAPSHOT.jar
SuccessExitStatus=143
Restart=always

[Install]
WantedBy=multi-user.target
```

### 11.3 Docker部署
```dockerfile
# Dockerfile
FROM openjdk:21-jdk-slim
COPY target/etf-push-1.0-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

```bash
# 构建镜像
docker build -t etf-push:latest .

# 运行容器
docker run -d \
  -p 8080:8080 \
  -v /path/to/config:/config \
  -e SPRING_CONFIG_LOCATION=file:/config/application.yml \
  --name etf-push \
  etf-push:latest
```

## 12. 故障排除

### 12.1 常见问题

#### 问题1：数据库连接失败
**症状**：应用启动时报数据库连接异常
**解决**：
1. 检查`application.yml`中的数据库配置
2. 确认MySQL服务正在运行
3. 检查网络连接和防火墙设置
4. 验证数据库用户权限

#### 问题2：数据获取失败
**症状**：定时任务日志显示数据获取失败
**解决**：
1. 检查网络连接，确保可以访问新浪财经和AKShare
2. 查看API响应，确认数据格式是否变化
3. 检查日志中的具体错误信息
4. 尝试手动触发数据更新测试

#### 问题3：企业微信推送失败
**症状**：推送任务执行但消息未收到
**解决**：
1. 检查Webhook URL配置是否正确
2. 确认企业微信机器人未被移除或禁用
3. 查看推送日志，确认消息是否成功发送
4. 检查消息内容是否超过4096字节限制

#### 问题4：定时任务不执行
**症状**：定时任务未按计划执行
**解决**：
1. 检查应用日志，确认定时任务是否启动
2. 验证服务器时间是否正确
3. 检查Cron表达式配置
4. 确认应用未处于休眠或停止状态

### 12.2 日志查看
```bash
# 查看应用日志
tail -f logs/application.log

# 查看错误日志
grep -i "error\|exception" logs/application.log

# 查看定时任务日志
grep -i "scheduled\|定时任务" logs/application.log

# 查看数据获取日志
grep -i "fetch\|获取" logs/application.log
```

### 12.3 调试模式
```bash
# 启用调试日志
# 在application.yml中添加
logging:
  level:
    com.fanlab.push: DEBUG
    org.springframework.web: DEBUG

# 或通过命令行参数
java -jar etf-push-1.0-SNAPSHOT.jar --debug
```

### 12.4 性能监控
```bash
# 查看应用健康状态
curl http://localhost:8080/health

# 查看内存使用
jcmd <pid> GC.heap_info

# 查看线程状态
jstack <pid>
```

---

## 附录

### A. 项目相关文档
- [编码规范.md](etf-push/md/编码规范.md) - 详细的代码编写规范
- [ETF数据获取接口说明.md](etf-push/md/ETF数据获取接口说明.md) - 数据源API文档
- [异步推送企业微信群机器人消息.md](etf-push/md/异步推送企业微信群机器人消息.md) - 推送功能说明
- [ETF对应的数据表.md](etf-push/md/ETF对应的数据表.md) - 数据库表结构说明

### B. 关键配置文件
- [application.yml](etf-push/src/main/resources/application.yml) - 主配置文件
- [pom.xml](etf-push/pom.xml) - Maven依赖配置
- [init_tables.sql](etf-push/src/main/resources/sql/init_tables.sql) - 数据库初始化脚本

### C. 版本历史
- v1.0 (2026-03-08): 初始版本，包含ETF数据获取和推送功能
- [后续版本更新记录]

---

**注意**：本文档会随着项目发展而更新，请定期查看最新版本。如有问题或建议，请及时反馈。

**最后更新**：2026-03-08