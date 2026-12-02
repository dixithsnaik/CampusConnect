# CampusConnect — System Design Document

**Document type:** Target architecture and implementation design  
**Product:** College Placement & Alumni Networking Platform  
**Backend:** Java 21, Spring Boot, Spring Security, Spring Data JPA  
**Frontend:** React + TypeScript  
**Primary database:** PostgreSQL + Flyway  
**Messaging:** Apache Kafka (KRaft)  
**Cache / rate limiting:** Redis (introduced only where justified)  
**File storage:** Amazon S3 (local development may use MinIO)  
**Deployment learning path:** Docker Compose → Kind/Minikube → AWS (ECR/EKS/RDS; optional MSK)  
**Architecture style:** Modular monolith with asynchronous event-driven processing

> **Status and accuracy:** This is a proposed design to guide implementation, not a claim that every component already exists. Keep the feature checklist as the task tracker. Update this document when implementation decisions change. Items marked *optional/advanced* should come after the core workflow works locally.

---

## 1. Purpose and goals

CampusConnect supports multiple colleges using one platform. Students maintain profiles and apply to placement drives; placement teams manage eligibility, recruitment rounds and offers; alumni provide mentorship and placement experiences; the platform sends notifications and produces reports.

### 1.1 Engineering goals

- Deliver a working end-to-end placement workflow before adding infrastructure complexity.
- Keep a modular monolith initially; modules communicate through explicit interfaces and domain events.
- Enforce college-level data isolation and role/resource authorization on the backend.
- Preserve correctness for important writes such as applications, status transitions and offers.
- Move slow or independently retryable work (email, analytics projections) to Kafka consumers.
- Make event delivery resilient to duplicate delivery and temporary broker outages.
- Make the system testable locally with Docker Compose and reproducible in CI.
- Add measurable observability, performance tests and deployment evidence.

### 1.2 Non-goals for the first release

- Microservices split, service mesh or multi-region deployment.
- Global exactly-once side effects across PostgreSQL, Kafka and email providers.
- Real-time chat/video infrastructure.
- Machine-learning ranking or automated hiring decisions.
- Kubernetes autoscaling or managed Kafka until the simpler local deployment is stable.

## 2. Requirements

### 2.1 Core functional requirements

1. A user can register, authenticate and manage a profile.
2. A college administrator/PO can manage college structure, roles, companies and drives.
3. A drive has configurable eligibility rules, deadlines and recruitment rounds.
4. A student can view eligibility and submit at most one active application per drive (subject to the chosen policy).
5. Authorized placement staff can transition application status through valid recruitment states.
6. Students receive notifications for relevant events; notification failures do not roll back a committed application.
7. Placement analytics can be updated asynchronously from domain events.
8. Resumes and documents are stored as private objects; access is authorized and audited.
9. Every tenant-scoped read/write is restricted to the caller's college and permitted resource scope.

### 2.2 Non-functional requirements to validate

- **Correctness:** Database constraints protect uniqueness and referential integrity; state transitions are validated in services.
- **Security:** HTTPS in deployed environments, password hashing, short-lived access tokens, protected refresh flow, least privilege, secret management and audit logging.
- **Availability:** Core reads/writes should work when Kafka/email is temporarily unavailable; asynchronous work catches up after recovery.
- **Performance:** Establish a baseline before setting numeric SLOs. Measure p50/p95/p99 latency, throughput and error rate.
- **Scalability:** Stateless API instances can be replicated; Kafka consumers can scale by partition count and consumer group.
- **Maintainability:** Module boundaries, DTO contracts, migrations, tests and ADRs are required.
- **Recoverability:** Document PostgreSQL backup/restore and Kafka retry/DLQ replay procedures.

## 3. Architecture overview

### 3.1 High-level component diagram

```mermaid
flowchart TB
    U[Student / Alumni / PO / PS / APS] --> FE[React + TypeScript Web App]
    FE -->|HTTPS REST + HttpOnly cookies| API[Spring Boot API - Modular Monolith]
    API --> AUTH[Identity & Access Module]
    API --> ORG[College & Academic Module]
    API --> PROFILE[Student / Alumni Profile Module]
    API --> PLACEMENT[Company, Drive, Eligibility & Application Modules]
    API --> COMMUNITY[Community & Mentorship Modules]
    API --> NOTIFY[Notification Module]
    API --> REPORT[Analytics & Audit Module]
    AUTH --> DB[(PostgreSQL)]
    ORG --> DB
    PROFILE --> DB
    PLACEMENT --> DB
    COMMUNITY --> DB
    NOTIFY --> DB
    REPORT --> DB
    API --> S3[(Private Object Storage)]
    API --> REDIS[(Redis - optional cache / rate limits)]
    DB --> OUTBOX[Transactional Outbox Publisher]
    OUTBOX --> KAFKA[(Apache Kafka)]
    KAFKA --> N1[Notification Consumer]
    KAFKA --> N2[Analytics Projection Consumer]
    KAFKA --> N3[Other Async Consumers]
    N1 --> EMAIL[Email Provider]
    N1 --> DB
    N2 --> DB
    N3 --> DB
```

