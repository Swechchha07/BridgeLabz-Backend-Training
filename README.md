# BridgeLabz-Backend-Training

This repository tracks backend training projects built as part of the BridgeLabz Java/Backend training program. It uses a **branch-per-project** structure: each feature/project lives on its own branch rather than in a folder on `main`.

## Branches

| Branch | Description |
|---|---|
| `main` | Base branch, contains only the repository title/placeholder README. |
| `greeting-servlet-application1` | A basic Greeting web app built with Java Servlets, JSP, and Spring (DI only, no database). |
| `greeting-servlet-application2` | An extended Greeting web app with user authentication, PostgreSQL persistence, and image upload support. |

To explore a specific project, check out its branch:
```bash
git clone https://github.com/Swechchha07/BridgeLabz-Backend-Training.git
cd BridgeLabz-Backend-Training
git checkout <branch-name>
```

---

## Tech Stack (common to both apps)

- **Java** (Jakarta EE / `jakarta.servlet-api`)
- **Servlets & JSP** for the web layer
- **Spring Framework** (Core, Beans, Context, AOP, Expression, Web) for dependency injection
- **Apache Tomcat** as the servlet container
- Built as a **WAR** deployable (`*_war_exploded` artifacts)

---

## `greeting-servlet-application1` — GreetingWebApp

A minimal greeting application demonstrating Servlet + Spring DI fundamentals.

**Structure**
```
GreetingWebApp/
├── src/com/greet/
│   ├── model/Greeting.java
│   ├── service/GreetingService.java
│   ├── service/GreetingServiceImpl.java
│   └── servlet/GreetingServlet.java
└── web/
    ├── WEB-INF/web.xml
    ├── WEB-INF/applicationContext.xml
    ├── index.jsp
    └── greeting.jsp
```

**How it works**
- `GreetingServlet` is mapped to `/greet`.
- `GET /greet` forwards to `index.jsp`, where the user enters their name.
- `POST /greet` reads the `userName` parameter, calls `GreetingService` (a Spring bean fetched from the `ApplicationContext`), and forwards the resulting `Greeting` object to `greeting.jsp`.
- Dependency injection is wired via `applicationContext.xml`, loaded at startup by Spring's `ContextLoaderListener`.

**Run locally**
1. Import `GreetingWebApp` as a web application module in your IDE (IntelliJ project files are included).
2. Deploy the exploded WAR artifact to a local Tomcat server.
3. Visit `http://localhost:8080/GreetingWebApp/` and submit your name to see the greeting.

---

## `greeting-servlet-application2` — GreetingServletApp

A more complete version of the greeting app with authentication, persistence, and file uploads.

**Structure**
```
GreetingServletApp/
├── schema.sql
├── src/
│   ├── db.properties
│   └── com/greet/
│       ├── filter/AuthFilter.java
│       ├── model/{Greeting,User}.java
│       ├── repository/{GreetingRepository, GreetingRepositoryImpl, UserRepository, UserRepositoryImpl}.java
│       ├── service/{GreetingService, GreetingServiceImpl, UserService, UserServiceImpl}.java
│       ├── servlet/{AuthServlet, GreetingServlet}.java
│       └── util/HashUtil.java
└── web/
    └── WEB-INF/
        ├── web.xml
        ├── applicationContext.xml
        └── views/{login, register, dashboard, greeting-form, unauthorized}.jsp
```

**Key features**
- **Authentication:** `AuthServlet` handles `/login`, `/register`, `/logout`, and `/unauthorized`. Passwords are hashed (SHA-256, via `HashUtil`) before being stored.
- **Authorization:** `AuthFilter` protects routes and enforces `ADMIN` / `USER` roles.
- **Greeting CRUD + image upload:** `GreetingServlet` handles `/greetings`, `/greetings/new`, `/greetings/edit`, and `/greetings/delete`, including multipart image uploads written to disk and referenced by path in the database.
- **Persistence:** PostgreSQL via JDBC (`postgresql` driver, repository pattern). Schema is defined in `schema.sql`:
  - `users` table — id, username, hashed password, role (`ADMIN`/`USER`), email, created_at
  - `greetings` table — id, message, image_path, created_by (FK to users), created_at
  - Seeded with a default `admin` and `user` account.

**Run locally**
1. Create a PostgreSQL database named `greeting_db` and run `schema.sql` against it.
2. Update `src/db.properties` with your local PostgreSQL credentials:
   ```
   db.driver=org.postgresql.Driver
   db.url=jdbc:postgresql://localhost:5432/greeting_db
   db.username=<your-username>
   db.password=<your-password>
   ```
3. Configure a Tomcat virtual directory pointing to the upload folder referenced in `GreetingServlet` (`UPLOAD_DIR`) so uploaded images can be served.
4. Deploy the exploded WAR artifact to Tomcat and visit the app's root context to log in, register, and manage greetings.



