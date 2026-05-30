# 轻量化校园作业溯源与智能查重管理系统

一个基于SpringBoot + Vue3的前后端分离系统，为校园提供便捷的作业查重和溯源工具。

## 功能特性

- ✅ **智能查重**：基于SimHash+MinHash的文本查重，ANTLR+编辑距离的代码查重
- ✅ **全流程溯源**：轻量级区块链记录作业全生命周期
- ✅ **用户管理**：JWT认证、角色权限、批量导入
- ✅ **作业管理**：作业发布、提交、批改、状态管理
- ✅ **查重报告**：PDF/Excel格式导出
- ✅ **安全防护**：XSS防护、SQL注入防护、数据加密

## 技术栈

### 后端
- SpringBoot 3.2.0
- MySQL 8.x
- Redis
- MyBatis-Plus
- Spring Security + JWT
- PDFBox、POI

### 前端
- Vue 3.3.4
- Element Plus
- Vue Router
- Vuex
- Axios

## 快速开始

### 环境要求
- JDK 17+
- MySQL 8.x
- Redis 6.x
- Node.js 16+
- Maven 3.6+

### 后端启动

1. 克隆项目
```bash
git clone <repository-url>
cd plagiarism-check-system
cd backend
```

2. 配置数据库
```bash
# 创建数据库
CREATE DATABASE plagiarism_check CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 复制并修改配置文件
cp src/main/resources/application.yml.example src/main/resources/application.yml
```

3. 启动后端
```bash
# 编译并运行
mvn clean package
java -jar target/plagiarism-check-backend-0.0.1-SNAPSHOT.jar
```

### 前端启动

1. 安装依赖
```bash
cd frontend
npm install
```

2. 修改配置
```bash
# 修改vue.config.js中的API代理配置
# 修改src/api/request.js中的baseURL
```

3. 启动开发服务器
```bash
npm run serve
```

访问：http://localhost:8081

## API文档

### 用户接口
- `POST /api/user/login` - 登录
- `POST /api/user/register` - 注册
- `GET /api/user/{id}` - 获取用户信息

### 作业接口
- `POST /api/assignment/create` - 创建作业
- `GET /api/assignment/{id}` - 获取作业详情
- `GET /api/assignment/user/{userId}` - 获取用户作业

### 查重接口
- `POST /api/plagiarism/text` - 文本查重
- `POST /api/plagiarism/code` - 代码查重

### 查重报告接口
- `GET /api/plagiarism-report/pdf/{id}` - 下载PDF报告
- `GET /api/plagiarism-report/excel/{id}` - 下载Excel报告

完整API文档请查看：[开发进度总结.md](docs/开发进度总结.md)

## 项目结构

```
plagiarism-check-system/
├── backend/                 # 后端代码
│   ├── src/main/java/com/plagiarism/
│   │   ├── common/          # 通用类（ApiResult、PageResult）
│   │   ├── config/          # 配置类（JWT、Security、MyBatis）
│   │   ├── controller/      # 控制器
│   │   ├── dao/             # 数据访问层
│   │   ├── entity/          # 实体类
│   │   ├── exception/       # 异常类
│   │   ├── filter/          # 过滤器（XSSFilter）
│   │   ├── service/         # 服务层
│   │   └── utils/           # 工具类（加密、查重、溯源）
│   └── src/main/resources/
├── frontend/                # 前端代码
│   ├── src/
│   │   ├── components/      # 通用组件
│   │   ├── router/          # 路由配置
│   │   ├── store/           # 状态管理
│   │   ├── utils/           # 工具类（request、Xss）
│   │   ├── views/           # 页面组件
│   │   └── styles/          # 样式文件
│   └── index.html
├── docs/                    # 文档
│   ├── 算法与溯源功能原理介绍.md
│   └── 开发进度总结.md
├── README.md
├── CLAUDE.md
└── pom.xml
```

## 核心功能说明

### 查重算法
- **文本查重**：SimHash + MinHash算法
  - SimHash：将文本映射到64位哈希值
  - MinHash：通过随机哈希函数估计文本相似度
- **代码查重**：ANTLR语法树解析 + 编辑距离算法
  - 语法树分析代码结构
  - 编辑距离计算代码相似度

### 溯源功能
- **轻量级区块链**：
  - 简化PoW挖矿机制
  - SHA-256哈希保证数据完整性
  - 记录作业全生命周期
- **数据不可篡改**：
  - 每个区块包含前一个区块的哈希
  - 修改历史数据会导致后续哈希失效

### 安全功能
- **数据加密**：AES加密敏感数据
- **XSS防护**：自动过滤危险HTML标签
- **SQL注入防护**：过滤SQL注入关键词
- **密码加密**：BCrypt加密存储

## 开发进度

### 已完成 ✅
- [x] 用户管理功能（JWT认证、角色权限、批量导入）
- [x] 作业管理功能（作业发布、提交、批改）
- [x] 查重报告功能（PDF/Excel导出）
- [x] 前端功能完善（界面优化、路由管理）
- [x] API接口完善（统一响应、异常处理）
- [x] 安全功能（加密、XSS防护、SQL注入防护）

### 待完善 🔄
- [ ] 单元测试和集成测试
- [ ] 性能优化和压力测试
- [ ] 部署配置和环境优化
- [ ] 监控和日志系统
- [ ] API文档生成

完整开发进度请查看：[docs/开发进度总结.md](docs/开发进度总结.md)

## 文档资源

- [算法与溯源功能原理介绍](docs/算法与溯源功能原理介绍.md) - 详细的技术原理说明
- [开发进度总结](docs/开发进度总结.md) - 项目开发进度和功能说明

## 开发团队

轻量化校园作业溯源与智能查重管理系统团队

## 许可证

MIT License

## 联系方式

如有问题或建议，请通过以下方式联系：
- 提交Issue
- 发送邮件

---

**最后更新**：2026年5月27日