### 3.2 Deployment topology (learning target)

```mermaid
flowchart TB
    Internet --> ALB[HTTPS Load Balancer / Ingress]
    ALB --> APP1[Spring Boot Pod / Container]
    ALB --> APP2[Spring Boot Pod / Container]
    APP1 --> RDS[(Private PostgreSQL)]
    APP2 --> RDS
    APP1 --> S3[(Private S3 Bucket)]
    APP2 --> S3
    APP1 --> KAFKA[(Kafka / optional Amazon MSK)]
    APP2 --> KAFKA
    APP1 --> REDIS[(Redis / optional managed cache)]
    APP2 --> REDIS
    KAFKA --> WORKERS[Consumer Pods / Processes]
    WORKERS --> RDS
    WORKERS --> EMAIL[Email Provider]
    APP1 --> OBS[Logs / Metrics / Traces]
    APP2 --> OBS
    WORKERS --> OBS
```

**Deployment stages:**

- Stage A: one Spring Boot process + PostgreSQL + Kafka + Kafka UI + optional Redis using Docker Compose.
- Stage B: run the same containers on Kind/Minikube; practice probes, config, secrets, rollout and rollback.
- Stage C: AWS networking, ECR, EKS, RDS, S3 and monitoring. Amazon MSK is optional; local Kafka is sufficient to demonstrate Kafka fundamentals.

## 4. Modular monolith design

### 4.1 Proposed modules and ownership

| Module | Owns | Must not do |
|---|---|---|
| identity | users, credentials, sessions, roles, permissions, invitations, OTP | Decide placement eligibility |
| institution | colleges, departments, courses, batches, classes, enrollments | Own login credentials |
| profile | student profile, academics, skills, resumes, alumni profile | Change application status |
| company | company, contacts, locations | Own placement application lifecycle |
| placement-drive | drives, job roles, rounds, publishing lifecycle | Send email synchronously inside transaction |
| eligibility | rule definitions, evaluation results, reasons/history | Bypass application module's final validation |
| application | applications, status transitions, interviews, offers | Directly send external email |
| community | posts, comments, reviews, mentorship | Access other college data without policy checks |
| notification | in-app notifications, templates, delivery attempts/preferences | Own source-of-truth placement state |
| analytics | read models, aggregates, report jobs | Become source of truth for transactional data |
| audit | append-only audit records and search | Allow ordinary update/delete of audit history |

### 4.2 Package layout

```text
src/main/java/com/campusconnect/
  CampusConnectApplication.java
  shared/
    api/ error/ security/ tenant/ events/ observability/ config/
  identity/
    api/ application/ domain/ infrastructure/
  institution/
    api/ application/ domain/ infrastructure/
  profile/
  company/
  placementdrive/
  eligibility/
  application/
  community/
  mentorship/
  notification/
  analytics/
  audit/
```

Each module should expose an application-level facade/use-case interface. Other modules call that interface rather than reaching into its repositories. Avoid a giant `common` package containing business logic. Keep shared code limited to technical primitives and genuinely shared value objects.

### 4.3 Dependency rules

- `api` depends on `application`; `application` depends on `domain` and ports; `infrastructure` implements ports.
- Controllers never call repositories directly.
- Cross-module access goes through a public application service or a published domain event.
- No module may query another module's tables through ad-hoc repository access.
- Use domain events for side effects and read-model updates, not as a replacement for synchronous validation.

## 5. Multi-college tenancy and authorization

### 5.1 Tenant model

Use a shared PostgreSQL database and shared schema initially, with `college_id` on every college-owned record. Platform-wide records (for example global system configuration) must be explicitly identified as global.

- Resolve the active college from the authenticated user's membership/selection, not from an untrusted request header alone.
- Validate that the user has an active membership in that college.
- Apply tenant scope in the service/repository query for every tenant-owned resource.
- Include `college_id` in uniqueness constraints where values are tenant-specific.
- Include tenant identity in cache keys and event envelopes.
- Test cross-college IDOR attempts for every resource endpoint.

