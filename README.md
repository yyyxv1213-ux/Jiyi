# 迹忆

个人成长记录与目标管理系统 —— 记录、笔记、待办、目标倒计时，最后都落到"成长值"上。

## 目录结构

- `jiyi-server`：后端服务，Spring Boot + MyBatis-Plus + Flyway
- `jiyi-app`：前端，uniapp（Vue3 + TS），一套代码编译 H5 和微信小程序

## 本地跑起来

后端（没装 MySQL 的用 h2 内存库，重启数据会清）：

```
cd jiyi-server
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=h2
```

前端：

```
cd jiyi-app
npm install
npm.cmd run dev:h5
```

默认演示账号 `demo / demo123`。

详细说明后面再补到 docs 里。
