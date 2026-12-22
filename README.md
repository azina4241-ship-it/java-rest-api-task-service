# Java REST API Task Service

A small REST API built with Java's built-in HTTP server. It demonstrates client-server communication, HTTP methods, JSON responses and status codes without external dependencies.

## Endpoints
- `GET /api/health` — health check
- `GET /api/tasks` — list tasks
- `POST /api/tasks` — create a task
- `DELETE /api/tasks/{id}` — delete a task

## How to run
```bash
javac src/Main.java
java -cp src Main
```

## Try it
```bash
curl http://localhost:8080/api/health
curl -X POST http://localhost:8080/api/tasks -H "Content-Type: application/json" -d '{"title":"Learn REST APIs"}'
curl http://localhost:8080/api/tasks
curl -X DELETE http://localhost:8080/api/tasks/1
```

## Concepts practised
- REST API design
- HTTP GET, POST and DELETE
- JSON request and response handling
- Status codes: 200, 201, 400, 404 and 405
- Thread-safe in-memory storage with `ConcurrentHashMap`