### 5.2 Authorization model

Use RBAC for broad capabilities plus resource-level checks for ownership and assignment. Example roles: STUDENT, PS, APS, PO, ALUMNI, ADMIN.

Example policy: a PS may view students in assigned class sections, not all students in the college. A PO may manage placement drives for the college. A student may view/update permitted parts of their own profile and only their own applications.

Authorization check sequence:

1. Authenticate the principal.
2. Resolve active college membership.
3. Check required permission/role.
4. Load resource with tenant scope.
5. Check resource relationship/assignment/ownership.
6. Execute operation and write an audit record for sensitive actions.

## 6. Data model (logical design)

This is a starting logical model. Confirm exact columns, cardinalities and deletion rules before writing migrations. Use UUID primary keys unless there is a documented reason not to.

```mermaid
erDiagram
    COLLEGE ||--o{ DEPARTMENT : has
    COLLEGE ||--o{ USER_COLLEGE_ROLE : grants
    USER ||--o{ USER_COLLEGE_ROLE : holds
    DEPARTMENT ||--o{ COURSE : offers
    COURSE ||--o{ BATCH : groups
    BATCH ||--o{ CLASS_SECTION : contains
    USER ||--o| STUDENT_PROFILE : has
    STUDENT_PROFILE ||--o{ ACADEMIC_RECORD : records
    STUDENT_PROFILE ||--o{ RESUME : owns
    COMPANY ||--o{ PLACEMENT_DRIVE : posts
    COLLEGE ||--o{ PLACEMENT_DRIVE : hosts
    PLACEMENT_DRIVE ||--o{ JOB_ROLE : includes
    PLACEMENT_DRIVE ||--o{ ELIGIBILITY_RULE_SET : defines
    PLACEMENT_DRIVE ||--o{ PLACEMENT_APPLICATION : receives
    STUDENT_PROFILE ||--o{ PLACEMENT_APPLICATION : submits
    PLACEMENT_APPLICATION ||--o{ APPLICATION_STATUS_HISTORY : tracks
    PLACEMENT_APPLICATION ||--o{ INTERVIEW : has
    PLACEMENT_APPLICATION ||--o| OFFER : may_receive
    PLACEMENT_APPLICATION ||--o{ OUTBOX_EVENT : emits
```

### 6.1 Core entities and constraints

| Entity/table | Important fields / constraints |
|---|---|
| `college` | `id`, name, slug, status; unique slug |
| `app_user` | `id`, normalized email, password hash, status; global or explicitly tenant-scoped email uniqueness decision |
| `user_college_role` | user, college, role, status; unique `(user_id, college_id, role)` |
| `department` | college, name, code; unique `(college_id, code)` |
| `course`, `batch`, `class_section` | parent IDs and college scope; unique natural keys within college |
| `student_profile` | user, college, enrollment number, department, batch; unique `(college_id, enrollment_number)` |
| `academic_record` | student, semester, CGPA, backlog count; validate ranges and semester uniqueness |
| `resume` | student, object key, file metadata, version, default flag; only one default resume per student (partial unique index if appropriate) |
| `company` | college scope or explicit shared-company ownership model; name, website, status |
| `placement_drive` | college, company, title, status, open/close timestamps, published timestamp, version |
| `job_role` | drive, title, description, compensation, location, work mode |
| `eligibility_rule_set` | drive, version, JSON/normalized rule representation, active flag |
| `eligibility_result` | student, drive, rule version, eligible flag, reasons, evaluated timestamp |
| `placement_application` | college, drive, student, selected resume, status, submitted timestamp, version; unique `(drive_id, student_id)` if reapplication is not allowed |
| `application_status_history` | application, from/to status, actor, reason, timestamp; append-only |
| `interview` | application, round, scheduled time, result, notes; tenant scoped through application |
| `offer` | application, compensation details, status, issued/response timestamps |
| `notification` | recipient, type, title/body, read timestamp, source event ID |
| `notification_delivery` | notification, channel, attempt count, status, provider response metadata |
| `outbox_event` | event ID, aggregate type/ID, event type/version, payload, created/published timestamps, attempts |
| `processed_event` | consumer name + event ID unique; deduplication/inbox record |
| `audit_log` | actor, tenant, action, resource type/id, timestamp, correlation ID, safe metadata |

### 6.2 Database design rules

