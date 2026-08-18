# 企业考勤审批 SaaS — 后端（M1 基础骨架）

多租户中小企业考勤/审批 SaaS。本期交付 **M1 基础骨架**：
多租户行级隔离 + JWT 无状态鉴权 + 统一返回/异常 + 前端脚手架 + 金系设计令牌 + 登录/开通页（可登录空壳）。

## 技术栈
- 后端：Spring Boot 3.2 + Spring Security + MyBatis-Plus + MySQL 8
- 前端：Vue 3 + Vite + Element Plus + Pinia + Axios（`../attendance-web`）
- 鉴权：JWT（token 携带 userId / tenantId / role）
- 多租户：`TenantLineInnerInterceptor` 自动拼接 `tenant_id`（业务零侵入）

## 目录
```
attendance-saas/        后端（单模块 Spring Boot）
├─ pom.xml
├─ sql/init.sql         建库 + 6 张表（含 tenant_id 索引）
├─ .env.example         环境变量示例
└─ src/main/java/com/example/attendancesaas/
   ├─ common/           Result / ErrorCode / BizException / 全局异常 / TenantContext / JwtUtil / 限流
   ├─ config/           MybatisPlus(多租户) / Security / JwtAuthFilter / BCrypt
   └─ auth/            开通 / 登录 / me（实体、Mapper、Service、Controller）

attendance-web/         前端（Vue 3 + Vite）
```

## 运行步骤

### 1. 建库
```bash
mysql -uroot -p < sql/init.sql
```

### 2. 配置环境变量并启动后端
```bash
# 方式一：导出环境变量（参考 .env.example）
export DB_HOST=localhost DB_PORT=3306 DB_NAME=attendance_saas DB_USER=root DB_PASSWORD=******
export JWT_SECRET=change-me-to-a-strong-random-secret-at-least-32-bytes

# 方式二：在 application.yml 直接填入默认值（仅本地）
mvn spring-boot:run        # 监听 http://localhost:8080/api
```

### 3. 启动前端
```bash
cd ../attendance-web
npm install
npm run dev                # 监听 http://localhost:5173，/api 代理到 8080
```

## 已验证接口
| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/auth/register` | 企业开通（建租户 + 管理员），返回 JWT |
| POST | `/api/auth/login` | 登录，返回 JWT |
| GET  | `/api/auth/me` | 当前用户信息（需登录） |
| POST | `/api/auth/logout` | 退出（前端清 token） |

> 多租户隔离验证：用租户 A 的 token 调其他租户数据会被 `tenant_id` 自动过滤为空。

## 校验状态
- 后端：`mvn compile` 通过（22 个源文件）
- 前端：`npm run build` 通过（dist 产出）

## 下一步（按计划 M2–M6）
- M2 组织：部门树 / 员工 / 角色 / 主管关系
- M3 考勤：打卡 / 状态判定 / 记录 / 统计
- M4 审批：发起 / 路由 / 审批 / 留痕 / 进度
- M5 聚合：工作台 / 数据看板 / 台账导出
- M6 验收：多租户·权限·性能测试 + 部署
