# 📱 NetEase News Android Demo

<div align="center">

![App Screenshot](Screenshot/home.jpeg)

一个高仿网易新闻客户端的Android Demo应用，实现了新闻展示、视频播放、用户交互等功能

[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Android](https://img.shields.io/badge/Android-5.0+-green.svg)](https://android-arsenal.com/api?level=21)
[![Version](https://img.shields.io/badge/Version-1.0-orange.svg)](https://github.com/freedomofme/Netease)

</div>

## 🌟 特性

- 🏠 **多栏目新闻展示** - 头条、体育、娱乐、科技等多个新闻分类
- 📰 **丰富的内容格式** - 支持文本、图片、横向图片列表等多种新闻展示形式
- 🎥 **视频播放功能** - 内置视频播放器，支持在线视频播放
- 🔄 **下拉刷新 & 上拉加载** - 流畅的用户交互体验
- 📱 **沉浸式状态栏** - Material Design风格界面设计
- 🚀 **智能缓存系统** - 基于自定义Volley框架的缓存机制
- 🌐 **复杂嵌套滑动** - 完美解决垂直与水平滑动冲突
- 👤 **用户登录系统** - 完整的用户认证流程

## 📸 应用截图

<div align="center">
  <img src="Screenshot/home.jpeg" width="250" alt="主界面">
</div>

## 🛠️ 技术栈

- **开发语言**: Java
- **最低支持版本**: Android 5.0 (API 21)
- **目标版本**: Android 8.1 (API 27)
- **构建工具**: Gradle 4.2.2

### 核心依赖库

| 库名称 | 版本 | 用途 |
|--------|------|------|
| Android Support Library | 27.1.1 | UI组件支持 |
| HandyVolley | 1.0.3 | 自定义网络请求框架 |
| Gson | 2.4 | JSON数据解析 |
| SystemBarTint | 1.0.3 | 状态栏着色 |
| ViewPagerIndicator | 1.0.2 | 自定义Tab指示器 |
| Lombok | 1.18.2 | 代码生成注解 |

## 🏗️ 架构设计

### 主要组件

```
📦 netease
├── 🏛️ activity/          # 活动类
│   ├── MainActivity       # 主界面
│   ├── NewsDisplayActivity # 新闻详情
│   ├── LoginActivity      # 用户登录
│   └── VideoDisplayActivity # 视频播放
├── 🧩 fragment/           # 片段类
│   ├── FirstLayerFragment # 新闻列表页面
│   ├── MyFragment        # 个人中心
│   └── VideoLayerFragment # 视频列表
├── 🔧 adapter/            # 适配器
│   ├── NormalRecyclerViewAdapter # 新闻列表适配器
│   └── HorizontalImageRecyclerViewAdapter # 横向图片适配器
├── 🌐 network/            # 网络层
│   ├── RequestSingletonFactory # 请求工厂
│   └── MySingleton        # Volley单例
├── 📊 bean/               # 数据模型
└── ⚙️ config/             # 配置文件
    ├── URLs               # API地址配置
    └── Global             # 全局配置
```

### 核心技术实现

- **滑动冲突解决**: 实现了垂直RecyclerView嵌套水平RecyclerView的滑动冲突处理
- **自定义网络框架**: 基于Volley修改的HandyVolley，支持缓存优先加载
- **数据解析**: 使用Gson + 反射机制动态解析不同新闻分类数据
- **沉浸式设计**: SystemBarTint实现状态栏透明效果

## 🚀 快速开始

### 环境要求

- Android Studio 3.0+
- JDK 8+
- Android SDK 27+
- Gradle 4.2.2+

### 安装步骤

1. **克隆项目**
   ```bash
   git clone https://github.com/freedomofme/Netease.git
   cd Netease
   ```

2. **打开项目**
   ```bash
   # 使用Android Studio打开项目
   # File -> Open -> 选择项目目录
   ```

3. **构建项目**
   ```bash
   ./gradlew build
   ```

4. **运行应用**
   ```bash
   ./gradlew installDebug
   ```

### 配置说明

在 `config/URLs.java` 中配置服务器地址：

```java
// 主服务器地址
public static final String Service = "http://8.130.117.66:8888";

// API接口
public static final String Login = "http://8.130.117.66:8888/admin/login/status";
public static final String VieoList = "http://8.130.117.66:8888/videos";
public static final String ArticleList = "http://8.130.117.66:8888/articles";
```

## 📱 使用说明

### 主要功能

1. **新闻浏览**
   - 支持多个新闻分类（头条、体育、娱乐等）
   - 三种新闻展示格式：横幅、图片列表、纯文本
   - 点击新闻进入详情页面

2. **视频播放**
   - 在线视频流播放
   - 全屏播放支持
   - 播放控制功能

3. **用户系统**
   - 用户注册登录
   - 个人信息管理

## 🔧 开发命令

```bash
# 清理项目
./gradlew clean

# 构建Debug版本
./gradlew assembleDebug

# 构建Release版本
./gradlew assembleRelease

# 运行测试
./gradlew test

# 安装到设备
./gradlew installDebug
```

## 🤝 贡献指南

我们欢迎任何形式的贡献！请遵循以下步骤：

1. Fork 本项目
2. 创建功能分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 创建 Pull Request

### 开发规范

- 遵循Android官方开发规范
- 代码注释使用中文
- 提交信息使用中文描述
- 确保代码通过所有测试

## 📋 TODO

- [ ] 升级到AndroidX
- [ ] 支持HTTPS协议
- [ ] 添加夜间模式
- [ ] 优化缓存机制
- [ ] 增加单元测试
- [ ] 支持更多视频格式
- [ ] 添加离线阅读功能

## 🐛 已知问题

- 使用HTTP协议存在安全风险
- 部分网络接口可能不稳定
- 需要升级到现代Android技术栈

## 📄 许可证

本项目基于 MIT 许可证开源 - 查看 [LICENSE](LICENSE) 文件了解详情

**⚠️ 重要声明**: 本项目仅供学习交流使用，不得用于商业用途

## 👨‍💻 作者

**HHX** - *初始开发* - [@freedomofme](https://github.com/freedomofme)

## 🙏 致谢

- 感谢网易新闻提供的API接口
- 感谢开源社区的技术支持
- 感谢所有贡献者的辛勤付出

## 📞 联系我们

- 项目地址: [https://github.com/freedomofme/Netease](https://github.com/freedomofme/Netease)
- 问题反馈: [Issues](https://github.com/freedomofme/Netease/issues)

---

<div align="center">

如果这个项目对您有帮助，请给它一个 ⭐️ 

</div>