- Store money using `NUMERIC`, never floating-point types.
- Store timestamps as `TIMESTAMPTZ` and use UTC in persistence; format for the user's locale at the API/UI boundary.
- Add foreign keys, `NOT NULL`, `CHECK` and unique constraints for invariants that must survive concurrent requests.
- Use Flyway migrations; never rely on Hibernate auto-DDL in deployed environments.
- Prefer soft deactivation for reference entities where historical records must remain meaningful; define hard-delete rules for personal data separately.
- Index based on query patterns. Candidate indexes: `(college_id, status)` for drives; `(college_id, drive_id, status)` for application lists; `(college_id, student_id, created_at)` for student history; `(status, created_at)` for outbox polling. Validate with `EXPLAIN ANALYZE`.

## 7. API design

Prefix endpoints with `/api/v1`. Use DTOs, validation, consistent error envelopes and pagination. Do not expose JPA entities.

### 7.1 API conventions

- `GET` reads; `POST` creates/actions; `PATCH` partial updates; `DELETE` only where deletion semantics are defined.
- Use `201 Created` with `Location` for resource creation; `202 Accepted` for genuinely asynchronous requests; `204 No Content` where no body is needed.
- Use `application/problem+json` or a documented consistent error response.
- Use `page`, `size`, `sort` for pagination; enforce a maximum page size.
- Use an `Idempotency-Key` for retryable client commands such as application submission if appropriate; back it with server-side uniqueness/expiry.
- Use optimistic concurrency (`version` / `ETag` / `If-Match`) for sensitive updates where lost updates matter.

### 7.2 Suggested endpoint inventory

| Area | Endpoint examples |
|---|---|
| Auth | `POST /auth/register`, `/auth/login`, `/auth/refresh`, `/auth/logout`, `/auth/forgot-password`, `/auth/reset-password` |
| College | `GET/POST /colleges`, `GET/POST /colleges/{collegeId}/departments`, `/batches`, `/classes` |
| Student | `GET/PATCH /students/me`, `GET /students/{id}`, `/students/me/resumes` |
| Company | `GET/POST /companies`, `GET/PATCH /companies/{id}` |
| Drives | `GET/POST /drives`, `GET/PATCH /drives/{id}`, `POST /drives/{id}/publish`, `/close` |
| Eligibility | `PUT /drives/{id}/eligibility-rules`, `GET /drives/{id}/eligibility/me`, `POST /drives/{id}/eligibility/recalculate` |
| Applications | `POST /drives/{id}/applications`, `GET /applications/me`, `GET /drives/{id}/applications`, `POST /applications/{id}/transitions` |
| Interviews/offers | `POST /applications/{id}/interviews`, `POST /applications/{id}/offers`, `POST /offers/{id}/response` |
| Notifications | `GET /notifications`, `PATCH /notifications/{id}/read`, `PATCH /notification-preferences` |
| Audit/reports | `GET /audit-events`, `GET /reports/placements`, `POST /reports/exports` |

These are proposed endpoint names, not an instruction to implement all routes at once. Finalize request/response examples in OpenAPI as each module is built.

## 8. Critical business workflows

### 8.1 Publish a placement drive

1. PO creates a draft drive and job roles.
2. PO defines eligibility rules, deadlines and recruitment rounds.
3. API validates ownership, required fields, dates and rule configuration.
4. In one PostgreSQL transaction, update drive status to `PUBLISHED`, record actor/audit history and insert `PlacementDrivePublished` into `outbox_event`.
5. Outbox publisher sends the event to Kafka.
6. Notification consumer finds relevant recipients and creates notification/delivery records.
7. Email delivery runs with bounded retries; failures are visible and retryable.

```mermaid
sequenceDiagram
    actor PO
    participant API as Spring Boot API
    participant DB as PostgreSQL
    participant OB as Outbox Publisher
    participant K as Kafka
    participant NC as Notification Consumer
    participant Mail as Email Provider
    PO->>API: Publish drive
    API->>DB: Validate + update drive + insert outbox row
    DB-->>API: Commit
    API-->>PO: 200/204 Published
    OB->>DB: Read unpublished outbox rows
    OB->>K: Publish PlacementDrivePublished
    K-->>OB: Acknowledge
    OB->>DB: Mark row published
    K->>NC: Consume event
    NC->>DB: Deduplicate + create notification/delivery
    NC->>Mail: Send email
    Mail-->>NC: Delivery result
    NC->>DB: Record sent/failed result
```

### 8.2 Student applies to a drive

