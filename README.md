# CallBridge Dual Mode

CallBridge is a call-orchestration system for teams that need to place scripted
phone calls from company-managed Android phones. A web dashboard creates and
tracks call records, a Spring Boot service coordinates work and pushes live
status updates, and an Android agent claims queued records, dials the receiver
over the phone's SIM, and reports the outcome back.

The Android telephony path means the system needs **no paid telephony provider
and no API key** for the core flow. Audio messages are uploaded to the backend
and played into the call by the phone itself.

---

## Table of contents

1. [Objective](#objective)
2. [Architecture](#architecture)
3. [Features](#features)
4. [Data model](#data-model)
5. [Project structure](#project-structure)
6. [Getting started](#getting-started)
7. [Configuration](#configuration)
8. [API reference](#api-reference)
9. [Testing](#testing)
10. [Deployment](#deployment)
11. [Design decisions](#design-decisions)
12. [Roadmap](#roadmap)

---

## Objective

A support team works through a queue of call records. Each record ties an
employee (who owns the conversation), a caller (the internal source of the
request), a receiver (the person to call), the issue being discussed, and the
audio message to play.

The business goal is simple: **one dashboard that shows every call, its current
state, and its history, while the actual dialing stays on controlled company
handsets.**

---

## Architecture

```
                          +---------------------------+
                          |   React dashboard         |
                          |   (CRA, pages + STOMP)    |
                          +------------+--------------+
                                       |
                   REST /api/**        |  WebSocket /ws (STOMP + SockJS)
                                       |
                          +------------v--------------+
                          |  Spring Boot 4.1.3 API    |
                          |  controllers, JPA, STOMP  |
                          +------+-------------+------+
                                 |             |
                     JPA/Hibernate         file storage
                                 |             |
                        +--------v---------+  +----v-------------+
                        | PostgreSQL local |  | uploads/          |
                        | (embedded/prod)  |  | recordings/*.mp3  |
                        +------------------+  +-------------------+
                                 ^
                                 |  poll GET /api/android/next-call
                                 |  POST /api/android/call-status
                          +------+---------------------+
                          |  Android agent             |
                          |  Retrofit, SIM dialing,    |
                          |  MediaPlayer playback      |
                          +----------------------------+
```

**Call lifecycle**

1. The dashboard creates a call record (`pending`).
2. An operator presses **Dial**. The backend checks that neither the employee
   nor the receiver already has a `dialing`/`active` call, sets the record to
   `dialing`, and broadcasts the change.
3. The record is then handled by one of two paths:
   - **Android (default)**: the phone assigned to that employee polls
     `next-call`, claims the record, and places a real SIM call.
   - **Twilio (optional)**: when `TWILIO_*` credentials are configured, the
     backend places the call directly through Twilio Programmable Voice.
4. `CallStateReceiver` observes the phone state. On `OFFHOOK` the record becomes
   `active`; in `play_audio` mode the uploaded recording starts after a short
   delay. On `IDLE` the record becomes `solved` (call connected) or `hold`
   (call never connected). With Twilio, the signed status callback performs the
   same transitions.
5. Every transition is written to `call_history` and pushed over
   `/topic/call-status`, so open dashboards update without a refresh.

---

## Features

- Create, edit, filter, search and delete call records.
- Two call modes:
  - **Speak** — the issue is read to the receiver (by the agent, or through
    text-to-speech when the Twilio provider is enabled).
  - **Play Audio** — the uploaded clip is played into the call.
- Audio library with upload, replace and delete, guarded against deletion while
  a record still references the clip.
- Android device registry with employee assignment and an active switch.
- Automatic conflict detection for busy employees and receivers.
- Full status history for every record.
- Live dashboard updates over STOMP with an 8-second polling fallback.
- Analytics page computed from the same records (no separate reporting store).
- A real local PostgreSQL server is started automatically for development, and
  a managed PostgreSQL database can be used through the `prod` profile.
- Optional provider calling through Twilio Programmable Voice using its free
  trial credit, with the Android SIM path as the default.

---

## Data model

| Entity | Purpose | Key fields |
| --- | --- | --- |
| `Employee` | Owner of the conversation | `employeeNo`, `employeeName`, `phoneNumber` |
| `Caller` | Internal source of the request | `callerId`, `callerName` |
| `Receiver` | Person the Android phone dials | `receiverId`, `receiverName`, `phoneNumber` |
| `Recording` | Uploaded audio clip | `recordingId`, `label`, `duration`, `fileUrl` |
| `CallRecord` | One unit of work | relations above, `issue`, `status`, `callMode`, `claimedDeviceToken` |
| `CallHistory` | Audit trail | `callRecord`, `oldStatus`, `newStatus`, `note`, `changedAt` |
| `AndroidDevice` | Registered handset | `deviceName`, `fcmToken`, `employee`, `active` |

Valid record statuses: `pending`, `dialing`, `active`, `hold`, `solved`,
`resolved`, `failed`.

The `fcm_token` column stores the Android `ANDROID_ID` used as the device
identity. It is unique per handset and survives app restarts.

The `provider_call_sid` column stores the provider's call identifier so signed
status callbacks can find the matching record. It is empty for Android calls.

---

## Project structure

```
.
├── callbridge-backend-dualmode/     Spring Boot REST + WebSocket API
│   ├── src/main/java/.../
│   │   ├── config/                  CORS, STOMP, WebSocket wiring
│   │   ├── controller/              REST endpoints
│   │   ├── dto/                     Request/response contracts
│   │   ├── entity/                  JPA entities
│   │   ├── repository/              Spring Data repositories
│   │   └── service/                 Status broadcasting, Twilio voice
│   ├── src/main/resources/          application.properties + prod profile
│   └── Dockerfile
├── callbridge-frontend-dualmode/    React dashboard
│   ├── src/api/                     Typed fetch wrapper for the REST API
│   ├── src/components/              Reusable UI
│   ├── src/pages/                   Dashboard, employees, devices, audio, analytics
│   ├── src/hooks/                   STOMP/WebSocket hook
│   └── Dockerfile, nginx.conf
├── CallBridgeDualMode/              Android agent (Java)
│   └── app/src/main/java/.../       Activity, receiver, API client, models
├── docker-compose.yml               PostgreSQL + backend + frontend
└── .env.example                     Documented compose variables
```

---

## Getting started

### Prerequisites

- Java 25 and the Maven wrapper (`mvnw`)
- Node.js 20+ and npm
- Android Studio with an SDK 36 platform for the Android module
- Docker (optional, for the deployment stack)

### 1. Backend

```bash
cd callbridge-backend-dualmode
./mvnw spring-boot:run
```

With no extra configuration the API starts on `http://localhost:8080`. It starts
a real local PostgreSQL server on a free port and keeps its data in `pgdata/`, so
there is no separate database install. Delete `pgdata/` to reset development
data.

### 2. Frontend

```bash
cd callbridge-frontend-dualmode
cp .env.example .env
npm install
npm start
```

The dashboard opens on `http://localhost:3000`.

### 3. Android agent

1. Open `CallBridgeDualMode/` in Android Studio.
2. Build and install the app on a phone with an active SIM.
3. Grant the phone and phone-state permissions.
4. Enter the backend URL reachable from the phone, for example
   `http://192.168.0.110:8080/api/`, plus a device name and the employee ID.
5. Press **Register**, then assign the phone to an employee on the
   **Android devices** page.

The phone polls every 5 seconds for calls belonging to its employee.

---

## Configuration

### Backend

All values have development defaults; override them with environment variables.

| Variable | Default | Purpose |
| --- | --- | --- |
| `PORT` | `8080` | HTTP port |
| `SPRING_PROFILES_ACTIVE` | *(default)* | Set to `prod` for a managed PostgreSQL database |
| `DB_MODE` | `embedded` | Set to `external` to skip the embedded server |
| `PGDATA_DIR` | `pgdata` | Data directory for the embedded server |
| `DB_URL` | *(prod only)* | JDBC URL, e.g. `jdbc:postgresql://localhost:5432/callbridge_db` |
| `DB_USERNAME` | `callbridge` (prod) | Database user |
| `DB_PASSWORD` | *(required in prod)* | Database password |
| `JPA_DDL_AUTO` | `update` / `validate` (prod) | Hibernate schema policy |
| `JPA_SHOW_SQL` | `false` | Log SQL statements |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:*,http://127.0.0.1:*` | Comma-separated origin patterns for REST and WebSocket |
| `TWILIO_ACCOUNT_SID` | empty | Enables provider calling when all three `TWILIO_*` values are set |
| `TWILIO_AUTH_TOKEN` | empty | Twilio auth token (also signs status callbacks) |
| `TWILIO_FROM_NUMBER` | empty | Twilio number in E.164 format |
| `PUBLIC_BASE_URL` | empty | Public URL Twilio can reach; required for audio, callbacks and signature checks |

> The production profile defaults to `spring.jpa.hibernate.ddl-auto=validate`.
> Create the schema with a migration tool before the first production start.
> `docker-compose.yml` sets `JPA_DDL_AUTO=update` so a first local stack boots.

### Frontend

Copy `.env.example` to `.env`.

| Variable | Default | Purpose |
| --- | --- | --- |
| `REACT_APP_API_BASE` | `http://localhost:8080/api` | REST base URL, no trailing slash |
| `REACT_APP_WS_URL` | `http://localhost:8080/ws` | SockJS endpoint for STOMP |

### Compose

Copy `.env.example` (repository root) to `.env` and set at least `DB_PASSWORD`.
Set the `TWILIO_*` and `PUBLIC_BASE_URL` values to enable provider calling.

---

## Calling provider (optional)

The default path dials from the Android phone's SIM and needs no telephony
account. To place calls from the server instead, set:

| Variable | Purpose |
| --- | --- |
| `TWILIO_ACCOUNT_SID` | Twilio account SID |
| `TWILIO_AUTH_TOKEN` | Twilio auth token; also verifies callbacks |
| `TWILIO_FROM_NUMBER` | Twilio number in E.164 format |
| `PUBLIC_BASE_URL` | Public URL Twilio can reach |

Twilio offers free trial credit rather than a permanently free calling API.
Trial accounts can only call numbers verified in the Twilio console, and calls
carry Twilio's trial message.

Spring Boot does not read `.env` automatically. For a local backend run,
export the values first (Git Bash):

```bash
export TWILIO_ACCOUNT_SID=ACxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
export TWILIO_AUTH_TOKEN=your-auth-token
export TWILIO_FROM_NUMBER=+1xxxxxxxxxx
export PUBLIC_BASE_URL=https://your-ngrok-subdomain.ngrok.app
./mvnw spring-boot:run
``` `speak` mode uses Twilio text-to-speech;
`play_audio` mode needs `PUBLIC_BASE_URL` so Twilio can download the uploaded
clip. Status callbacks need `PUBLIC_BASE_URL` too; for local development an
ngrok https URL works. Each callback must carry a valid signature.

If the three `TWILIO_*` values are absent, queued calls stay on the Android
path.

---

## API reference

Base path: `/api`. All responses are JSON unless stated otherwise.

### Call records

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/call-records?search=&status=` | List records; both filters optional |
| `POST` | `/call-records` | Create a record |
| `PUT` | `/call-records/{id}` | Update a record |
| `PUT` | `/call-records/{id}/status` | Change status with an optional note |
| `GET` | `/call-records/{id}/history` | Status history, newest first |
| `DELETE` | `/call-records/{id}` | Delete a record and its history |

### Calls

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/calls/initiate` | Dial through Twilio when configured, otherwise queue the record for Android; rejects busy employees and receivers with `409` |

Body: `{ "callRecordId": 12, "callMode": "speak" | "play_audio" }`

### Provider callbacks

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/twilio/status` | Signed Twilio status callback; updates the record to `active`, `solved`, `hold` or `failed` |

Requests without a valid `X-Twilio-Signature` are rejected with `403`.

### Reference data

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/employees` | All employees |
| `GET` | `/callers` | All callers |
| `GET` | `/receivers` | All receivers |

### Recordings

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/recordings` | All recordings |
| `POST` | `/recordings` | Create a recording (`multipart/form-data`) |
| `PUT` | `/recordings/{id}/upload` | Replace the audio file |
| `GET` | `/recordings/files/{filename}` | Stream an uploaded file |
| `DELETE` | `/recordings/{id}` | Delete; `409` while a record references it |

### Android agent

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/android/register-device` | Register or refresh a handset |
| `GET` | `/android/devices` | List registered handsets |
| `PUT` | `/android/devices/{id}` | Assign an employee or toggle active |
| `GET` | `/android/next-call?deviceToken=` | Claim the next queued call, or `204` |
| `POST` | `/android/call-status` | Report `active`, `solved`, `hold` or `failed` |

### WebSocket

- Endpoint: `/ws` (SockJS)
- Topic: `/topic/call-status`
- Message: `{ "callId": 12, "status": "active", "action": "android-status" }`

---

## Testing

```bash
# Backend unit and context tests (starts a temporary local PostgreSQL server)
cd callbridge-backend-dualmode
./mvnw test

# Frontend test runner
cd callbridge-frontend-dualmode
CI=true npm test

# Android unit tests
cd CallBridgeDualMode
./gradlew test
```

The backend context test starts the full application context, so it fails fast
when a datasource, entity or bean wiring regression is introduced. The Android
unit test covers the JSON contract shared with `/api/android/next-call`.

---

## Deployment

The compose stack runs PostgreSQL, the API and the nginx-served dashboard.

```bash
cp .env.example .env      # set DB_PASSWORD
docker compose up --build
```

- Frontend: `http://localhost:8081`
- API: `http://localhost:8080`
- PostgreSQL: internal only, persisted in the `db-data` volume
- Uploaded audio: persisted in the `uploads` volume

nginx serves the single-page app, proxies `/api/` to the backend and upgrades
`/ws/` for SockJS. Set the phone's backend URL to the host's LAN address, not
`localhost`, because the phone is a separate device.

For a managed environment, run the backend image with
`SPRING_PROFILES_ACTIVE=prod`, provide `DB_*` and `CORS_ALLOWED_ORIGINS`, and
apply schema migrations before starting.

---

## Design decisions

- **Dual dialing path.** Android remains the default so the system works with
  no telephony account or per-minute billing. Twilio is opt-in for teams that
  prefer server-side dialing and accept the trial limits.
- **Local PostgreSQL.** The embedded server gives a real PostgreSQL engine
  without asking every reviewer to install and configure one, while the `prod`
  profile still points at a database you manage.
- **Polling plus push.** The phone polls every 5 seconds because mobile
  background sockets are unreliable; the dashboard uses STOMP and only falls
  back to polling.
- **Claim tokens.** A call claimed by one device cannot be reported by another,
  which prevents two phones from updating the same record.
- **Audit trail in the database.** Status changes are appended to
  `call_history`, not overwritten, so the dashboard can explain how a record
  reached its current state.
- **No committed secrets.** Credentials and origins are environment variables;
  `.env` files stay out of version control.

---

## Roadmap

- Replace `ddl-auto` with Flyway migrations.
- Add authentication and per-role access for operators and administrators.
- Add pagination and server-side filtering for large call histories.
- Add an operator-facing retry policy for `hold` and `failed` records.
- Add structured logging and a `/actuator/health` probe for the compose stack.
