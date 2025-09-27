## 全栈改造计划：从命令行到现代Web社交应用

### 愿景

我们将把一个基于命令行的Java程序，改造成一个拥有**RESTful API后端**和**动态交互式前端**的全栈Web应用。用户将可以通过浏览器进行注册、登录、添加好友、发送消息等操作。

---

### 阶段零：环境与技术栈准备

**后端 (Backend)**
*   **IDE**: IntelliJ IDEA Ultimate
*   **语言/框架**: Java 17+, Spring Boot 3.x
*   **核心依赖**: Spring Web, Spring Data JPA, Spring Security, Lombok
*   **数据库**: MySQL 8.0
*   **认证**: JWT (JSON Web Token)
*   **构建工具**: Maven

**前端 (Frontend)**
*   **IDE**: Visual Studio Code (VS Code)
*- **环境**: Node.js and npm (or yarn)
- **框架**: Vue.js 3 (对新手友好，生态成熟)
- **UI库**: Element Plus (美观且功能强大的组件库)
- **HTTP客户端**: Axios (用于调用后端API)
- **路由**: Vue Router
- **状态管理**: Pinia (Vue官方推荐)

**通用工具**
*   **API测试**: Postman
*   **版本控制**: Git & GitHub

---

### **后端开发步骤 (Backend Development)**

#### 步骤 1: 项目初始化与数据库配置