1. Student requests eligibility; API evaluates current profile against the active rule version (or reads a still-valid stored result).
2. Student submits application with a selected resume.
3. Application service revalidates drive status/deadline, tenant membership, eligibility, resume ownership and duplicate policy inside the write path.
4. PostgreSQL unique constraint prevents duplicate application races.
5. In one transaction, create application, status-history row and `ApplicationSubmitted` outbox event.
6. Return application confirmation after commit; Kafka handles notifications and analytics asynchronously.

```mermaid
sequenceDiagram
    actor Student
    participant API as Application API
    participant Elig as Eligibility Service
    participant DB as PostgreSQL
    participant OB as Outbox Publisher
    participant K as Kafka
    participant C as Notification / Analytics Consumers
    Student->>API: Submit application(drive, resume)
    API->>Elig: Evaluate current eligibility
    Elig-->>API: Eligible + rule version
    API->>DB: Begin transaction
    API->>DB: Validate drive/deadline/resume/tenant
    API->>DB: Insert application + history + outbox event
    DB-->>API: Commit (unique constraint protects duplicates)
    API-->>Student: Application confirmation
    OB->>K: Publish ApplicationSubmitted
    K->>C: Consume event
    C->>DB: Deduplicate and update notification/read model
```

### 8.3 Application status transition

Use an explicit state machine; do not allow arbitrary status assignment. Example initial lifecycle:

`SUBMITTED → UNDER_REVIEW → SHORTLISTED → INTERVIEW_IN_PROGRESS → SELECTED → OFFERED → ACCEPTED`

Alternative terminal paths: `REJECTED`, `WITHDRAWN`, `OFFER_DECLINED`. Define permitted transitions and who may execute each one. Store every transition in `application_status_history`; update current status and insert outbox event in the same transaction. Use optimistic locking to prevent two placement officers overwriting each other.

### 8.4 Notification delivery

- Consumers create an in-app notification before attempting external delivery.
- Track each channel separately (in-app/email) in `notification_delivery`.
- Use a unique source event/recipient/channel key to prevent duplicates.
- Retry transient provider/network errors with a bounded policy; do not retry permanent invalid-address/template errors indefinitely.
- Store provider message IDs and safe error codes, not secrets or full sensitive payloads.
- A notification failure never rolls back the original placement operation.

## 9. Kafka event-driven design

### 9.1 Why Kafka is used here

Kafka decouples committed placement actions from downstream notifications and analytics. It provides durable event streams, consumer groups and replay capability. It is not needed for every synchronous API call: eligibility validation and application persistence remain synchronous because the user needs an immediate, authoritative result.

### 9.2 Topic plan (initial local/demo design)

| Topic | Key | Example event types | Consumers |
|---|---|---|---|
| `cc.placement-drive.events.v1` | drive ID | DrivePublished, DriveClosed, DriveCancelled | notification, analytics |
| `cc.application.events.v1` | application ID | ApplicationSubmitted, StatusChanged, Withdrawn | notification, analytics |
| `cc.interview.events.v1` | application ID | InterviewScheduled, InterviewRescheduled, InterviewResultRecorded | notification, analytics |
| `cc.offer.events.v1` | application ID | OfferGenerated, OfferAccepted, OfferDeclined | notification, analytics |
| `cc.identity.events.v1` | user ID | UserRegistered, UserVerified | onboarding notification |
| `cc.notification.delivery.v1` | notification ID | DeliveryRequested, DeliverySucceeded, DeliveryFailed | delivery worker / audit |
| `cc.*.retry.v1` / `cc.*.dlq.v1` | original key | failed event envelope | retry/replay tooling |

Start with a small partition count (for example 3 for local practice) and replication factor 1 locally. Do not copy local settings into production. Production partition/replication/retention decisions require expected throughput, availability requirements and broker topology.

### 9.3 Event envelope

```json
{
  "eventId": "uuid",
  "eventType": "ApplicationSubmitted",
  "eventVersion": 1,
  "occurredAt": "2026-12-02T10:15:30Z",
  "producer": "campusconnect.application",
  "collegeId": "uuid",
  "aggregateType": "PlacementApplication",
  "aggregateId": "uuid",
  "correlationId": "uuid",
  "payload": {
    "applicationId": "uuid",
    "driveId": "uuid",
    "studentId": "uuid",
    "submittedAt": "2026-12-02T10:15:30Z"
  }
}
```

Never include passwords, access/refresh tokens, OTPs, private resume content or unnecessary personal data. Keep schemas versioned and compatible. A consumer should safely ignore or quarantine an unsupported version rather than corrupt state.

