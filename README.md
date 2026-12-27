# Habib VR: centre services

Habib VR helps children with autism to practise in short virtual reality sessions. The headset and
the therapist's phone work alone, also when there is no network. The services in this folder run on
one computer in the centre. They keep the records of all therapists: the children (a code, never a
name), the sessions and what happened in each session.

**Only two business services are implemented: Child Service and Session Service.** Three
infrastructure servers support them. The Content, Suggestion, Report and Access Services are design
only. There is also no login yet, because it belongs to the Access Service.

## Architecture

```mermaid
flowchart LR
    client["Phone, browser or Postman"] --> gateway["API Gateway<br/>9091"]
    gateway -->|"/children"| child["Child Service<br/>9092"]
    gateway -->|"/sessions"| session["Session Service<br/>9093"]
    session -->|"GET /children/{id}"| child
    child --> childdb[("child_db")]
    session --> sessiondb[("session_db")]
    gateway & child & session -.->|register, find| registry["Registry Server<br/>9090"]
    gateway & child & session -.->|read settings| config["Configuration Server<br/>8888"]
```

| Project | Port | Job |
|---|---|---|
| `config-server` | 8888 | Keeps the settings of all services in one folder |
| `registry-server` | 9090 | Knows the address of every running service |
| `api-gateway` | 9091 | The one entry for all requests |
| `child-service` | 9092 | The children's records, in its own database `child_db` |
| `session-service` | 9093 | The sessions and their events, in its own database `session_db` |

The two MySQL databases have no open port. Only their own service can reach them.

Built with Java 17, Spring Boot 3.5.16, Spring Cloud 2025.0.3, Gradle 8.14.3 and MySQL 8.4.

## Build and run

Needed: a JDK 17 and Docker Desktop. Run the commands in PowerShell, in this folder.

```powershell
# 1. Build the five projects and run their tests
powershell -ExecutionPolicy Bypass -File build-all.ps1

# 2. Build the images and start everything. The command ends when all containers are healthy
docker compose up -d --build --wait

# 3. See the result
docker compose ps
```

`build-all.ps1` looks for Java in `JAVA_HOME`. Another folder can be given:
`build-all.ps1 -JavaHome "C:/path/to/jdk-17"`.

| What | Command |
|---|---|
| Stop, keep the data | `docker compose down` |
| Stop and delete all data | `docker compose down -v` |
| Read the messages of one service | `docker compose logs session-service` |
| Registered services | open http://localhost:9090 |
| Settings of one service | open http://localhost:8888/session-service/default |

The passwords in `docker-compose.yml` are demo values. For real use, write your own values in a file
`.env` before the first start: `CHILD_DB_PASSWORD`, `SESSION_DB_PASSWORD`, `DB_ROOT_PASSWORD`.

## Requests

All requests go through the gateway: `http://localhost:9091`.

| Request | Job | Success | Errors |
|---|---|---|---|
| `POST /children` | Add a child | 201 | 400 invalid field, 409 code already used |
| `GET /children` | All children | 200 | |
| `GET /children/{id}` | One child with the calculated age | 200 | 404 |
| `POST /sessions` | Start a session | 201 | 400, 422 the child does not exist, 503 the Child Service does not answer |
| `GET /sessions?childId=1` | All sessions of a child | 200 | |
| `GET /sessions/{id}` | One session together with the child | 200 | 404 |
| `POST /sessions/{id}/events` | Add an event | 201 | 400, 404, 409 the session is ended |
| `GET /sessions/{id}/events` | All events of a session | 200 | 404 |
| `PUT /sessions/{id}/end` | End the session | 200 | 400, 404, 409 already ended |

Allowed values:

- `gender`: MALE, FEMALE
- `supportLevel`: 1 to 3
- `mode`: SUPERVISED (needs a `therapistCode`), AUTOPILOT (a home session, without `therapistCode`)
- `room`: LETTERS, SHAPES_COLOURS, ATTENTION, EMOTIONS, PROBLEM_SOLVING
- `source`: THERAPIST, CHILD, ROBOT
- `type`: QUESTION_ASKED, ANSWER, ROOM_ENTERED, ROOM_FINISHED, DISTRACTORS_CHANGED.
  Only ANSWER has `correct` and `responseMs`.
- `startedAt`, `occurredAt`, `endedAt`: optional, empty means now. A record that arrives later brings
  its real time, for example a home session of the day before. A time in the future or before the
  start of the session is refused with 400.

### Example

```
POST http://localhost:9091/children

{ "code": "HB-001", "birthYear": 2018, "gender": "MALE", "supportLevel": 2, "dialect": "Palestinian" }
```

Answer: `201 Created`, with the header `Location: /children/1`. Line breaks are added here.

```json
{
  "id": 1,
  "code": "HB-001",
  "birthYear": 2018,
  "age": 8,
  "gender": "MALE",
  "supportLevel": 2,
  "dialect": "Palestinian",
  "createdAt": "2026-12-23T15:53:26"
}
```

After a session is started for this child, it can be read together with the child:

```
GET http://localhost:9091/sessions/1
```

Answer: `200 OK`

```json
{
  "session": {
    "id": 1,
    "childId": 1,
    "therapistCode": "TH-01",
    "mode": "SUPERVISED",
    "startedAt": "2026-12-23T15:53:33",
    "endedAt": null,
    "durationMinutes": null,
    "overLimit": null
  },
  "child": {
    "id": 1,
    "code": "HB-001",
    "birthYear": 2018,
    "age": 8,
    "gender": "MALE",
    "supportLevel": 2,
    "dialect": "Palestinian"
  },
  "message": null
}
```

Every error has the same body:

```json
{ "status": 404, "error": "Not Found", "message": "Child 99 was not found" }
```

## When the Child Service is down

The Session Service waits at most 1 second for the connection and 2 seconds for the answer. Then a
circuit breaker gives a fallback:

- Reading a session still works: `"child": null` and the message `Child data is not available now`.
- Starting a session is refused with 503, because the child cannot be checked.
- The gateway answers `/children` with 503.

A 404 from the Child Service only means that the child does not exist. It is not a failure.

## Change a setting without a new build

Example: the longest planned session, `habib.session.max-minutes`.

1. Change the number in `config-server/src/main/resources/config-repo/session-service.yml` and save.
2. Tell the Session Service to read its settings again:
   `curl.exe -X POST http://localhost:9093/actuator/refresh`

The next answer already uses the new number in `overLimit`. Nothing is built or restarted.

## Demo

```powershell
# Optional: start with empty databases
docker compose down -v
docker compose up -d --wait

powershell -ExecutionPolicy Bypass -File demo/demo.ps1
```

The script shows one step after another and waits for Enter. In step 9 it stops the Child Service
and in step 10 it starts it again. The same requests are in `demo/Habib.postman_collection.json`.

## Where is what

Each service has the same folders:

| Folder | Content |
|---|---|
| `controllers` | The addresses of the service, and the error answers |
| `services` | The rules |
| `repositories`, `entities` | The database tables |
| `models` | What comes in and what goes out |
| `config` | Settings and the prepared `RestTemplate` (Session Service only) |

One service reads from another in `session-service/.../services/ChildClient.java`.

## Limits of this phase

- No login and no roles. In a real centre only port 9091 may be open, and only after the Access
  Service exists.
- Deleting a child is not implemented.
- Only invented children are used in the examples.
