# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview
这是一个基于Android的网易新闻客户端Demo应用，使用Java开发。项目实现了新闻列表展示、新闻详情、视频播放、用户登录等功能。应用采用了Material Design设计和沉浸式状态栏。

## Architecture
- **主界面结构**: 使用Fragment + ViewPager实现底部Tab切换（新闻、视频、电台、我的）
- **新闻展示**: 使用RecyclerView实现垂直新闻列表，支持3种类型Item（BANNER、IMAGE、TEXT）
- **网络框架**: 基于自定义的HandyVolley（基于Volley修改）进行网络请求和缓存
- **数据解析**: 使用Gson进行JSON解析，通过反射获取不同新闻分类的URL
- **滑动冲突解决**: 实现了垂直RecyclerView嵌套水平RecyclerView的滑动冲突处理

## Development Commands
```bash
# 构建项目
./gradlew build

# 清理项目
./gradlew clean

# 安装到设备
./gradlew installDebug

# 运行测试
./gradlew test
```

## Key Components
### 核心Activity
- `MainActivity.java`: 主界面，管理底部Tab切换
- `NewsDisplayActivity.java`: 新闻详情页，支持HTML内容展示
- `LoginActivity.java`: 用户登录页面
- `VideoDisplayActivity.java`: 视频播放页面

### 重要配置类
- `URLs.java`: 网络API地址配置，使用反射方式获取不同新闻分类URL
- `Global.java`: 全局配置和数据类型定义
- `RequestSingletonFactory.java`: Volley请求工厂类

### 网络架构
- 使用自定义HandyVolley框架（基于Volley）
- 支持缓存优先加载，然后异步更新最新内容
- API基础地址: `http://c.m.163.com/nc/article/`

### UI特性
- 沉浸式状态栏实现
- 复杂嵌套滑动布局（垂直RecyclerView中嵌套水平RecyclerView）
- 自定义ViewPager指示器
- 支持下拉刷新和上拉加载更多

## API Configuration
服务器地址配置在URLs.java中：
- 主服务器: `http://8.130.117.66:8888`
- 登录接口: `/admin/login/status`
- 视频列表: `/videos`  
- 文章列表: `/articles`

## Dependencies
- ViewpagerIndicator: 自定义Tab指示器库
- HandyVolley: 自定义网络请求框架 
- Gson: JSON解析
- SystemBarTint: 状态栏着色
- Lombok: 代码生成注解
- Support Library v7: Material Design组件

## 注意事项
- 项目使用较旧的Android Support Library (API 27)
- 网络请求使用HTTP协议（非HTTPS）
- 部分硬编码的服务器地址需要根据实际情况修改
- 滑动冲突处理是该项目的技术重点和难点