### 9.4 Producer configuration principles

- Use `spring-kafka` and JSON serialization for the first implementation.
- Set producer `acks=all`, enable idempotent producer behavior and configure bounded retries/delivery timeout deliberately.
- Use event ID as stable identity; use aggregate ID as key when per-aggregate ordering matters.
- Publish from the outbox publisher, not directly from a controller before database commit.
- Log event ID, topic, key, partition/offset when available and correlation ID; avoid logging private payloads.

### 9.5 Outbox pattern

The business row and outbox row are committed in the same PostgreSQL transaction. A separate publisher polls pending rows in batches, publishes to Kafka and marks rows as published after broker acknowledgement. If the publisher crashes after Kafka accepts the message but before the DB update, the event may be sent again. Therefore consumers must be idempotent. This is at-least-once delivery, not global exactly-once processing.

### 9.6 Consumer idempotency and failure policy

- Each consumer group has a `processed_event`/inbox record with unique `(consumer_name, event_id)`.
- In one database transaction: claim/deduplicate event, apply local DB side effect, record processed status.
- For external email side effects, use a unique delivery record and provider idempotency key if supported; otherwise acknowledge the unavoidable uncertainty around timeout-after-send.
- Retry transient errors with bounded exponential backoff and jitter.
- Send exhausted/permanent failures to a DLQ with original topic, partition, offset, event ID, exception category and timestamp.
- Provide an audited, admin-only replay command. Replay must preserve event ID or use a replay identifier while retaining deduplication semantics intentionally.
- Never block a partition forever on one poison message.

### 9.7 Consumer groups and ordering

- Independent workflows (notification and analytics) use separate consumer groups so each receives every event.
- Within a group, partitions are assigned among instances; adding instances beyond partition count does not increase parallelism for that topic.
- Ordering is only guaranteed within a partition. Use a stable aggregate key where order matters.
- Track consumer lag, rebalance events, processing duration, retry count and DLQ count.

## 10. Redis design (optional)

Do not add Redis before profiling. Initial candidates:

- Cache published drive summaries or read-heavy reference data with short TTL.
- Use cache-aside: read cache → on miss read PostgreSQL → populate cache.
- Invalidate/update cache after the authoritative DB transaction commits (or consume an event).
- Include `collegeId` in every tenant-scoped cache key.
- Use Redis-backed rate limiting only when multiple API instances need a shared limit.
- Set connection/read timeouts and define behavior when Redis is unavailable (fall back to PostgreSQL for non-critical cache use).
- Never cache authorization decisions for long periods without a clear invalidation strategy.

## 11. File upload and S3 design

- Store file bytes in a private S3 bucket; store object key, owner, college, size, MIME type, checksum and lifecycle status in PostgreSQL.
- Validate declared content type and inspect file signature; enforce size limits and allowlisted formats.
- Use randomized object keys; do not use user-supplied filenames as storage paths.
- For uploads, create a pending DB record, upload object, then mark it active; run cleanup for abandoned pending uploads. For stronger consistency, document the compensating-delete path if DB finalization fails.
- For downloads, authorize the caller before returning a short-lived pre-signed URL or proxying the download.
- Block public access, encrypt at rest, use least-privilege IAM and log access events without logging document contents.
- Define retention/deletion policy for resumes and user account removal.

## 12. Security design

- Passwords: adaptive password hashing (BCrypt/Argon2 via supported Spring Security encoder); never reversible encryption.
- Tokens: HttpOnly, Secure in deployed HTTPS, appropriate SameSite cookies; validate issuer/audience/expiry; protect refresh endpoint against CSRF according to cookie strategy; revoke/rotate refresh tokens if that is the chosen design and actually implemented.
- CORS: explicit frontend origins; never wildcard credentials.
- Authorization: method/service-level and resource-level checks; do not rely on hidden UI controls.
- Tenant isolation: test every query path and background consumer for college scope.
- Input safety: Bean Validation, output encoding, safe file handling, parameterized queries.
- Secrets: environment/secret manager; never commit `.env`, keys, certificates or Terraform state.
- Kafka: TLS/authentication and least-privilege topic ACLs in remote environments.
- Audit: actor, tenant, action, resource, time and correlation ID; redact credentials and sensitive student data.
- Abuse controls: login/OTP rate limits, OTP expiry/attempt limits, password reset token single-use and expiry.
- Dependencies/images: automated vulnerability scanning and timely patching.

## 13. Observability and operations

### 13.1 Logs

