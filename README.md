# 日程安排管理系统

## 项目概述

前后端分离的日程安排管理系统，采用深色科技风/浅色清爽风双主题设计，包含用户管理、课程表、每日任务、番茄钟专注、学习笔记、学习拓展、数据仪表盘七大功能模块。

## 功能特性

- **用户模块** — 注册、登录、个人信息修改
- **课程表管理** — 周视图展示、课程拖拽、周次切换、每周课程独立管理
- **每日任务清单** — 增删改查、状态切换、时间排序
- **番茄钟专注** — 25分钟专注倒计时、暂停/继续、自定义时长（5分钟步进滑动选择）、记录专注时长
- **学习笔记** — Markdown编辑器、图片上传、笔记分类/标签、缩略图预览
- **学习拓展** — IT学习网站导航、效率工具收藏、自定义书签管理
- **数据仪表盘** — 本周专注时长、笔记统计、课程完成率、近7天专注分布图表
- **暗黑/浅色主题** — 一键切换、平滑过渡动画、主题状态持久化、全系统适配

## 技术栈

- **后端**: Spring Boot 3.2.5 + MySQL + MyBatis-Plus + JWT + 统一返回结果
- **前端**: Vue3 + Vite + Element Plus + Axios + Pinia + Vue Router + ECharts + md-editor-v3

## 环境要求

- JDK 17+
- Node.js 18+
- MySQL 8.0+
- Maven 3.8+

## 一、数据库配置

1. 启动 MySQL 服务
2. 执行建表脚本：

```bash
mysql -u root -p < sql/schema.sql
```

3. 修改后端数据库配置（如需）：

编辑 `backend/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/schedule_db?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&useSSL=false
    username: root
    password: root    # 改为你的MySQL密码
```

## 二、后端启动

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

后端启动在 http://localhost:8088

## 三、前端启动

```bash
cd frontend
npm install
npm run dev
```

前端启动在 http://localhost:5173

## 四、访问系统

1. 打开浏览器访问 http://localhost:5173
2. 点击"立即注册"创建账号
3. 登录后即可使用所有功能

## 五、API 接口说明

### 用户模块
| 接口 | 方法 | 说明 | 需认证 |
|------|------|------|--------|
| /api/user/login | POST | 登录 | 否 |
| /api/user/register | POST | 注册 | 否 |
| /api/user/info | GET | 获取用户信息 | 是 |
| /api/user/info | PUT | 修改用户信息 | 是 |

### 课程表模块
| 接口 | 方法 | 说明 |
|------|------|------|
| /api/course/list | GET | 获取课程列表 |
| /api/course | POST | 添加课程 |
| /api/course/{id} | PUT | 更新课程 |
| /api/course/{id} | DELETE | 删除课程 |

### 每日任务模块
| 接口 | 方法 | 说明 |
|------|------|------|
| /api/task/list?date=YYYY-MM-DD | GET | 获取任务列表 |
| /api/task | POST | 添加任务 |
| /api/task/{id} | PUT | 更新任务 |
| /api/task/{id} | DELETE | 删除任务 |
| /api/task/{id}/toggle | PUT | 切换任务状态 |

### 番茄钟模块
| 接口 | 方法 | 说明 |
|------|------|------|
| /api/pomodoro | POST | 添加记录 |
| /api/pomodoro/list?date=YYYY-MM-DD | GET | 获取记录 |
| /api/pomodoro/statistics | GET | 获取统计 |

### 学习笔记模块
| 接口 | 方法 | 说明 |
|------|------|------|
| /api/note/list | GET | 获取笔记列表 |
| /api/note | POST | 添加笔记 |
| /api/note/{id} | PUT | 更新笔记 |
| /api/note/{id} | DELETE | 删除笔记 |

### 学习拓展模块
| 接口 | 方法 | 说明 |
|------|------|------|
| /api/bookmark/list | GET | 获取书签列表 |
| /api/bookmark | POST | 添加书签 |
| /api/bookmark/{id} | PUT | 更新书签 |
| /api/bookmark/{id} | DELETE | 删除书签 |