1.  **创建Spring Boot项目**: 访问 [Spring Initializr](https://start.spring.io/)，添加 `Spring Web`, `Spring Data JPA`, `MySQL Driver`, `Lombok`, `Spring Security` 依赖。生成并用IDEA打开。
2.  **配置数据库**: 在 `application.properties` 中配置MySQL连接信息和JPA设置，如之前步骤所示。

#### 步骤 2: 持久层设计 (Entity & Repository)

1.  **创建实体 (Entities)**: 在 `entity` 包下，将 `Person`, `Relation`, `Tag`, `Message` 等改造成JPA实体类，使用 `@Entity`, `@Id`, `@Table` 等注解。
    *   **User.java**: 包含 `id`, `name`, `age`, `password` (加密后存储), `money`, `socialValue` 等字段。
    *   **Relation.java**: 存储用户间的好友关系，包含 `fromUser` 和 `toUser` 的外键关联。
2.  **创建仓库 (Repositories)**: 在 `repository` 包下，为每个Entity创建对应的`Repository`接口，继承 `JpaRepository`。
    *   `UserRepository.java`, `RelationRepository.java` 等。

#### 步骤 3: DTO与Mapper层设计

1.  **创建DTOs**: 在 `dto` 包下，为API的输入和输出创建专用的数据传输对象。
    *   `UserDto.java`: 用于展示用户信息（不含密码）。
    *   `RegisterDto.java`: 用于接收用户注册信息。
    *   `LoginDto.java`: 用于接收用户登录凭证。
    *   `MessageDto.java`: 用于展示消息内容。
2.  **创建Mappers**: 在 `mapper` 包下，创建转换类，负责在`Entity`和`DTO`之间进行转换。
    *   `UserMapper.java`, `MessageMapper.java` 等。

#### 步骤 4: 业务逻辑层实现 (Service)

1.  **创建Service**: 在 `service` 包下，将`MyNetwork`的核心业务逻辑拆分到不同的Service类中。
    *   **AuthService.java**: 负责注册和登录逻辑。
        *   `register(RegisterDto)`: 验证数据，加密密码，创建新用户。
        *   `login(LoginDto)`: 验证凭证，成功后生成JWT Token。
    *   **UserService.java**: 负责用户相关的业务，如查找用户、获取好友列表等。
    *   **RelationService.java**: 负责好友关系管理，如添加好友 (`addRelation`)、查询是否好友 (`queryCircle`) 等。
    *   **MessageService.java**: 负责消息收发逻辑。

#### 步骤 5: API接口层实现 (Controller)

1.  **创建Controller**: 在 `controller` 包下，创建RESTful API端点。
    *   **AuthController.java**:
        *   `POST /api/auth/register`: 接收`RegisterDto`，调用`AuthService`进行注册。
        *   `POST /api/auth/login`: 接收`LoginDto`，调用`AuthService`登录并返回JWT Token。
    *   **UserController.java**: (这些接口需要JWT认证)
        *   `GET /api/users/me`: 获取当前登录用户的信息。
        *   `GET /api/users/{id}`: 获取指定ID用户的信息。
    *   **RelationController.java**: (需要认证)
        *   `POST /api/relations`: 添加好友。
        *   `GET /api/relations/friends`: 获取好友列表。
    *   **MessageController.java**: (需要认证)
        *   `POST /api/messages`: 发送消息。
        *   `GET /api/messages/chat/{friendId}`: 获取与某个好友的聊天记录。

#### 步骤 6: 安全认证配置 (Security)

1.  **引入JWT工具类**: 创建一个 `JwtUtil.java`，封装生成和解析JWT Token的逻辑。
2.  **配置Spring Security**:
    *   创建一个 `SecurityConfig.java` 文件。
    *   配置密码加密器 (`PasswordEncoder`)。
    *   配置HTTP安全规则：允许对 `/api/auth/**` 的匿名访问，其他所有 `/api/**` 请求都需要认证。
    *   创建并注册一个JWT请求过滤器，用于在每个需要认证的请求到达Controller之前，验证其JWT Token的有效性。

---

### **前端开发步骤 (Frontend Development)**

#### 步骤 7: 项目初始化与环境搭建

1.  **安装Node.js**: 从官网下载并安装。
2.  **创建Vue项目**: 打开命令行/终端，运行以下命令：
    ```bash
    npm create vue@latest
    ```
    按照提示进行选择：
    *   `Project name`: `social-network-ui`
    *   `Add TypeScript?`: No (为了简化)
    *   `Add JSX Support?`: No
    *   `Add Vue Router for Single Page Application development?`: **Yes**
    *   `Add Pinia for state management?`: **Yes**
    *   `Add Vitest for Unit Testing?`: No
    *   `Add an End-to-End Testing Solution?`: No
    *   `Add ESLint for code quality?`: Yes
3.  **进入项目并安装依赖**:
    ```bash
    cd social-network-ui
    npm install
    ```
4.  **安装额外库**:
    ```bash
    npm install axios element-plus
    ```

#### 步骤 8: 基础配置与页面布局

1.  **配置Element Plus**: 在 `src/main.js` 中全局引入Element Plus。
2.  **配置Axios**: 创建 `src/api/request.js`，封装Axios实例，设置基础URL (`http://localhost:8080`)，并配置请求拦截器，自动在请求头中附加JWT Token。
3.  **设计页面路由**: 在 `src/router/index.js` 中规划你的页面路由。
    *   `/login`: 登录页
    *   `/register`: 注册页
    *   `/`: 主页/仪表盘 (需要登录才能访问)
    *   `/chat/:userId`: 聊天页

#### 步骤 9: 核心页面与组件开发

1.  **创建API模块**: 在 `src/api` 目录下，创建 `auth.js`, `user.js`, `message.js` 等文件，封装对后端API的调用。
    ```javascript
    // src/api/auth.js
    import request from './request';
    export const login = (data) => request.post('/api/auth/login', data);
    export const register = (data) => request.post('/api/auth/register', data);
    ```

2.  **状态管理 (Pinia)**: 创建 `src/stores/user.js`，用于全局存储用户信息和JWT Token。Token需要持久化到浏览器的`localStorage`中。
    ```javascript
    // src/stores/user.js
    import { defineStore } from 'pinia';
    export const useUserStore = defineStore('user', {
        state: () => ({
            token: localStorage.getItem('token') || '',
            userInfo: null
        }),
        actions: {
            async login(credentials) { /* ...调用API，成功后设置token和userInfo... */ },
            logout() { /* ...清除token和userInfo... */ }
        }
    });
    ```

3.  **开发页面组件**: 在 `src/views` 目录下创建页面级组件。
    *   **Login.vue**: 创建一个包含用户名、密码输入框和登录按钮的表单。点击按钮时，调用`useUserStore`中的`login` action。登录成功后，使用Vue Router跳转到主页。
    *   **Register.vue**: 类似登录页，用于用户注册。
    *   **Home.vue (主页)**:
        *   使用`Element Plus`的布局组件 (`el-container`, `el-aside`, `el-main`) 搭建页面框架。
        *   左侧边栏显示**好友列表** (调用API获取)。
        *   主内容区可以显示一些动态或欢迎信息。
    *   **Chat.vue (聊天页)**:
        *   这是一个经典的布局：顶部显示好友信息，中间是聊天记录区，底部是消息输入框。
        *   进入页面时，根据路由参数 (`:userId`) 获取与该好友的聊天记录。
        *   可以设置一个定时器（或使用WebSocket，这是高级功能）来轮询新消息。

#### 步骤 10: 路由守卫与前后端联调

1.  **设置路由守卫**: 在 `src/router/index.js` 中使用 `beforeEach` 添加一个全局导航守卫。检查用户是否已登录（即Pinia中是否存在Token），如果未登录且访问的是需要认证的页面，则强制重定向到登录页。
2.  **解决跨域问题 (CORS)**: 在后端的 `SecurityConfig.java` 或创建一个专门的 `WebConfig.java` 中，配置CORS，允许来自前端地址 (`http://localhost:5173`，Vue的默认开发端口) 的跨域请求。
3.  **联调**: 同时启动后端和前端 (`npm run dev`)，使用浏览器访问前端页面，通过开发者工具(F12)的网络(Network)标签页，观察API请求和响应是否正常，修复遇到的问题。

---

### 项目交付

最终，你将拥有两个独立的代码仓库（或一个仓库下的两个目录）：
1.  **`social-network` (后端)**: 一个可部署的Spring Boot Jar包。
2.  **`social-network-ui` (前端)**: 一个可通过 `npm run build` 命令打包成静态文件的Web应用，可以被Nginx等Web服务器部署。

这份详尽的步骤覆盖了从0到1的全过程，虽然工作量不小，但每一步都是宝贵的工程经验。完成这个项目，你将不仅仅是“会Java”，而是真正具备了开发企业级全栈应用的能力。