Structured JSON logs with timestamp, level, service, environment, trace/correlation ID, user ID (non-sensitive internal ID), college ID, route/operation and error category. Never log passwords, tokens, OTPs, resume contents or full sensitive request bodies.

### 13.2 Metrics

- API request count, latency histogram, error rate and active requests.
- JVM heap, GC, thread pools and process health.
- Hikari connection-pool active/idle/pending connections.
- PostgreSQL slow queries and connection saturation.
- Kafka producer failures, consumer processing duration, records consumed, lag, retry and DLQ counts.
- Email delivery success/failure and retry count.
- Redis hit/miss ratio and connection errors if Redis is used.

### 13.3 Health and alerts

- Liveness indicates process health; readiness indicates whether the instance can safely receive traffic.
- Avoid making liveness fail just because an optional external dependency is briefly down.
- Alert on sustained API error/latency, DB pool saturation, outbox age/backlog, Kafka consumer lag, DLQ growth and email failure spikes.
- Create runbooks for DB unavailable, Kafka unavailable, consumer stuck, DLQ replay, bad deployment and secret rotation.

## 14. Testing strategy

| Level | Tools | What to verify |
|---|---|---|
| Unit | JUnit 5, Mockito | Eligibility rules, state transitions, authorization policies, validation |
| Repository/integration | Spring Boot Test, Testcontainers PostgreSQL | Constraints, transactions, Flyway, tenant-scoped queries |
| API | MockMvc | Auth, status codes, validation, pagination, IDOR protection |
| Kafka integration | Testcontainers Kafka | Producer/consumer contracts, outbox publishing, duplicate handling, retry/DLQ |
| Contract | JSON schema/contract tests | Event version compatibility and required fields |
| Security | targeted tests + dependency scanning | RBAC, resource ownership, tenant isolation, file authorization |
| Performance | k6 | Login, drive list, eligibility and application submit under repeatable load |
| Resilience | controlled fault tests | Kafka outage, DB outage, consumer crash, email provider timeout |

Critical test scenarios:

1. Two concurrent requests for the same student/drive produce only one application.
2. A non-eligible student cannot apply even if the UI says eligible due to stale data.
3. A student from College A cannot fetch College B's drive/application by guessing UUID.
4. A DB rollback leaves no outbox event.
5. A committed write is eventually published after Kafka recovers.
6. Duplicate Kafka delivery does not duplicate DB side effects or notifications.
7. A consumer crash/restart resumes without losing committed work.
8. An invalid status transition is rejected and audited appropriately.
9. Unauthorized resume download is denied.
10. A failed email does not undo application submission.

## 15. CI/CD and infrastructure design

### 15.1 Pull-request pipeline

1. Checkout and set up JDK.
2. Dependency cache and compile.
3. Format/lint/static analysis.
4. Unit tests.
5. Integration tests with PostgreSQL and Kafka containers.
6. Flyway migration validation.
7. Dependency and secret scanning.
8. Build Docker image and scan it.
9. Publish artifacts only after merge/release policy is satisfied.

### 15.2 Deployment pipeline

1. Build immutable image tagged with commit SHA/version.
2. Push to ECR (cloud stage).
3. Deploy to target environment.
4. Wait for readiness/rollout completion.
5. Run smoke tests.
6. Verify metrics/logs and key workflow health.
7. Roll back to prior known-good image on failed health checks.

### 15.3 Terraform layout

```text
infra/terraform/
  modules/
    network/
    iam/
    ecr/
    eks/          # only if using EKS
    rds/
    s3/
    monitoring/
  environments/
    dev/
    staging/
```

Use remote state and locking for shared environments. Keep secrets out of variables/state where possible; mark sensitive outputs and prefer secret-manager references. Add budget alerts and destroy nonessential learning infrastructure after use. EKS/NAT gateways/load balancers/RDS/MSK can cost money even when the app is idle; do not deploy all managed services just to tick boxes.

## 16. Implementation sequence and definition of done

### Phase 1 — Solid synchronous product core

- Complete auth/roles/tenant context and institution structure.
- Complete student profile/resume, company, drive, eligibility and application workflow.
- Implement application state machine and audit history.
- Add DTO validation, error handling, pagination, OpenAPI and Flyway migrations.
- Add unit/API/PostgreSQL integration tests.

**Done when:** a student in one college can apply to an eligible published drive, authorized PO can manage the drive and application state, cross-college access is denied, and the workflow is reproducible from README instructions.

### Phase 2 — Kafka fundamentals with a real use case

