# FundooNotes

A Google Keep style notes application.
The backend is built with Java 21, Spring Boot, Spring Data JPA and JWT. The frontend is built with React and Vite.

- Part 1: users, notes, labels, search and reminders
- Part 2: caching, JMS email notifications, RabbitMQ reminder events, AOP logging and Excel import with Spring Batch
- Part 3: the React frontend in `fundoo-notes-frontend`

## Branches
- main: README only
- develop: all completed steps

Part 1 (backend)
- feature/p1-uc1-project-setup: create the project, dependencies, profiles and JWT settings
- feature/p1-uc2-user-entity-repository: User entity and UserRepository
- feature/p1-uc3-user-dtos: register, login and user response DTOs with validation
- feature/p1-uc4-user-service-controller: register, login and profile with BCrypt and JWT
- feature/p1-uc5-global-exception-handling: GlobalExceptionHandler and ErrorResponse
- feature/p1-uc6-note-entity-repository: Note entity and NoteRepository
- feature/p1-uc7-note-service-controller: create, read, update and delete notes
- feature/p1-uc8-pin-archive-trash: pin, archive, trash, restore and delete forever
- feature/p1-uc9-logging: logging in services and the exception handler
- feature/p1-uc10-labels: labels and adding labels to notes
- feature/p1-uc11-search-reminders: search notes and reminders

Part 2 (backend)
- feature/p2-uc1-redis-cache: caching, email verification, forgot and reset password with OTP, logout
- feature/p2-uc2-jms-notifications: emails sent through a JMS queue
- feature/p2-uc3-rabbitmq-reminders: reminder events and the reminder scheduler
- feature/p2-uc4-aop: logging and performance aspects
- feature/p2-uc5-batch-excel-import: import notes from an Excel file with Spring Batch

Part 3 (frontend)
- feature/p3-uc1-react-setup: Vite and React project, router, API client and CORS on the backend
- feature/p3-uc2-auth-pages: register, login, forgot password, reset password and protected routes
- feature/p3-uc3-dashboard-notes: navbar, sidebar, note editor, note cards, pin, archive and trash
- feature/p3-uc4-archive-trash-pages: Archive and Trash pages
- feature/p3-uc5-labels-reminders-search: labels, reminders and search

## Backend packages
- aspect: LoggingAspect, PerformanceAspect
- batch: Excel reader and the Spring Batch import job
- cache: KeyValueStore with in-memory and Redis versions
- config: JWT, password encoder, JMS, RabbitMQ and CORS settings
- controller: UserController, NoteController, LabelController, NoteImportController
- dto, entity, repository, service, exception, util
- messaging: email and reminder events, producers and consumers
- scheduler: ReminderScheduler

## APIs
Public:
- POST /api/users/register
- POST /api/users/login (returns the token)
- GET /api/users/verify?token=...
- POST /api/users/forgot-password
- POST /api/users/reset-password

Secured (header `Authorization: Bearer <token>`):
- GET /api/users/profile, POST /api/users/logout
- POST /api/notes, GET /api/notes, GET/PUT/DELETE /api/notes/{noteId}
- GET /api/notes/archived, GET /api/notes/trash
- PATCH /api/notes/{noteId}/pin, /archive, /trash, /restore
- GET /api/notes/search?keyword=...
- GET /api/notes/reminders, PATCH and DELETE /api/notes/{noteId}/reminder
- POST and DELETE /api/notes/{noteId}/labels/{labelId}
- POST /api/labels, GET /api/labels, PUT and DELETE /api/labels/{labelId}, GET /api/labels/{labelId}/notes
- POST /api/notes/import (form field `file`, an .xlsx file), GET /api/notes/import/{jobId}

A note can be deleted forever only when it is in the trash.
The Excel file needs the columns Title, Description, Color, Reminder (`yyyy-MM-dd HH:mm`). See `samples/notes-import.xlsx`.

## Run the backend
```
mvn spring-boot:run
```
The app starts on http://localhost:8080 with the dev profile and an H2 in-memory database.
Nothing else has to be installed: the JMS broker runs inside the app, and OTPs, verification tokens and the cache are kept in memory.
The H2 console is at http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:fundoo_notes`, user `sa`).

Emails (verification link, OTP, reminders) are written to the console log unless `spring.mail.*` is set.

Profiles (combine them with a comma, e.g. `-Dspring-boot.run.profiles=dev,mysql`):
- dev: SQL logging and the H2 console (default)
- prod: less logging, H2 console off
- mysql: MySQL database, set DB_PASSWORD (and DB_URL, DB_USERNAME if needed)
- redis: Redis for the cache, OTPs and the logout blacklist (REDIS_HOST, REDIS_PORT)
- rabbitmq: RabbitMQ for reminder events (RABBITMQ_HOST, RABBITMQ_PORT, RABBITMQ_USERNAME, RABBITMQ_PASSWORD)

Other environment variables: JWT_SECRET (Base64, at least 256 bits), APP_URL, CORS_ORIGINS, REMINDER_CHECK_MS.

## Run the frontend
Start the backend first, then:
```
cd fundoo-notes-frontend
npm install
npm run dev
```
Open http://localhost:5173. To use another backend address, copy `.env.example` to `.env` and change VITE_API_URL.

## Notes
- Without the redis or rabbitmq profile the app uses the in-memory store and the embedded JMS broker, so nothing has to be installed.
- The mysql, redis and rabbitmq profiles were tested against real MySQL 8.4, Redis 7 and RabbitMQ 3 servers, alone and all together.
- With the rabbitmq profile and no RabbitMQ server, the app still starts and a warning is logged for each reminder event.

Quick way to run the servers with Docker:
```
docker run -d --name fundoo-mysql -p 3306:3306 -e MYSQL_ROOT_PASSWORD=your_password mysql:8.4
docker run -d --name fundoo-redis -p 6379:6379 redis:7-alpine
docker run -d --name fundoo-rabbit -p 5672:5672 -p 15672:15672 rabbitmq:3-management-alpine
```
- Spring Cloud and note attachments are not part of this project.
