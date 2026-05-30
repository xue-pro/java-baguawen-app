# ☕ Java 八股文 — 面试刷题助手

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-17-blue.svg)](https://www.oracle.com/java/)
[![JavaFX](https://img.shields.io/badge/JavaFX-21.0.2-green.svg)](https://openjfx.io/)

一款基于 JavaFX 开发的桌面面试刷题应用，内置 200 道 Java 高频面试题，支持 AI 智能问答、模拟面试、笔记答题等功能。

---

## ✨ 功能特性

### 📚 题库系统
- **200 道精选题目**，覆盖 10 大分类：

| 分类 | 题数 | 覆盖内容 |
|------|------|----------|
| Java 基础 | 20 | ==与equals、泛型、反射、Lambda、Stream 等 |
| JVM | 20 | 内存模型、GC 算法、类加载、调优、ZGC 等 |
| 并发编程 | 20 | synchronized、线程池、volatile、CAS、AQS 等 |
| 集合框架 | 20 | HashMap、ConcurrentHashMap、ArrayList 等 |
| Spring | 20 | IOC、AOP、事务、自动配置、循环依赖 等 |
| MySQL | 20 | 索引、事务、MVCC、慢查询优化、锁 等 |
| Redis | 20 | 数据类型、持久化、缓存三问、分布式锁 等 |
| 计算机网络 | 20 | TCP 三次握手、HTTPS、HTTP 版本、DNS 等 |
| 操作系统 | 20 | 进程与线程、死锁、虚拟内存、IO 多路复用 等 |
| 设计模式 | 20 | 单例、工厂、代理、策略、观察者 等 |

- 支持按**分类**、**难度**（简单/中等/困难）筛选
- 支持**关键词搜索**
- 支持**收藏**、**标记已掌握**
- 学习**进度统计**

### 🤖 AI 智能问答
- 接入**豆包大模型**（火山引擎 ARK 平台）
- 选中题目后可向 AI 提问，自动携带题目上下文
- 支持 Markdown 格式渲染回答
- API 配置保存在本地，一次设置永久使用

### 🎯 模拟面试
- 随机抽取题目进行模拟面试
- **计时器**记录面试用时
- **上下分屏**：上半题目+参考答案，下半答题笔记
- 支持上一题/下一题导航
- 面试结束显示用时统计

### ✏️ 答题笔记
- 每道题支持**独立笔记**
- 选中题目后自动显示答题区
- 笔记持久化存储，下次打开自动加载
- 模拟面试中也可随时记录

### 🔐 登录系统
- 账号密码登录（默认：`tyy` / `123456`）
- **记住密码**功能
- 微信/QQ 登录入口（预留，未来扩展）

---

## 🖼️ 界面设计

### 毛玻璃拟态风格
- 登录页和主页面均采用**毛玻璃拟态（Glassmorphism）** 设计
- 半透明白色面板 + 白色边框 + 柔和阴影
- 背景图透过面板若隐若现
- 按钮悬停带**发光阴影**效果

### 页面结构
```
┌──────────┬─────────────────────┬──────────────────────┐
│  侧边栏   │     中间内容区        │     右侧详情面板      │
│          │                     │                      │
│ 📁 分类   │  📋 题目列表          │  📝 题目内容          │
│ ⚡ 快捷   │  ───────────────     │  📖 参考答案          │
│ 📊 筛选   │  ✏️ 我的答题          │  🤖 AI 问答          │
│ 🚪 退出   │                     │                      │
└──────────┴─────────────────────┴──────────────────────┘
```

---

## 🛠️ 技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Java | 17 | 开发语言 |
| JavaFX | 21.0.2 | GUI 框架 |
| SQLite | 3.45.1.0 | 本地数据库 |
| Gson | 2.10.1 | JSON 解析 |
| Maven | 3.x | 项目构建 |
| jpackage | JDK 17 内置 | 打包为原生 exe |

### 项目架构
```
com.baguawen
├── App.java                    # 应用入口
├── controller/
│   ├── LoginController.java    # 登录控制器
│   ├── MainController.java     # 主界面控制器
│   └── InterviewController.java # 模拟面试控制器
├── dao/
│   ├── DatabaseManager.java    # 数据库管理（单例）
│   ├── CategoryDao.java        # 分类数据访问
│   ├── QuestionDao.java        # 题目数据访问
│   └── NoteDao.java            # 笔记数据访问
├── model/
│   ├── Category.java           # 分类模型
│   ├── Question.java           # 题目模型
│   └── UserProgress.java       # 学习进度模型
├── service/
│   ├── QuestionService.java    # 题目业务逻辑
│   ├── DataImportService.java  # 数据导入服务
│   └── DoubaoService.java      # 豆包 AI 服务
└── util/
    └── MarkdownUtil.java       # Markdown 渲染工具
```

---

## 🚀 快速开始

### 方式一：直接运行 exe（推荐）
1. 进入 `dist\Java八股文\` 目录
2. 双击 `Java八股文.exe` 即可运行
3. 无需安装 Java 环境（已内置 JRE）

### 方式二：从源码构建

#### 环境要求
- JDK 17+
- Maven 3.6+
- Windows 10/11

#### 构建步骤
```bash
# 1. 克隆项目
cd 八股文软件

# 2. Maven 编译打包
mvn clean package -DskipTests

# 3. 使用 jpackage 生成 exe（或直接运行 build.bat）
build.bat
```

#### 打包输出
```
dist\Java八股文\
├── Java八股文.exe      # 可执行文件
├── app\                # 应用 JAR 包
└── runtime\            # 内置 JRE
```

---

## 📁 目录结构

```
八股文软件/
├── build.bat                    # 一键打包脚本
├── pom.xml                      # Maven 配置
├── README.md                    # 项目说明
├── src/main/
│   ├── java/                    # Java 源码
│   │   ├── module-info.java     # 模块描述
│   │   └── com/baguawen/        # 业务代码
│   └── resources/
│       ├── css/                 # 样式文件
│       │   ├── login.css        # 登录页样式
│       │   └── style.css        # 主页样式
│       ├── data/
│       │   └── questions.json   # 预置题库（200 题）
│       ├── fxml/                # 界面布局
│       │   ├── LoginLayout.fxml
│       │   ├── MainLayout.fxml
│       │   └── InterviewDialog.fxml
│       └── images/              # 背景图片
│           ├── background.jpg   # 主页背景
│           └── login-bg.jpg     # 登录页背景
├── target/                      # 构建输出
└── dist/                        # 打包输出
```

---

## ⚙️ 配置说明

### 豆包 AI 配置
1. 访问 [火山引擎 ARK 平台](https://console.volcengine.com/ark)
2. 创建推理接入点，获取 API Key 和模型 ID
3. 在应用中点击 **⚙ 设置** 填入配置
4. 配置保存在 `~/.baguawen/ai-config.properties`

### 数据存储
- 数据库：`~/.baguawen/baguawen.db`（SQLite）
- 登录信息：`~/.baguawen/login.properties`
- AI 配置：`~/.baguawen/ai-config.properties`

---

## 📝 更新日志

### v1.0.0
- ✅ 200 道 Java 高频面试题（10 大分类 × 20 题）
- ✅ 毛玻璃拟态 UI 设计
- ✅ 登录页面（账号密码 + 记住密码）
- ✅ 豆包 AI 智能问答
- ✅ 模拟面试（计时 + 答题笔记）
- ✅ 答题笔记系统
- ✅ 题目收藏 / 已掌握标记
- ✅ 学习进度统计
- ✅ 按分类 / 难度 / 关键词筛选
- ✅ 打包为 Windows 原生 exe

---

## 📄 许可证

本项目仅供学习使用。

---

## 👤 作者

**tyy**

---

> 💡 **提示**：首次使用默认账号为 `tyy`，密码为 `123456`。
