# To-Do App — Spring Boot + MySQL + Redis

A task management REST API with full CRUD functionality, backed by MySQL
for persistence and Redis for caching frequently-read data. Includes a
lightweight JavaScript frontend.

## Tech Stack

- **Backend:** Java 17, Spring Boot 3.2, Spring Data JPA, Spring Data Redis
- **Database:** MySQL 8
- **Cache:** Redis 7
- **Frontend:** Vanilla JavaScript, HTML, CSS (no framework — kept simple on purpose)
- **Testing:** JUnit 5, Mockito

## Project Structure

```
todo-app/
├── backend/
│   ├── src/main/java/com/sasidharan/todoapp/
│   │   ├── controller/    -> REST endpoints
│   │   ├── service/       -> business logic + caching annotations
│   │   ├── repository/    -> Spring Data JPA interfaces
│   │   ├── model/         -> Task entity, TaskStatus enum
│   │   ├── config/        -> Redis cache configuration
│   │   └── exception/     -> custom exceptions + global error handler
│   ├── src/test/          -> unit tests for service layer
│   └── pom.xml
├── frontend/
│   ├── index.html
│   ├── style.css
│   └── app.js
└── docker-compose.yml      -> spins up local MySQL + Redis
```

## Running It Locally

**1. Start MySQL and Redis** (easiest way — requires Docker):
```bash
docker compose up -d
```
If you don't want Docker, install MySQL and Redis directly and update
`application.properties` with your local connection details.

**2. Update credentials** in `backend/src/main/resources/application.properties`
if you changed the password in docker-compose.yml.

**3. Run the backend:**
```bash
cd backend
mvn spring-boot:run
```
The API will be available at `http://localhost:8080/api/tasks`.

**4. Open the frontend:**
Just open `frontend/index.html` directly in your browser (or serve it
with any static file server). It talks to the backend at localhost:8080.

**5. Run the tests:**
```bash
cd backend
mvn test
```

## IMPORTANT — Before You Push This to GitHub or Claim It in an Interview

This code was written to be a strong, correct starting point, but it has
**not been compiled or run** in the environment it was generated in (no
internet access, no Maven installed there). Standard, well-documented
Spring Boot patterns were used throughout, so it should work, but you
must:

1. Run it yourself end-to-end (steps above).
2. Fix any small issues that come up (dependency versions, local MySQL/Redis quirks).
3. Read every file until you can explain what it does without looking.

Pushing untested code and then freezing when an interviewer asks "walk
me through this" is worse than not having the project at all. Treat this
as a strong first draft that becomes truly yours once you've run it,
debugged it, and can talk through it unaided.

## How the Redis Caching Actually Works (read this before your interview)

This is the part of the project that will come up most. Know it cold.

**The problem it solves:** every time a user loads the task list, the
naive approach hits MySQL. If the list is read far more often than it's
written (true for almost any to-do app — you read the list every time
you open the page, but only write when you add/edit a task), you're
doing repeated, expensive database round-trips for data that hasn't
changed.

**The fix:** `TaskService.getAllTasks()` and `getTaskById()` are
annotated `@Cacheable`. The first call hits MySQL and Spring
automatically stores the result in Redis. Every subsequent call (within
the 10-minute TTL configured in `RedisConfig`) is served straight from
Redis — no database hit at all.

**The hard part — keeping it correct:** a cache is only useful if it
doesn't lie to the user. If someone edits a task, the cached list must
not keep showing the old version. That's why `createTask()`,
`updateTask()`, and `deleteTask()` are annotated `@CacheEvict` — every
write immediately clears the relevant cache entries, forcing the next
read back to MySQL (which repopulates the cache with fresh data).

**Why there's also a TTL (10 minutes), not just eviction:** eviction on
write is the primary defense against stale data, but it only works if
all writes go through these service methods. The TTL is a safety net —
if data were ever changed some other way (a script, a migration, direct
SQL), the cache would still self-correct within 10 minutes worst case.

**Likely interview questions and how to answer them honestly:**

- *"Have you used Redis in production?"* — "No, this was a personal
  project — I added Redis caching to an existing to-do app to learn the
  pattern. I used Spring's `@Cacheable`/`@CacheEvict` annotations rather
  than manual Redis calls, configured a 10-minute TTL as a backstop, and
  made sure every write path evicts the relevant cache entries so users
  never see stale data."
- *"What would break this caching strategy?"* — "If a write happened
  outside the service layer — direct SQL, a separate microservice
  writing to the same table — it would bypass the `@CacheEvict` and the
  cache could be stale for up to 10 minutes. In a larger system I'd
  look at event-driven invalidation (e.g., a Kafka topic announcing
  writes) instead of relying purely on TTL."
- *"Why cache the whole list under one key instead of per-task?"* — "I
  do both — individual tasks are cached by ID, and the full list is
  cached separately under its own key, because the list view and detail
  view are different access patterns. A write evicts both since
  changing one task changes what the list should show."

## What I'd Add Next (good to mention proactively — shows growth mindset)

- Pagination for the task list (currently returns everything)
- Integration tests using an embedded Redis (e.g., `it.ozimov:embedded-redis`) to verify actual cache hits/misses, not just service logic
- Dockerizing the Spring Boot app itself (not just its dependencies) — see the roadmap PDF for sequencing advice on this
- A Kafka-based notification service as a separate, second project (e.g., publish a "task due soon" event, consume it to send a reminder) — a more natural fit for Kafka than bolting it onto this CRUD app
