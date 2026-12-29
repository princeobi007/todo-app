# Todo API

A small REST API for creating, listing, retrieving, updating, and deleting todos. Each todo has a title, optional description, creation and update timestamps, and a status (`PENDING`, `STARTED`, `COMPLETED`, `WONT_DO`, or `DELETED`). The application is built with Spring Boot and stores todos in PostgreSQL. Flyway applies the database schema migration when the app starts.

## Build and run with Docker Compose

With Docker Engine and Docker Compose available, build the application image:

```sh
docker-compose build app
```

Build and start the application and PostgreSQL together:

```sh
docker-compose up --build
```

The API is available at `http://localhost:8080`. Compose waits for PostgreSQL's health check to pass before starting the app. To run in the background, add `-d`: `docker-compose up --build -d`. Stop the containers with `Ctrl+C` in foreground mode, or run `docker-compose down`.

If host port `8080` is already in use, choose another host port with `APP_PORT`. For example:

```sh
APP_PORT=8081 docker-compose up --build
```

In that case, use `http://localhost:8081` for API requests, Swagger UI, and the health endpoint. The app still listens on port `8080` inside the container.

## Publish the image to Docker Hub

Docker Hub repository: [princewilliroegbulam/todo-app](https://hub.docker.com/repository/docker/princewilliroegbulam/todo-app/general)

After building the local image, sign in and tag it for the Docker Hub repository. Replace `tagname` with the version you want to publish, such as `1.0.0`:

```sh
docker login
docker tag todo-app:local princewilliroegbulam/todo-app:tagname
docker push princewilliroegbulam/todo-app:tagname
```

## Deploy the published Docker Hub image

To run a published image with the PostgreSQL service from `compose.yaml`, set `TODO_APP_IMAGE` to the published tag, pull it, and start the services. Replace `tagname` with the tag that was pushed:

```sh
export TODO_APP_IMAGE=princewilliroegbulam/todo-app:tagname
docker-compose pull app
docker-compose up -d postgres
docker-compose up -d --no-build app
docker-compose ps
```

The app uses the Compose service hostname `postgres` to connect to the database. The `postgres_data` volume continues to hold database contents across restarts. The published image must have been built for the machine's CPU architecture, or published as a multi-platform image.

## Container health and database status

The app container checks `http://localhost:8080/actuator/health`. Check the Compose service states with:

```sh
docker-compose ps
```

The app should show `healthy` after startup, and PostgreSQL should show `healthy` after `pg_isready` succeeds. Check the app health endpoint directly:

```sh
curl http://localhost:8080/actuator/health
```

Check PostgreSQL from inside its container:

```sh
docker-compose exec postgres pg_isready -U myuser -d mydatabase
```

To inspect startup or health check logs, run `docker-compose logs -f app postgres`.

## Container communication and data

Compose puts the app and PostgreSQL on the same private network. The app connects to the database by the Compose service name `postgres` on port `5432` (`jdbc:postgresql://postgres:5432/mydatabase`). The app is published on host port `8080`; PostgreSQL is published on host port `5432` for local database tools.

PostgreSQL stores its data in the named `postgres_data` volume mounted at `/var/lib/postgresql/data`. The data survives container restarts and `docker-compose down`. To reset the database and remove all stored todos, run:

```sh
docker-compose down -v
```

The `-v` option removes the Compose-managed database volume. The next `docker-compose up --build` starts with an empty database and Flyway recreates the schema.

## Try the Todo API

### Create a todo

`title` is required. `description` is optional. `status` defaults to `PENDING` and can be `PENDING`, `STARTED`, `COMPLETED`, `WONT_DO`, or `DELETED`.

```sh
curl -i -X POST http://localhost:8080/api/todos \
  -H 'Content-Type: application/json' \
  -d '{"title":"Try the Todo API","description":"Create a todo from curl"}'
```

The response is `201 Created`, includes a `Location` header, and returns the created todo. For example:

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "title": "Try the Todo API",
  "description": "Create a todo from curl",
  "createdAt": "2026-12-29T10:00:00Z",
  "updatedAt": "2026-12-29T10:00:00Z",
  "status": "PENDING"
}
```

Use the returned `id` in the following requests.

### List todos

```sh
curl http://localhost:8080/api/todos
```

### Get one todo

```sh
curl http://localhost:8080/api/todos/550e8400-e29b-41d4-a716-446655440000
```

### Update a todo

Updates replace the title, description, and status. The ID and timestamps are managed by the application.

```sh
curl -i -X PUT http://localhost:8080/api/todos/550e8400-e29b-41d4-a716-446655440000 \
  -H 'Content-Type: application/json' \
  -d '{"title":"Todo API tried","description":"CRUD works","status":"COMPLETED"}'
```

### Delete a todo

```sh
curl -i -X DELETE http://localhost:8080/api/todos/550e8400-e29b-41d4-a716-446655440000
```

Successful deletion returns `204 No Content`. Requests with a missing todo return `404 Not Found`. Invalid request bodies return `400 Bad Request`; for example, a blank title returns a response like:

```json
{
  "message": "Validation failed",
  "errors": {
    "title": "title is required"
  }
}
```

Interactive API documentation is available at `http://localhost:8080/swagger-ui/index.html`, and the OpenAPI document is at `http://localhost:8080/v3/api-docs`.
