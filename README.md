# 家具销售管理系统 · Furniture Sales

Java 21 · Spring Boot 3.3.4 · Spring Security · MyBatis · Thymeleaf · MySQL · Redis

面向家具门店的销售后台。管理员可以给销售人员分配商品和订单权限，按订单号或收件信息定位订单，更新配送状态，并在看板查看订单总额。支持本机内存演示和 MySQL + Redis 两种运行方式。

![使用虚构数据的销售看板](docs/images/dashboard.png)

## 本机体验

准备 JDK 21 和 Maven 3.9。在项目根目录运行以下 PowerShell 命令。输入至少 12 位的临时演示密码，请勿复用个人密码。

```powershell
mvn -B verify
$env:FURNITURE_ADMIN_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host '设置临时演示密码' -AsSecureString)).Password
java -jar target/furniture-management-system-1.0.0.jar
```

打开 http://127.0.0.1:9090/login ，使用账号 `demo` 和刚设置的密码登录。结束后按 Ctrl+C 并关闭该终端。默认 demo 配置只使用 H2 和进程内缓存，重启后重置为虚构数据。页面部分图标和背景使用外部资源，离线时可能缺失。

1. 在看板核对 3 笔示例订单，总金额为 6,390 元，包含所有状态。
2. 在订单管理中搜索 `DEMO-002`，查看收件人、金额和配送状态。
3. 在角色管理查看销售专员的权限，与管理员可用菜单进行比较。

![按订单号和收件信息查找订单](docs/images/order.png)

## 后端实现

| 模块 | 关键实现 |
| --- | --- |
| 角色授权 | [权限加载](src/main/java/com/furniture/management/security/CustomUserDetailsService.java) 将角色与权限码转换成 Spring Security 授权信息。[访问规则](src/main/java/com/furniture/management/security/SecurityConfig.java) 将用户、角色和权限管理限制给管理员。 |
| 订单管理 | [订单 SQL](src/main/resources/mapper/OrderMapper.xml) 支持多字段模糊查询，状态更新单独执行，避免整单覆盖。 |
| 缓存 | [订单服务](src/main/java/com/furniture/management/service/impl/OrderServiceImpl.java) 缓存列表与详情，订单写操作清理订单和看板缓存。MySQL 模式下 [Redis 配置](src/main/java/com/furniture/management/config/RedisConfig.java) 设置 30 分钟过期时间。 |
| 自动测试 | [SalesTest](src/test/java/com/furniture/management/SalesTest.java) 校验登录授权、订单搜索、金额汇总及状态变更后的缓存清理。 |

## MySQL 8 与 Redis

仅使用专用空库。先建立 utf8mb4 编码的 `furniture_sales` 库，在该库中按顺序执行 [建表脚本](src/main/resources/db/schema.sql) 和 [样例数据](src/main/resources/db/sample.sql)，各一次。不要在已有业务库上运行。

在本机进程环境中设置以下变量后，重新运行同一 JAR。

| 变量 | 用途 |
| --- | --- |
| `SPRING_PROFILES_ACTIVE` | 设置为 `mysql` |
| `DB_URL` | 默认 `jdbc:mysql://127.0.0.1:3306/furniture_sales` |
| `DB_USER`、`DB_PASSWORD` | 本地测试库账号和密码 |
| `REDIS_HOST`、`REDIS_PORT`、`REDIS_DATABASE`、`REDIS_PASSWORD` | 默认 127.0.0.1、6379、0、空密码。使用独立可信实例。 |
| `FURNITURE_ADMIN_PASSWORD` | 空用户表首次启动时创建 demo 管理员，后续不会重置已有账号 |
| `PORT` | 默认 9090 |

## 使用范围

课程项目整理版，服务默认仅监听本机。请勿公开部署管理端、提交环境变量或导入真实客户资料。自动测试只覆盖演示配置，未覆盖外部 MySQL 和 Redis 服务。GitHub Pages 无法直接运行本项目的 Java 后端。
