# 智慧停车管理与预约系统

基于 SpringBoot 2.7 + Vue 2 + ElementUI 的前后端分离项目。

## 技术栈

- **后端**: JDK 1.8, SpringBoot 2.7.18, MyBatis 2.2.2, MySQL 5.7, JWT
- **前端**: Vue 2.x, Vue Router 3.x, Vuex 3.x, ElementUI 2.x, Axios, ECharts

## 项目结构

```
parking-backend/     # 后端 SpringBoot 项目
parking-frontend/    # 前端 Vue 项目
```

## 快速开始

### 1. 数据库初始化

```bash
mysql -u root -p < parking-backend/src/main/resources/schema.sql
```

默认管理员账号：`admin` / `admin123`

修改 `parking-backend/src/main/resources/application.yml` 中的数据库连接信息。

### 2. 启动后端

```bash
cd parking-backend
mvn spring-boot:run
```

后端默认运行在 http://localhost:8080

### 3. 启动前端

```bash
cd parking-frontend
npm install
npm run serve
```

前端默认运行在 http://localhost:8081，开发环境已配置代理转发 `/api` 到后端。

## 功能说明

### 用户端
- 注册 / 登录（JWT 7天有效）
- 查看车位列表（按状态、楼层筛选）
- 在线预约车位
- 查看我的预约、取消预约
- 查看历史停车记录

### 管理员端
- 数据统计（车位利用率、收入、ECharts 图表）
- 车位管理（增删改查、状态更新）
- 用户管理（查询、禁用/启用）
- 订单管理（查询、标记已支付）
- 预约管理（查看全部、取消预约）

## 接口前缀

所有接口统一使用 `/api` 前缀，登录/注册接口为白名单无需 token。
