# 📋 Task Manager REST API

A RESTful API built with **Kotlin + Ktor** for personal task management, featuring JWT authentication, role-based authorization, and full CRUD operations.

---

## 🚀 Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| Framework | Ktor 3.0 |
| ORM | Exposed ORM |
| Database | PostgreSQL (Docker) |
| Auth | JWT + BCrypt |
| Connection Pool | HikariCP |
| Image Storage | Cloudinary API |

---

## ✨ Features

- 🔐 **Authentication** — Register & Login with JWT token
- 👥 **Role-based Authorization** — USER and ADMIN roles
- ✅ **Task CRUD** — Create, Read, Update, Delete tasks
- 🗑️ **Soft Delete & Restore** — Tasks are not permanently deleted, can be restored
- 📄 **Pagination & Filter** — Filter tasks by `isDone` status, paginate results
- 🚦 **Rate Limiting** — 5 login attempts/min, 100 requests/min per API
- 🖼️ **Avatar Upload** — Upload profile image via Cloudinary
- 🛡️ **Password Hashing** — BCrypt for secure password storage

---

## 📁 Project Structure

```
src/main/kotlin/com/example/
├── Application.kt              # Entry point
├── plugins/
│   ├── Database.kt             # Database connection & schema setup
│   ├── Security.kt             # JWT configuration
│   ├── Serialization.kt        # JSON serialization
│   ├── Routing.kt              # Route registration
│   └── RateLimit.kt            # Rate limiting config
├── features/
│   ├── auth/
│   │   ├── AuthRoutes.kt       # POST /auth/register, /auth/login
│   │   ├── AuthService.kt      # Login/register business logic
│   │   ├── AvatarRoutes.kt     # POST /users/avatar
│   │   └── UserTable.kt        # Users DB table
│   └── task/
│       ├── TaskRoutes.kt       # CRUD /tasks endpoints
│       ├── TaskService.kt      # Task business logic
│       └── TaskTable.kt        # Tasks DB table
└── models/
    ├── User.kt                 # User data classes
    └── Task.kt                 # Task data classes
```

---

## 🔌 API Endpoints

### Auth

| Method | Endpoint | Description | Auth Required |
|---|---|---|---|
| POST | `/auth/register` | Register new account | ❌ |
| POST | `/auth/login` | Login, returns JWT token | ❌ |
| POST | `/users/avatar` | Upload avatar to Cloudinary | ✅ |

### Tasks

| Method | Endpoint | Description | Auth Required |
|---|---|---|---|
| GET | `/tasks` | Get all tasks (pagination + filter) | ✅ |
| GET | `/tasks/{id}` | Get task by ID | ✅ |
| POST | `/tasks` | Create new task | ✅ |
| PUT | `/tasks/{id}` | Update task | ✅ |
| DELETE | `/tasks/{id}` | Soft delete task | ✅ |
| POST | `/tasks/{id}/restore` | Restore deleted task | ✅ |
| GET | `/tasks/deleted` | Get all deleted tasks | ✅ |

### Admin

| Method | Endpoint | Description | Auth Required |
|---|---|---|---|
| GET | `/admin/users` | Get all users | ✅ ADMIN only |

---

## ⚙️ Getting Started

### Prerequisites

- JDK 21+
- Docker Desktop
- IntelliJ IDEA (recommended)

### 1. Clone the repository

```bash
git clone https://github.com/dothanhbao1805/task-manager-api.git
cd task-manager-api
```

### 2. Start PostgreSQL with Docker

```bash
docker run --name taskdb \
  -e POSTGRES_PASSWORD=1234 \
  -e POSTGRES_DB=taskmanager \
  -p 5431:5432 \
  -d postgres
```

### 3. Configure Database

Open `src/main/kotlin/com/example/plugins/Database.kt` and update if needed:

```kotlin
jdbcUrl = "jdbc:postgresql://localhost:5431/taskmanager"
username = "postgres"
password = "1234"
```

### 4. Run the server

```bash
./gradlew run
```

Server starts at: `http://localhost:8080`

---

## 🧪 API Usage Examples

### Register

```http
POST /auth/register
Content-Type: application/json

{
  "username": "thanhbao",
  "email": "thanhbao@example.com",
  "password": "123456"
}
```

**Response:**
```json
{
  "id": 1,
  "username": "thanhbao",
  "email": "thanhbao@example.com",
  "role": "USER"
}
```

### Login

```http
POST /auth/login
Content-Type: application/json

{
  "email": "thanhbao@example.com",
  "password": "123456"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "user": {
    "id": 1,
    "username": "thanhbao",
    "email": "thanhbao@example.com",
    "role": "USER"
  }
}
```

### Create Task

```http
POST /tasks
Authorization: Bearer <token>
Content-Type: application/json

{
  "title": "Learn Kotlin",
  "description": "Study Ktor framework"
}
```

### Get Tasks with Pagination & Filter

```http
GET /tasks?page=1&limit=10&isDone=false
Authorization: Bearer <token>
```

**Response:**
```json
{
  "page": 1,
  "limit": 10,
  "data": [
    {
      "id": 1,
      "title": "Learn Kotlin",
      "description": "Study Ktor framework",
      "isDone": false,
      "userId": 1,
      "deletedAt": null
    }
  ]
}
```

### Soft Delete & Restore

```http
# Soft delete
DELETE /tasks/1
Authorization: Bearer <token>

# Restore
POST /tasks/1/restore
Authorization: Bearer <token>
```

---

## 🔒 Authentication

All protected routes require a JWT token in the `Authorization` header:

```
Authorization: Bearer <your_token>
```

Token is obtained from the `/auth/login` endpoint.

---

## 🏗️ Key Implementation Details

### Kotlin Features Used

- **Data classes** — concise model definitions with auto-generated `equals`, `hashCode`, `toString`
- **Extension functions** — `fun ResultRow.toTask()` to map DB rows to models
- **Scope functions** — `apply { }` for HikariCP config, `let { }` for null-safe chaining
- **Elvis operator** — `?: return null` for clean null handling
- **Labeled returns** — `return@post` to return from lambda scope

### Architecture

```
Request → Netty Engine
        → Content Negotiation (JSON parse)
        → Routing (find matching route)
        → JWT Auth Middleware (validate token)
        → Route Handler (AuthRoutes / TaskRoutes)
        → Service Layer (AuthService / TaskService)
        → Exposed ORM (SQL query)
        → PostgreSQL
        → Response (JSON serialize)
```

---

## 📦 Dependencies

```toml
ktor = "3.0.1"
exposed = "0.55.0"
postgresql = "42.7.4"
hikaricp = "5.1.0"
jbcrypt = "0.4"
logback = "1.4.14"
```

---

## 👤 Author

**Đỗ Thành Bảo**
- GitHub: [@dothanhbao1805](https://github.com/dothanhbao1805)
- Email: dothanhbao42@gmail.com
