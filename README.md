# 企业考勤审批 SaaS

企业考勤审批系统（多租户）Monorepo。

## 目录结构

- `backend/` — Spring Boot 3 后端（MyBatis-Plus 多租户 + Spring Security JWT），含 M1 鉴权、M2 组织模块
- `frontend/` — Vue 3 + Vite + Element Plus 前端（金系设计主题）

## 后端运行（需 MySQL）

详见 `backend/README.md`。

1. 建库 `attendance_saas`
2. 执行 `backend/sql/init.sql`
3. 复制 `backend/.env.example` 为 `backend/.env`，填写 `DB_PASSWORD`（真实 root 密码）
4. `cd backend && mvn spring-boot:run`（端口 8080，上下文路径 `/api`）

## 前端运行

```
cd frontend
npm install
npm run dev
```

默认端口 5173，Vite 代理将 `/api` 转发到后端 8080。
