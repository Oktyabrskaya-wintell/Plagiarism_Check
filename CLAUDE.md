# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目概述
轻量化校园作业溯源与智能查重管理系统 - 基于SpringBoot + Vue3的校园作业管理平台，支持文本和代码作业的智能查重与全流程溯源。

## 技术栈
- **后端**：SpringBoot 3.x, MySQL 8.x, Redis, MyBatis-Plus
- **前端**：Vue3 + Element Plus
- **算法**：SimHash/MinHash（文本查重）、ANTLR（代码解析）、轻量级区块链（溯源）
- **构建工具**：Maven, npm

## 项目结构
```
plagiarism-check-system/
├── backend/                 # SpringBoot后端
│   ├── src/main/java/       # Java源码
│   │   └── com/plagiarism/  # 主包
│   │       ├── controller/  # 控制器层
│   │       ├── service/     # 业务逻辑层
│   │       ├── dao/         # 数据访问层
│   │       ├── entity/      # 实体类
│   │       ├── utils/       # 工具类
│   │       └── config/      # 配置类
│   └── src/main/resources/  # 配置文件
├── frontend/                # Vue3前端
│   ├── src/                # 前端源码
│   │   ├── views/          # 页面组件
│   │   ├── components/     # 通用组件
│   │   ├── router/         # 路由配置
│   │   ├── store/          # 状态管理
│   │   └── api/            # API接口
│   └── public/             # 静态资源
└── docs/                   # 项目文档
```

## 开发命令
### 后端
```bash
# 启动后端服务
cd backend
mvn spring-boot:run

# 构建后端
mvn clean package

# 运行测试
mvn test

# 运行单个测试
mvn test -Dtest=ClassName#methodName
```

### 前端
```bash
# 安装依赖
cd frontend
npm install

# 启动开发服务器
npm run serve

# 构建生产版本
npm run build
```

## 核心功能模块
1. **查重服务**
   - 文本查重：SimHash + MinHash算法
   - 代码查重：ANTLR语法树解析 + 编辑距离算法

2. **溯源服务**
   - 轻量级区块链实现
   - 作业全流程记录与追溯

3. **用户管理**
   - 教师端：作业发布、查重、溯源、批改
   - 学生端：作业提交、查重结果查看

## 开发规范
- 遵循阿里巴巴Java开发规范
- 变量、方法名使用英文，注释使用中文
- 前后端分离架构，RESTful API设计
- 敏感信息使用环境变量配置

## 部署说明
- 后端：SpringBoot Jar包部署
- 前端：Nginx静态资源部署
- 数据库：MySQL 8.x
- 缓存：Redis

## 注意事项
- 算法模块需要单独测试和优化
- 区块链模块需考虑轻量化实现
- 确保作业数据的安全性和隐私保护
- 系统需适配校园小型服务器环境