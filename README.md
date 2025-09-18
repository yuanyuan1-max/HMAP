# HMap - 哈信息创客Map项目管理系统

## 项目简介

HMap（哈信息创客Map）是一个专为哈尔滨信息工程学院设计的创客项目管理系统，旨在为大学生创新创业项目提供全生命周期的管理支持。系统采用前后端分离架构，支持团队协作、项目管理、模块化开发、文档管理等功能。

## 核心功能

### 🎯 主要模块

1. **用户管理**
   - 学生注册/登录
   - 教师管理
   - 角色权限控制（学生/教师）
   - 用户资料管理

2. **团队管理**
   - 团队创建与解散
   - 成员邀请与加入
   - CEO角色管理（不可踢出，可自愿转移）
   - 团队搜索与筛选
   - 邀请码机制

3. **项目管理**
   - 项目创建与编辑
   - 比赛类型分类
   - 项目进度跟踪
   - 项目统计信息

4. **模块管理**
   - 模块化项目结构
   - 模块负责人分配
   - 模块内容编辑（支持Markdown/HTML）
   - 模块模板生成
   - 模块整合功能

5. **文档管理**
   - 文档上传与下载
   - 在线文档编辑
   - 文档版本控制
   - 文档权限管理

6. **引导性题目**
   - 题目模块管理
   - 自探索题目
   - 题目分类与搜索
   - 题目统计分析

7. **评论与反馈**
   - 项目评论系统
   - 用户反馈收集
   - 活动记录

## 技术架构

### 后端技术栈

- **框架**: Spring Boot 2.7.14
- **数据库**: MySQL 8.0
- **ORM**: Spring Data JPA + Hibernate
- **安全**: Spring Security + JWT
- **文档处理**: Apache POI (Word/Excel) + iText (PDF)
- **邮件服务**: Spring Boot Mail
- **构建工具**: Maven
- **Java版本**: JDK 8

### 前端技术栈

- **框架**: Vue 3.3.4
- **UI组件库**: Element Plus 2.3.12
- **路由**: Vue Router 4.2.4
- **状态管理**: Pinia 2.1.6
- **HTTP客户端**: Axios 1.5.0
- **构建工具**: Vite 4.4.9
- **样式**: SCSS
- **日期处理**: Day.js 1.11.9

### 数据库设计

#### 核心表结构

1. **Student** - 学生表
   - 学号、用户名、密码、真实姓名、头像等

2. **Team** - 团队表
   - 团队名称、创建者、创建时间、成员统计、邀请码等

3. **Team_Member** - 团队成员关系表
   - 学生ID、团队ID、职位角色

4. **Project** - 项目表
   - 项目名称、比赛类型、团队ID、创建者等

5. **Module** - 模块表
   - 模块名称、项目ID、负责人、内容、角色等

6. **Document** - 文档表
   - 文档名称、模块ID、文件路径、角色权限等

7. **Question** - 题目表
   - 题目内容、类型、答案、模块分类等

8. **Comment** - 评论表
   - 评论内容、项目ID、评论者、时间等

## 安装与部署

### 环境要求

- **Java**: JDK 8 或更高版本
- **Node.js**: 16.0 或更高版本
- **MySQL**: 8.0 或更高版本
- **Maven**: 3.6 或更高版本

### 后端部署

1. **克隆项目**
   ```bash
   git clone <repository-url>
   cd HMap/backend
   ```

2. **配置数据库**
   ```bash
   # 创建数据库
   mysql -u root -p < table.sql
   ```

3. **修改配置**
   ```yaml
   # backend/src/main/resources/application.yml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/HMAP?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
       username: your_username
       password: your_password
   ```

4. **启动后端**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

### 前端部署

1. **安装依赖**
   ```bash
   cd frontend
   npm install
   ```

2. **开发环境运行**
   ```bash
   npm run dev
   ```

3. **生产环境构建**
   ```bash
   npm run build
   ```

4. **预览构建结果**
   ```bash
   npm run preview
   ```

## 使用指南