### 文件上传模块
| 接口 | 方法 | 说明 |
|------|------|------|
| /api/upload/image | POST | 上传图片 |

### 数据仪表盘模块
| 接口 | 方法 | 说明 |
|------|------|------|
| /api/dashboard/stats | GET | 获取仪表盘统计数据 |

## 六、项目结构

```
listManagement/
├── backend/                              # 后端项目
│   ├── pom.xml
│   ├── uploads/images/                   # 上传图片存储目录
│   └── src/main/
│       ├── java/com/schedule/
│       │   ├── ScheduleApplication.java
│       │   ├── common/
│       │   │   └── Result.java
│       │   ├── config/
│       │   │   ├── GlobalExceptionHandler.java
│       │   │   ├── MybatisPlusConfig.java
│       │   │   └── WebConfig.java
│       │   ├── controller/
│       │   │   ├── UserController.java
│       │   │   ├── CourseController.java
│       │   │   ├── TaskController.java
│       │   │   ├── PomodoroController.java
│       │   │   ├── NoteController.java
│       │   │   ├── WebsiteBookmarkController.java
│       │   │   ├── FileUploadController.java
│       │   │   └── DashboardController.java
│       │   ├── dto/
│       │   │   ├── LoginDTO.java
│       │   │   ├── RegisterDTO.java
│       │   │   ├── UserUpdateDTO.java
│       │   │   ├── CourseDTO.java
│       │   │   ├── TaskDTO.java
│       │   │   ├── PomodoroDTO.java
│       │   │   ├── NoteDTO.java
│       │   │   └── WebsiteBookmarkDTO.java
│       │   ├── entity/
│       │   │   ├── User.java
│       │   │   ├── Course.java
│       │   │   ├── Task.java
│       │   │   ├── PomodoroRecord.java
│       │   │   ├── Note.java
│       │   │   └── WebsiteBookmark.java
│       │   ├── interceptor/
│       │   │   └── JwtInterceptor.java
│       │   ├── mapper/
│       │   │   ├── UserMapper.java
│       │   │   ├── CourseMapper.java
│       │   │   ├── TaskMapper.java
│       │   │   ├── PomodoroRecordMapper.java
│       │   │   ├── NoteMapper.java
│       │   │   └── WebsiteBookmarkMapper.java
│       │   ├── service/
│       │   │   ├── UserService.java
│       │   │   ├── CourseService.java
│       │   │   ├── TaskService.java
│       │   │   ├── PomodoroRecordService.java
│       │   │   ├── NoteService.java
│       │   │   ├── WebsiteBookmarkService.java
│       │   │   └── impl/
│       │   │       ├── UserServiceImpl.java
│       │   │       ├── CourseServiceImpl.java
│       │   │       ├── TaskServiceImpl.java
│       │   │       ├── PomodoroRecordServiceImpl.java
│       │   │       ├── NoteServiceImpl.java
│       │   │       └── WebsiteBookmarkServiceImpl.java
│       │   └── util/
│       │       ├── JwtUtil.java
│       │       ├── PasswordUtil.java
│       │       └── MyMetaObjectHandler.java
│       └── resources/
│           └── application.yml
├── frontend/                             # 前端项目
│   ├── package.json
│   ├── vite.config.js
│   ├── index.html
│   └── src/
│       ├── main.js
│       ├── App.vue
│       ├── api/
│       │   ├── user.js
│       │   ├── course.js
│       │   ├── task.js
│       │   ├── pomodoro.js
│       │   ├── note.js
│       │   ├── website.js
│       │   └── dashboard.js
│       ├── router/
│       │   └── index.js
│       ├── store/
│       │   ├── user.js
│       │   └── theme.js
│       ├── utils/
│       │   └── request.js
│       ├── styles/
│       │   └── global.css
│       └── views/
│           ├── Login.vue
│           ├── Register.vue
│           ├── Layout.vue
│           ├── Dashboard.vue
│           ├── Course.vue
│           ├── Task.vue
│           ├── Pomodoro.vue
│           ├── Note.vue
│           ├── Learn.vue
│           └── Profile.vue
└── sql/
    └── schema.sql                        # 建表脚本
```