- Add Kafka KRaft and Kafka UI to Compose.
- Define event envelope and topic/key strategy.
- Implement PostgreSQL transactional outbox.
- Publish `ApplicationSubmitted` and `PlacementDrivePublished`.
- Implement separate notification and analytics consumer groups.
- Add inbox/idempotency, bounded retry and DLQ.
- Add Testcontainers tests and failure demonstrations.

**Done when:** taking Kafka offline does not lose committed business events; after recovery, outbox publishing catches up; duplicate event delivery does not duplicate persisted effects; DLQ messages can be inspected and safely replayed.

### Phase 3 — Production engineering locally

- Add structured logs, Actuator, Micrometer and Prometheus/Grafana.
- Add Docker hardening and non-root execution.
- Add k6 baseline and one evidence-backed optimization.
- Add Redis only if measurements justify it.

**Done when:** dashboards show API and Kafka health, failure scenarios are documented, and before/after performance evidence is reproducible.

### Phase 4 — Kubernetes and CI/CD

- Run containers on Kind/Minikube.
- Add manifests/Helm if useful, probes, resources, secrets/config and rollout/rollback.
- Add CI integration tests, image scanning and deployment pipeline.

**Done when:** clean deployment and rollback are repeatable and no credentials are committed.

### Phase 5 — AWS and Terraform (cost-controlled)

- Provision minimum network/IAM/ECR/S3/RDS resources.
- Deploy application to a selected runtime; use EKS only when ready to operate Kubernetes.
- Consider MSK only after local Kafka is understood and budget is approved.
- Add CloudWatch monitoring, backups, budget alerts and teardown runbook.

**Done when:** infrastructure can be recreated from Terraform, application is reachable securely, data is private, health is observable and teardown is tested.

### Definition of done for every feature

- [ ] User story and acceptance criteria written.
- [ ] Authorization matrix and tenant scope documented.
- [ ] API request/response and error cases documented in OpenAPI.
- [ ] Data model, constraints, indexes and migration defined.
- [ ] Sequence/workflow diagram updated for non-trivial behavior.
- [ ] Unit, integration and negative/security tests added.
- [ ] Audit/event behavior defined where applicable.
- [ ] Logs/metrics and failure handling considered.
- [ ] README/runbook updated; no unverified claims added to resume.

## 17. Architecture decisions to record (ADRs)

Create one short ADR per decision with context, options, decision, consequences and date.

1. Modular monolith instead of microservices.
2. Shared-schema multi-tenancy versus schema/database per college.
3. UUIDs and tenant-scoped uniqueness strategy.
4. Application state machine and reapplication policy.
5. Kafka topic boundaries, keys, partitions and retention.
6. Polling outbox versus Debezium CDC.
7. JSON event contracts versus Schema Registry/Avro/Protobuf.
8. Redis use cases and invalidation policy.
9. S3 pre-signed upload/download versus backend proxy.
10. Kubernetes/AWS deployment choice and cost constraints.

## 18. Open questions — decide before finalizing implementation

- Can one email address belong to multiple colleges, and can a user switch active college?
- Are company records global across colleges or separately owned by each college?
- Can a student apply again after withdrawing, or is one application per drive permanent?
- What exact application status transitions and actor permissions are allowed?
- Can eligibility change after application submission, and what happens to existing applications?
- Which documents are mandatory, and what are their size/type/retention rules?
- Which notifications are mandatory versus user-configurable?
- Are placement analytics allowed to be eventually consistent, and what freshness is acceptable?
- What is the expected demo scale and cloud budget?

Do not silently assume answers. Record each decision in an ADR and reflect it in migrations, APIs and tests.

---

## Appendix A — First vertical slice to implement

Implement this single workflow before building every feature:

1. PO creates a company and a placement drive.
2. PO adds one job role and eligibility conditions (batch, department, minimum CGPA, backlog rule).
3. PO publishes the drive.
4. Student logs in, views the drive and receives an eligibility result with reasons.
5. Eligible student selects an owned resume and applies.
6. API commits application + status history + outbox event atomically.
7. Outbox publisher sends `ApplicationSubmitted` to Kafka.
8. Notification consumer creates in-app notification and sends email.
9. Analytics consumer updates an application-count projection.
10. PO shortlists the student; status history and outbox event are written.
11. Student sees the updated status and receives notification.
12. Tests prove duplicate apply, unauthorized access, Kafka outage recovery and duplicate event handling.

This vertical slice demonstrates backend design, SQL/transactions, REST APIs, Spring Security, Kafka, testing, observability and deployment without prematurely splitting the application into microservices.