### 学生端功能

1. **注册登录**
   - 使用学号注册账号
   - 设置用户名和密码
   - 完善个人信息

2. **团队管理**
   - 创建团队并成为CEO
   - 邀请其他学生加入团队
   - 管理团队成员角色
   - 设置团队搜索权限

3. **项目管理**
   - 在团队中创建项目
   - 选择比赛类型
   - 跟踪项目进度

4. **模块开发**
   - 为项目创建模块
   - 分配模块负责人
   - 编辑模块内容
   - 上传相关文档

5. **文档协作**
   - 上传项目文档
   - 在线编辑文档
   - 管理文档权限

### 教师端功能

1. **团队监督**
   - 查看所有团队信息
   - 监控项目进度
   - 提供指导建议

2. **内容审核**
   - 审核项目内容
   - 管理题目库
   - 处理用户反馈

## API接口

### 认证接口
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/register` - 用户注册
- `POST /api/auth/logout` - 用户登出

### 团队管理
- `GET /api/teams` - 获取团队列表
- `POST /api/teams` - 创建团队
- `PUT /api/teams/{id}` - 更新团队信息
- `DELETE /api/teams/{id}` - 删除团队
- `POST /api/teams/{id}/join` - 加入团队
- `POST /api/teams/{id}/leave` - 离开团队

### 项目管理
- `GET /api/projects` - 获取项目列表
- `POST /api/projects` - 创建项目
- `PUT /api/projects/{id}` - 更新项目
- `DELETE /api/projects/{id}` - 删除项目

### 模块管理
- `GET /api/modules` - 获取模块列表
- `POST /api/modules` - 创建模块
- `PUT /api/modules/{id}` - 更新模块
- `DELETE /api/modules/{id}` - 删除模块

## 项目特色

### 🔐 权限管理
- 基于角色的访问控制（RBAC）
- CEO特殊权限保护
- 模块负责人权限隔离
- 文档访问权限控制

### 📊 数据统计
- 团队规模统计
- 项目进度跟踪
- 模块完成度分析
- 用户活跃度监控

### 🔄 协作功能
- 实时团队协作
- 文档版本控制
- 评论反馈系统
- 活动记录追踪

### 🎨 用户体验
- 响应式设计
- 现代化UI界面
- 直观的操作流程
- 完善的错误处理

## 开发规范

### 代码规范
- 后端遵循Spring Boot最佳实践
- 前端遵循Vue 3 Composition API规范
- 统一的代码格式化配置
- 完善的注释文档

### 数据库规范
- 统一的命名约定
- 合理的外键约束
- 适当的索引优化
- 数据完整性保证

### API设计
- RESTful API设计原则
- 统一的响应格式
- 完善的错误处理
- 详细的接口文档

## 部署说明

### 生产环境配置

1. **数据库配置**
   - 使用生产环境MySQL实例
   - 配置数据库连接池
   - 启用慢查询日志

2. **应用配置**
   - 设置JVM参数
   - 配置日志级别
   - 启用安全配置

3. **前端配置**
   - 配置CDN加速
   - 启用Gzip压缩
   - 设置缓存策略

## 贡献指南

1. Fork 项目
2. 创建功能分支
3. 提交代码变更
4. 发起 Pull Request

## 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情

## 联系方式

- 项目维护者: 哈尔滨信息工程学院
- 邮箱: [联系邮箱]
- 项目地址: [项目仓库地址]

## 更新日志

### v1.0.4 (2024-09-16)
- 修复CEO管理权限问题
- 优化模块负责人分配逻辑
- 改进文档权限控制
- 修复团队搜索功能
- 优化前端构建配置

### v1.0.3
- 实现模块整合功能
- 添加文档在线编辑
- 优化用户界面体验

### v1.0.2
- 完善权限管理系统
- 添加引导性题目模块
- 优化数据库性能

### v1.0.1
- 基础功能实现
- 用户认证系统
- 团队项目管理

### v1.0.0
- 项目初始版本
- 核心功能开发完成
