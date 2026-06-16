# 江西联通校园青创社渠道管理系统

大学实训项目。前后端分离架构。

## 技术栈
- 后端：Java 17 + Spring Boot 3.2 + MyBatis-Plus + MySQL 8 + Sa-Token + Hutool + EasyExcel
- 前端：Vue 3 + Element Plus + Vue Router 4 + Pinia + Axios + ECharts + Vite

## 目录结构
```
课设/
├── campus-backend/    Spring Boot 后端
└── campus-frontend/   Vue3 前端
```

## 启动步骤

### 数据库
1. 安装 MySQL 8，创建数据库：
   ```sql
   CREATE DATABASE campus_db DEFAULT CHARACTER SET utf8mb4;
   ```
2. 修改 `campus-backend/src/main/resources/application.yml` 中的数据库账号密码。
3. 首次启动会自动执行 `schema.sql`（建表）与 `data.sql`（初始化数据）。
   明文密码会在启动时由 `PasswordInitializer` 自动加密为 BCrypt。

### 后端
```bash
cd campus-backend
mvn spring-boot:run
```
访问 http://localhost:8080

### 前端
```bash
cd campus-frontend
npm install
npm run dev
```
访问 http://localhost:5173

## 初始账号（密码自动加密后登录用明文）
| 账号      | 密码          | 角色         |
|-----------|---------------|--------------|
| admin     | Admin123456   | 省分管理员   |
| city      | 123456        | 地市管理员   |
| manager   | 123456        | 校园经理     |
| president | 123456        | 社长         |
| captain1  | 123456        | 队长         |
| captain2  | 123456        | 队长         |
| member1~4 | 123456        | 队员         |

## 层级关系
省分(admin) → 地市(city) → 校园经理(manager) → 社长(president) → 队长(captain1/2) → 队员(member1~4)
