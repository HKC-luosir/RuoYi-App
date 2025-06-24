# 平台简介

这是一个基于 [UniApp](https://uniapp.dcloud.io/) 开发的跨平台应用项目，支持多种移动端和小程序平台。项目集成了丰富的 UI 组件和实用功能模块，旨在提供一个高效、易用、可扩展的应用开发框架。

## 技术文档

本项目使用了以下核心技术栈：

- **[Vue.js](https://vuejs.org/)**：用于构建用户界面的渐进式 JavaScript 框架。
- **[UniApp](https://uniapp.dcloud.io/)**：使用 Vue.js 开发所有前端应用的统一框架，支持编译到 iOS、Android、H5、小程序等多个平台。
- **[uni-ui](https://uniapp.dcloud.io/vue3-ui)**：DCloud 官方提供的跨端 UI 框架，项目中大量使用了 uni-ui 的组件。
- **SCSS**：CSS 扩展语言，用于更高效地编写样式。
- **模块化架构**：项目结构清晰，包含 API 层、组件层、工具类、状态管理等模块。

### 主要功能模块

- **用户系统**：包含登录、注册、个人信息管理、权限控制等功能。
- **权限管理**：通过 `plugins/auth.js` 和 `store/modules/user.js` 实现角色和权限的动态控制。
- **网络请求**：封装在 `utils/request.js` 中，支持统一的请求拦截和响应处理。
- **本地存储**：通过 `utils/storage.js` 提供统一的本地缓存管理。
- **上传功能**：封装在 `utils/upload.js` 中，支持文件上传操作。
- **表单验证**：使用 `uni-forms` 组件和 `utils/validate.js` 提供强大的表单校验能力。
- **国际化支持**：部分组件支持多语言切换，如日历、倒计时等。

### 项目结构说明

- **`api/`**：封装与后端交互的接口，如用户管理、登录、字典数据等。
- **`components/`**：存放自定义组件，如 `uni-section`。
- **`pages/`**：页面目录，包含首页、工作台、个人中心、登录注册等页面。
- **`static/`**：静态资源目录，包括图标、图片、字体文件等。
- **`store/`**：Vuex 状态管理模块，包含全局状态和用户模块。
- **`uni_modules/`**：uni-ui 组件的模块化存放目录，包含各种 UI 组件（如 badge、calendar、form、grid、popup 等）。
- **`utils/`**：工具类函数，如权限控制、请求封装、本地存储、上传等。
- **`App.vue`**：入口组件。
- **`main.js`**：入口文件，初始化 Vue 实例。
- **`manifest.json`**：应用配置文件，包含应用名称、图标、权限等信息。
- **`pages.json`**：页面路由配置和窗口样式设置。
- **`permission.js`**：路由权限控制逻辑。

## 演示图

由于当前环境限制，无法直接展示图片，但你可以参考以下路径中的静态资源查看相关 UI 效果：

- **`static/images/`**：包含 banner 图、用户头像、Tabbar 图标等。
- **`static/scss/`**：样式文件，定义了全局样式和主题变量。

你也可以运行项目后查看实际效果，项目支持 H5、小程序、iOS 和 Android 平台。

---

如需进一步了解某个模块或组件的使用方式，请参考对应组件的 `readme.md` 文件（位于 `uni_modules/` 目录下）。