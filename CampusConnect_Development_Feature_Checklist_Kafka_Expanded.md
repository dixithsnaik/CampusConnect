# CampusConnect -- Development Feature Checklist

**Project:** CampusConnect\
**Description:** College Placement & Alumni Networking Platform\
**Backend:** Java + Spring Boot\
**Frontend:** React + TypeScript\
**Database:** PostgreSQL\
**Architecture:** Modular monolith, designed for multi-college support

------------------------------------------------------------------------

## Section 1 -- Authentication and User Management

-   [✔️] User registration
-   [✔️] Login
-   [✔️] JWT-based authentication
-   [✔️] Refresh token management
-   [ ] Email verification
-   [ ] Password reset
-   [ ] Change password
-   [ ] User account activation/deactivation
-   [ ] Session/device management
-   [ ] Institutional email verification
-   [ ] College invitation-based registration
-   [ ] User profile management
-   [ ] Profile picture upload

## Section 2 -- Role and Permission Management

-   [ ] Define system roles:
    -   [ ] Student (S)
    -   [ ] Placement Secretary (PS)
    -   [ ] Assosiate Placement Secretary (APS)
    -   [ ] Placement Officer (PO)
    -   [ ] Alumni (AL)
    -   [ ] System Administrator (ADMIN)
-   [ ] Assign multiple roles to a user
-   [ ] Role-based access control (RBAC)
-   [ ] Permission-based authorization
-   [ ] Resource-level authorization
-   [ ] Assign PS to specific classes
-   [ ] Assign APS to coordinate PS members
-   [ ] Support multiple PO accounts
-   [ ] Department-level and institution-level permissions
-   [ ] Role assignment history

## Section 3 -- College and Academic Management

-   [ ] College registration
-   [ ] College profile management
-   [ ] Department management
-   [ ] Course management
-   [ ] Batch management
-   [ ] Academic year management
-   [ ] Class and section management
-   [ ] Student enrollment
-   [ ] Bulk student import through CSV/Excel
-   [ ] Student-to-class assignment
-   [ ] Academic record management
-   [ ] Semester-wise CGPA
-   [ ] 10th and 12th academic details
-   [ ] Backlog information
-   [ ] Academic history

## Section 4 -- Student Profile and Resume Management

-   [ ] Student professional profile
-   [ ] Personal information
-   [ ] Academic information
-   [ ] Technical skills
-   [ ] Programming languages
-   [ ] Projects
-   [ ] Internships
-   [ ] Certifications
-   [ ] GitHub, LinkedIn and portfolio links
-   [ ] Resume PDF upload
-   [ ] Multiple resume versions
-   [ ] Default resume selection
-   [ ] Resume preview and download
-   [ ] Resume version history
-   [ ] Resume completeness indicator
-   [ ] Resume association with placement applications

## Section 5 -- Alumni Management

-   [ ] Alumni registration
-   [ ] Alumni verification
-   [ ] Graduation year and department
-   [ ] Current company and designation
-   [ ] Professional profile
-   [ ] Work experience
-   [ ] Skills and expertise
-   [ ] LinkedIn and portfolio links
-   [ ] Alumni directory
-   [ ] Search alumni by company, department and batch
-   [ ] Alumni profile visibility settings
-   [ ] Alumni verification badge

## Section 6 -- Company Management

-   [ ] Add company
-   [ ] Update company details
-   [ ] Company description and website
-   [ ] Industry categorization
-   [ ] Company locations
-   [ ] HR contact management
-   [ ] Company logo upload
-   [ ] Company hiring history
-   [ ] Company placement drive history
-   [ ] Company search and filtering
-   [ ] Company archive/deactivation

## Section 7 -- Placement Drive Management

-   [ ] Create placement cycles
-   [ ] Create placement drives
-   [ ] Associate drives with companies
-   [ ] Add multiple job roles to a drive
-   [ ] Add job descriptions
-   [ ] Define CTC and salary breakdown
-   [ ] Define job location and work mode
-   [ ] Define eligible batches
-   [ ] Define eligible departments
-   [ ] Define CGPA requirements
-   [ ] Define backlog restrictions
-   [ ] Define application deadlines
-   [ ] Configure recruitment rounds
-   [ ] Configure drive registration limits
-   [ ] Publish and unpublish drives
-   [ ] Cancel and close drives
-   [ ] Drive document attachments
-   [ ] View drive applicants

## Section 8 -- Eligibility Management Engine

-   [ ] Create configurable eligibility rules
-   [ ] Support AND/OR conditions
-   [ ] Department-based eligibility
-   [ ] Batch-based eligibility
-   [ ] CGPA-based eligibility
-   [ ] Backlog-based eligibility
-   [ ] 10th/12th percentage conditions
-   [ ] Calculate student eligibility automatically
-   [ ] Store eligibility results
-   [ ] Show eligibility status to students
-   [ ] Display reasons for ineligibility
-   [ ] Recalculate eligibility when rules change
-   [ ] Maintain eligibility calculation history
-   [ ] Prevent ineligible applications

## Section 9 -- Placement Application Management

-   [ ] Browse available placement drives
-   [ ] Search companies and jobs
-   [ ] Filter drives by salary, location and role
-   [ ] View eligibility
-   [ ] Apply for placement drives
-   [ ] Select resume while applying
-   [ ] Prevent duplicate applications
-   [ ] Application withdrawal
-   [ ] View application history
-   [ ] Track application status
-   [ ] Shortlist applicants
-   [ ] Reject applicants
-   [ ] Bulk application status updates
-   [ ] Schedule interviews
-   [ ] Record interview results
-   [ ] Maintain round-wise selection history
-   [ ] Upload assessment results through CSV
-   [ ] Generate offer records
-   [ ] Record offer acceptance/rejection
-   [ ] Enforce placement policies
-   [ ] Track final placement status

## Section 10 -- Alumni Community and Experience Sharing

-   [ ] Community feed
-   [ ] Create posts
-   [ ] Edit and delete own posts
-   [ ] Like and unlike posts
-   [ ] Comment on posts
-   [ ] Reply to comments
-   [ ] Bookmark posts
-   [ ] Follow alumni
-   [ ] Search posts
-   [ ] Filter posts by company
-   [ ] Filter by job role
-   [ ] Filter by placement year
-   [ ] Submit interview experiences
-   [ ] Submit company reviews
-   [ ] Add interview rounds
-   [ ] Add questions asked in interviews
-   [ ] Add preparation resources
-   [ ] Add difficulty ratings
-   [ ] Verified experience badges
-   [ ] Report inappropriate content
-   [ ] PO moderation and approval

## Section 11 -- Alumni Mentorship

-   [ ] Alumni opt-in for mentorship
-   [ ] Mentorship profile
-   [ ] Define mentorship topics
-   [ ] Search mentors
-   [ ] Request mentorship
-   [ ] Accept/reject requests
-   [ ] Track mentorship requests
-   [ ] Schedule mentorship sessions
-   [ ] Meeting links
-   [ ] Session history
-   [ ] Feedback and ratings
-   [ ] Close mentorship relationships

## Section 12 -- Placement Secretary and APS Management

### Placement Secretary (PS)

-   [ ] PS dashboard
-   [ ] View assigned class
-   [ ] View class student list
-   [ ] Track resume completion
-   [ ] Track student placement participation
-   [ ] View eligible students
-   [ ] Identify students who have not applied
-   [ ] Send class announcements
-   [ ] Send application deadline reminders
-   [ ] Report incorrect student information
-   [ ] Submit class placement reports
-   [ ] Track placed and unplaced students

### Assistant Placement Secretary (APS)

-   [ ] APS dashboard
-   [ ] View assigned PS members
-   [ ] Monitor class-wise participation
-   [ ] View aggregated placement statistics
-   [ ] Send reminders to PS members
-   [ ] Coordinate placement activities
-   [ ] Escalate issues to PO
-   [ ] Track pending class reports

## Section 13 -- Placement Officer Management

-   [ ] PO dashboard
-   [ ] Multiple PO accounts
-   [ ] Create and manage placement drives
-   [ ] Manage companies
-   [ ] Manage placement cycles
-   [ ] Manage eligibility rules
-   [ ] Assign PS to classes
-   [ ] Assign APS
-   [ ] Manage student placement records
-   [ ] Manage recruitment stages
-   [ ] Approve placement experiences
-   [ ] Publish college-wide announcements
-   [ ] Manage placement policies
-   [ ] Export student data
-   [ ] Export placement reports
-   [ ] View college-wide analytics

## Section 14 -- Notifications and Announcements

-   [ ] In-app notifications
-   [ ] Email notifications
-   [ ] Notification preferences
-   [ ] New drive notifications
-   [ ] Eligibility notifications
-   [ ] Application confirmation
-   [ ] Application status updates
-   [ ] Interview schedule notifications
-   [ ] Offer notifications
-   [ ] Application deadline reminders
-   [ ] Mentorship request notifications
-   [ ] College-wide announcements
-   [ ] Department announcements
-   [ ] Class announcements
-   [ ] Scheduled notifications
-   [ ] Notification read/unread status

## Section 15 -- Analytics, Reporting and Audit

### Placement analytics

-   [ ] Total registered students
-   [ ] Total eligible students
-   [ ] Total applications
-   [ ] Total companies
-   [ ] Total placement drives
-   [ ] Total placed students
-   [ ] Department-wise placement statistics
-   [ ] Batch-wise placement statistics
-   [ ] Company-wise hiring statistics
-   [ ] Highest salary package
-   [ ] Average salary package
-   [ ] Median salary package
-   [ ] Month-wise placement trends
-   [ ] Selection conversion rates
-   [ ] Internship versus full-time statistics
-   [ ] Unplaced student statistics

### Reporting

-   [ ] Generate placement reports
-   [ ] Export CSV/Excel
-   [ ] Export PDF
-   [ ] Department-level reports
-   [ ] Class-level reports
-   [ ] Company hiring reports
-   [ ] Placement cycle comparisons

### Audit and governance

-   [ ] Track user activities
-   [ ] Track administrative operations
-   [ ] Track eligibility changes
-   [ ] Track application status changes
-   [ ] Track role assignments
-   [ ] Track profile modifications
-   [ ] Maintain immutable audit records
-   [ ] Search and filter audit logs

## Section 16 -- Backend, Cloud Infrastructure and Production Engineering Features

### 16.1 Backend Architecture and API Engineering

-   [ ] Maintain modular-monolith architecture with clearly defined module boundaries
-   [ ] Define module ownership and prevent cross-module repository access
-   [ ] Keep controllers thin and move business rules into service/domain layers
-   [ ] Use request/response DTOs; avoid exposing JPA entities directly
-   [ ] Add centralized exception handling using `@RestControllerAdvice`
-   [ ] Add request validation using Bean Validation and custom validators
-   [ ] Standardize API response and error formats
-   [ ] Add REST API versioning (for example, `/api/v1`)
-   [ ] Generate and maintain OpenAPI/Swagger documentation
-   [ ] Add pagination, sorting and filtering to collection endpoints
-   [ ] Add correlation/request IDs to API requests and logs
-   [ ] Document architecture decisions using ADRs

### 16.2 Database Engineering and Performance

-   [ ] Review PostgreSQL schema, foreign keys, unique constraints and nullability
-   [ ] Add indexes based on actual query patterns
-   [ ] Analyze important queries using `EXPLAIN ANALYZE`
-   [ ] Identify and resolve N+1 query problems
-   [ ] Optimize database connection-pool configuration
-   [ ] Define transaction boundaries for business workflows
-   [ ] Implement optimistic locking using `@Version` where concurrent updates are possible
-   [ ] Use Flyway for all database schema changes
-   [ ] Document query performance before and after optimizations
-   [ ] Add Redis caching only for measured use cases such as frequently-read data or rate limiting
-   [ ] Run Redis locally through Docker Compose and configure connection/timeouts safely
-   [ ] Cache read-heavy reference data such as published-drive summaries only after measuring database load
-   [ ] Define cache keys, TTLs, invalidation rules and tenant/college scoping
-   [ ] Prevent stale or cross-college cached data from being returned
-   [ ] Implement and test cache-aside behavior and graceful fallback when Redis is unavailable
-   [ ] Use Redis for distributed rate limiting only if the application needs rate limits across multiple instances
-   [ ] Document cache hit ratio and before/after query/load measurements

### 16.3 Automated Testing and Code Quality

-   [ ] Add JUnit 5 unit tests for business logic
-   [ ] Add Mockito tests for service dependencies
-   [ ] Add Spring Boot integration tests for application workflows
-   [ ] Add REST API tests using MockMvc or WebTestClient
-   [ ] Add Testcontainers integration tests with PostgreSQL
-   [ ] Test Flyway migrations against a clean database
-   [ ] Test authentication, authorization and resource ownership
-   [ ] Test database transaction rollback for bulk operations
-   [ ] Test duplicate requests and concurrent updates
-   [ ] Test invitation token and OTP expiry, reuse and invalid attempts
-   [ ] Add code formatting and static analysis checks
-   [ ] Generate and review test coverage reports
-   [ ] Configure CI to fail when required tests or quality checks fail

### 16.4 Event-Driven Processing and Background Jobs

-   [ ] Choose and integrate one message broker (RabbitMQ or Kafka)
-   [ ] Run the broker locally through Docker Compose
-   [ ] Publish domain events for placement-drive and application workflows
-   [ ] Implement consumers for background notifications and other asynchronous work
-   [ ] Define and document event payload schemas
-   [ ] Add bounded retries with exponential backoff
-   [ ] Configure a dead-letter queue and message replay procedure
-   [ ] Make consumers idempotent to handle duplicate message delivery
-   [ ] Add correlation IDs to events and consumer logs
-   [ ] Implement the transactional outbox pattern using PostgreSQL
-   [ ] Test broker downtime, consumer crashes, duplicate delivery and failed messages
-   [ ] Document delivery guarantees accurately (for example, at-least-once delivery with idempotent consumers)

#### 16.4.1 Kafka Foundation and Local Environment

-   [ ] Use **Apache Kafka as the primary event broker** for the CampusConnect event-driven implementation
-   [ ] Run Kafka locally with Docker Compose using KRaft mode (do not depend on ZooKeeper for a new setup)
-   [ ] Add a Kafka UI such as Kafka UI or AKHQ for inspecting topics, partitions, consumer groups and messages locally
-   [ ] Configure separate application properties for local, test and deployed environments
-   [ ] Configure producer and consumer bootstrap servers through environment variables
-   [ ] Configure serializers and deserializers for JSON event payloads
-   [ ] Configure producer acknowledgements, retries, delivery timeout and idempotence deliberately
-   [ ] Configure consumer group IDs, offset reset policy and poll settings deliberately
-   [ ] Add a documented command/script to create, describe and inspect topics
-   [ ] Document Kafka broker, topic, partition, replication and consumer-group concepts in the project README

#### 16.4.2 CampusConnect Domain Events and Topic Design

-   [ ] Define a standard event envelope containing event ID, event type, event version, occurred-at timestamp, aggregate/entity ID, college ID, correlation ID and payload
-   [ ] Define versioned event contracts rather than publishing JPA entities directly
-   [ ] Create a topic naming convention, for example `campusconnect.placement-drive.events`
-   [ ] Create a topic for placement-drive lifecycle events (created, published, updated, cancelled, closed)
-   [ ] Create a topic for application lifecycle events (submitted, withdrawn, shortlisted, rejected, selected)
-   [ ] Create a topic for eligibility events (calculated, changed, invalidated)
-   [ ] Create a topic for interview and recruitment-round events (scheduled, rescheduled, result-recorded)
-   [ ] Create a topic for offer events (generated, accepted, rejected)
-   [ ] Create a topic for user and onboarding events (registered, verified, invited)
-   [ ] Create a topic for notification-delivery events (requested, sent, failed)
-   [ ] Publish an event only after the corresponding business operation has passed validation and committed
-   [ ] Use a stable message key such as application ID, drive ID or user ID to preserve ordering for related records
-   [ ] Decide which events require ordering and document the partition-key choice for each topic
-   [ ] Set topic retention and cleanup policies according to the event's purpose and data sensitivity

#### 16.4.3 Kafka Producers in Spring Boot

-   [ ] Add and configure Spring for Apache Kafka (`spring-kafka`)
-   [ ] Create a reusable event publisher abstraction so business services do not depend directly on Kafka APIs
-   [ ] Publish `PlacementDrivePublished` after a drive is published
-   [ ] Publish `ApplicationSubmitted` after a student submits an application
-   [ ] Publish `ApplicationStatusChanged` after an authorized status transition
-   [ ] Publish `InterviewScheduled` after an interview is scheduled or rescheduled
-   [ ] Publish `OfferGenerated` after an offer is created
-   [ ] Publish `StudentRegistered` and `UserVerified` for onboarding workflows where downstream work is required
-   [ ] Add producer callbacks and structured logs for send success/failure
-   [ ] Handle serialization errors and broker unavailability without silently losing business events
-   [ ] Add producer integration tests using an embedded/test Kafka broker or Testcontainers Kafka

#### 16.4.4 Kafka Consumers and Real CampusConnect Workflows

-   [ ] Create a notification consumer that sends email/in-app notifications for published drives
-   [ ] Create a consumer that notifies students when their application status changes
-   [ ] Create a consumer that sends interview schedule and reminder notifications
-   [ ] Create a consumer that sends offer notifications
-   [ ] Create a consumer that updates denormalized placement analytics/read models when relevant events arrive
-   [ ] Create a consumer for post-registration onboarding tasks such as welcome email delivery
-   [ ] Separate consumer groups when independent services/workflows need to process the same event independently
-   [ ] Keep consumer handlers small and move business logic into application services
-   [ ] Configure manual or record/batch acknowledgement intentionally and document the choice
-   [ ] Commit offsets only after processing has completed successfully
-   [ ] Handle poison messages without blocking an entire partition indefinitely
-   [ ] Test consumer restart and offset recovery behavior

#### 16.4.5 Partitions, Consumer Groups and Ordering

-   [ ] Create topics with an explicitly chosen partition count for the local/demo environment
-   [ ] Demonstrate how a consumer group distributes partitions across consumer instances
-   [ ] Run two instances of a consumer and observe partition assignment and rebalancing
-   [ ] Demonstrate that messages with the same key are routed to the same partition
-   [ ] Document that ordering is guaranteed within a partition, not globally across a topic
-   [ ] Test behavior when a consumer is stopped, restarted or added to the group
-   [ ] Monitor consumer lag and identify a deliberately slow consumer
-   [ ] Document how partition-count changes can affect key-to-partition mapping and ordering assumptions

#### 16.4.6 Delivery Safety, Idempotency and Failure Handling

-   [ ] Implement an inbox/processed-event table with a unique event ID to prevent duplicate side effects
-   [ ] Make notification consumers idempotent so replaying an event does not send duplicate emails
-   [ ] Add bounded retry handling with exponential backoff and jitter for transient failures
-   [ ] Separate retryable failures from permanent validation/business failures
-   [ ] Configure retry topics or a retry mechanism with documented retry limits and delays
-   [ ] Configure a dead-letter topic for messages that exceed retry limits
-   [ ] Store failure reason, event ID, original topic, partition, offset and timestamp for dead-lettered messages
-   [ ] Build an admin-only dead-letter inspection/replay procedure with authorization and audit logging
-   [ ] Ensure replayed messages remain safe through idempotent processing
-   [ ] Test duplicate delivery, consumer crash before acknowledgement, crash after side effect, broker restart and poison messages
-   [ ] Document the system's actual delivery semantics; do not claim end-to-end exactly-once processing unless every side effect supports it

#### 16.4.7 Transactional Outbox and Database Consistency

-   [ ] Create an `outbox_event` table with event ID, aggregate ID, event type, payload, created-at, published-at and publish status
-   [ ] Write the business data change and outbox row in the same PostgreSQL transaction
-   [ ] Implement an outbox publisher that reads unpublished rows and publishes them to Kafka
-   [ ] Mark outbox rows as published only after Kafka acknowledges the send
-   [ ] Make the publisher safe when it crashes after publishing but before marking the row as published
-   [ ] Add indexes and cleanup/archival policy for the outbox table
-   [ ] Add tests proving a rolled-back business transaction does not publish an event
-   [ ] Add tests proving committed business changes are eventually published after a temporary Kafka outage
-   [ ] Document polling-based outbox publishing; treat Debezium CDC as an optional advanced extension

#### 16.4.8 Event Contracts and Schema Evolution

-   [ ] Keep event payloads independent from internal database entity structure
-   [ ] Add contract tests for required event fields and payload compatibility
-   [ ] Add an event schema version and define backward-compatibility rules
-   [ ] Demonstrate adding an optional field without breaking an older consumer
-   [ ] Demonstrate handling an unknown event version safely
-   [ ] Evaluate Schema Registry with Avro or Protobuf as an advanced extension; JSON with explicit versioning is sufficient for the first implementation
-   [ ] Never publish passwords, JWTs, OTPs, private resume contents or unnecessary personal data in Kafka events

#### 16.4.9 Kafka Operations, Security and Monitoring

-   [ ] Expose producer send failures, consumer processing failures and consumer lag as metrics
-   [ ] Add dashboards for messages produced/consumed, consumer lag, retry volume and dead-letter volume
-   [ ] Add alerts for sustained consumer lag, unavailable brokers and growing dead-letter topics
-   [ ] Configure Kafka authentication and TLS for a remotely deployed environment where supported
-   [ ] Apply least-privilege topic permissions for producers and consumers in the deployed environment
-   [ ] Keep broker credentials and certificates out of source control and container images
-   [ ] Document topic creation, partition sizing, retention, replay and recovery procedures
-   [ ] Evaluate Amazon MSK as a managed Kafka option; compare its operational cost with a self-managed learning environment before deploying

#### 16.4.10 Advanced Kafka Extensions (Optional After Core Kafka Works)

-   [ ] Compare Kafka with RabbitMQ and document when a queue-based broker may be a better fit
-   [ ] Build a small Kafka Streams or Spring Cloud Stream example to aggregate placement events into a live placement-statistics view
-   [ ] Evaluate Debezium CDC to publish PostgreSQL changes from the outbox or selected tables
-   [ ] Evaluate Kafka Connect for moving data to an analytics/search sink
-   [ ] Evaluate Schema Registry with Avro or Protobuf for centrally governed event contracts
-   [ ] Demonstrate a replay/backfill workflow to rebuild a placement analytics read model from retained events

### 16.5 Docker and Containerization

-   [ ] Create a production-ready multi-stage Dockerfile for the Spring Boot backend
-   [ ] Run the application container as a non-root user
-   [ ] Add `.dockerignore`
-   [ ] Keep credentials and secrets out of Docker images and build arguments
-   [ ] Pin and document base image versions
-   [ ] Configure container health checks where appropriate
-   [ ] Extend Docker Compose to run the backend, PostgreSQL and selected message broker
-   [ ] Verify the complete application can start from a clean environment using documented commands

### 16.6 Kubernetes Deployment and Operations

-   [ ] Deploy CampusConnect to local Kubernetes using Kind or Minikube
-   [ ] Create Kubernetes Deployment and Service manifests
-   [ ] Configure ConfigMaps and Secrets
-   [ ] Configure readiness, liveness and startup probes
-   [ ] Define CPU and memory requests and limits
-   [ ] Configure rolling updates and rollback
-   [ ] Configure ingress and TLS for deployed environments
-   [ ] Apply non-root container and security-context settings
-   [ ] Configure Horizontal Pod Autoscaler after metrics are available
-   [ ] Test pod restart, failed readiness, rollout and rollback scenarios
-   [ ] Document common `kubectl` troubleshooting commands
-   [ ] Verify multiple replicas do not duplicate scheduled jobs or background processing

### 16.7 Cloud Infrastructure and AWS

-   [ ] Learn and document VPC, public/private subnets, route tables and security groups
-   [ ] Store container images in Amazon ECR
-   [ ] Deploy the backend to a cloud container platform (EKS for Kubernetes practice)
-   [ ] Use Amazon RDS PostgreSQL or document the chosen managed database alternative
-   [ ] Store resumes and uploaded documents in Amazon S3
-   [ ] Expose the application through an Application Load Balancer or appropriate ingress
-   [ ] Configure IAM roles and least-privilege policies
-   [ ] Keep database access private and restrict network traffic
-   [ ] Enable TLS for external traffic
-   [ ] Store application secrets in AWS Secrets Manager or an appropriate secret manager
-   [ ] Evaluate Amazon MSK for managed Kafka; deploy it only if the learning budget supports it
-   [ ] Configure private connectivity and security-group rules between the application and Kafka brokers
-   [ ] Configure IAM-based or supported Kafka authentication and TLS where applicable
-   [ ] Configure CloudWatch logs, metrics and alarms
-   [ ] Configure budget alerts and document cloud resource teardown steps
-   [ ] Document the cloud architecture and deployment process

### 16.8 Infrastructure as Code -- Terraform

-   [ ] Create an `infra/terraform` directory
-   [ ] Organize reusable Terraform modules and environment-specific configuration
-   [ ] Provision networking resources such as VPC, subnets and security groups
-   [ ] Provision required IAM roles and policies
-   [ ] Provision ECR and selected application infrastructure
-   [ ] Provision EKS and supporting resources if using AWS Kubernetes deployment
-   [ ] Provision RDS and S3 resources if included in the architecture
-   [ ] Parameterize region, environment, sizing and resource names
-   [ ] Configure remote Terraform state and state locking before collaborative use
-   [ ] Run `terraform fmt`, `terraform validate` and `terraform plan`
-   [ ] Never commit Terraform state, cloud credentials or secrets
-   [ ] Document safe `apply`, update and `destroy` procedures

### 16.9 CI/CD and Deployment Automation

-   [ ] Create GitHub Actions or Jenkins pipeline for pull requests
-   [ ] Configure Java/JDK setup and dependency caching
-   [ ] Run formatting, static analysis and compilation checks
-   [ ] Run unit and integration tests in CI
-   [ ] Validate database migrations in CI
-   [ ] Build and tag Docker images
-   [ ] Scan dependencies and container images for vulnerabilities
-   [ ] Publish versioned images to Amazon ECR
-   [ ] Automate deployment to the Kubernetes environment
-   [ ] Run post-deployment smoke tests
-   [ ] Verify deployment health and rollout status
-   [ ] Keep a previous working image/version available for rollback
-   [ ] Use CI secret storage or short-lived cloud identity; avoid long-lived keys
-   [ ] Add scripts or Makefile targets for local setup, tests, builds and deployment
-   [ ] Document release and rollback procedures

### 16.10 Observability, Monitoring and Reliability

-   [ ] Add structured application logging
-   [ ] Ensure logs never expose passwords, tokens or sensitive student information
-   [ ] Add Spring Boot Actuator health endpoints with appropriate access controls
-   [ ] Add Micrometer metrics for HTTP requests, latency, errors, JVM and database pools
-   [ ] Export metrics to Prometheus or CloudWatch
-   [ ] Build Grafana dashboards for application and infrastructure health
-   [ ] Add alerts for high error rates, latency, unhealthy instances and queue backlog
-   [ ] Add request/correlation IDs across API and asynchronous workflows
-   [ ] Configure timeouts for external service calls
-   [ ] Add bounded retries with backoff only where retry is safe
-   [ ] Implement graceful shutdown
-   [ ] Document failure scenarios and recovery runbooks
-   [ ] Test database, broker and email-provider outage behavior
-   [ ] Add distributed tracing with OpenTelemetry if justified by the deployed architecture

### 16.11 Load Testing and Performance Validation

-   [ ] Add k6 load tests for login, drive listing, eligibility checks and application submission
-   [ ] Create repeatable test data and document the test environment
-   [ ] Measure throughput, p50/p95/p99 latency and error rate
-   [ ] Identify bottlenecks using metrics, logs and database query plans
-   [ ] Implement at least one measured performance optimization
-   [ ] Repeat the same load test and compare before/after results
-   [ ] Save test scripts and performance reports
-   [ ] Avoid claiming performance improvements without reproducible measurements

### 16.12 Cloud Storage and Data Protection

-   [ ] Store resume/document files in S3 and keep object keys/metadata in PostgreSQL
-   [ ] Implement authorized upload and download flows using backend access or pre-signed URLs
-   [ ] Validate file type, size and content
-   [ ] Block public bucket access by default
-   [ ] Add document upload/download audit events
-   [ ] Define file retention and deletion behavior
-   [ ] Handle object-storage failures without leaving inconsistent database records
-   [ ] Document PostgreSQL backup and restore assumptions

### 16.13 AI-Assisted Engineering Workflow

-   [ ] Use GitHub Copilot or another AI coding assistant for test scaffolding, documentation and repetitive automation
-   [ ] Review AI-generated code for correctness, security and edge cases
-   [ ] Run tests and static analysis on AI-assisted changes
-   [ ] Never provide secrets, credentials, access tokens or private user data to AI tools
-   [ ] Document responsible AI-assisted development practices

### 16.14 Technical Documentation and Portfolio Evidence

-   [ ] Create a README with project purpose, stack, architecture and local setup
-   [ ] Add system architecture and deployment diagrams
-   [ ] Add database ER diagram
-   [ ] Maintain OpenAPI/Swagger documentation
-   [ ] Document important architecture decisions (ADRs)
-   [ ] Add Kubernetes and cloud deployment runbooks
-   [ ] Add CI/CD and rollback documentation
-   [ ] Add test and load-test reports
-   [ ] Add observability dashboard screenshots or exported dashboard configuration
-   [ ] Record a demo of an end-to-end placement workflow
-   [ ] Keep links to code, tests, pipeline runs and deployment evidence for resume claims

------------------------------------------------------------------------

# Recommended Development Order

1.  Authentication and User Management
2.  Role and Permission Management
3.  College and Academic Management
4.  Student Profile and Resume Management
5.  Company Management
6.  Placement Drive Management
7.  Eligibility Management Engine
8.  Placement Application Management
9.  Alumni Management
10. Alumni Community and Experience Sharing
11. Placement Secretary and APS Management
12. Placement Officer Management
13. Notifications and Announcements
14. Alumni Mentorship
15. Analytics, Reporting and Audit
16. Backend Architecture and API Engineering
17. Database Engineering and Performance
18. Automated Testing and Code Quality
19. Event-Driven Processing and Background Jobs
20. Kafka Producers, Consumers, Topics, Partitions and Consumer Groups
21. Kafka Reliability: Outbox, Idempotency, Retries and Dead-Letter Topics
22. Redis Caching and Distributed Rate Limiting (only where justified)
23. Docker and Containerization
24. Kubernetes Deployment and Operations
25. Cloud Infrastructure and Terraform
26. CI/CD and Deployment Automation
27. Observability, Reliability and Load Testing
28. Technical Documentation and Portfolio Evidence

## Development Guidelines

-   Complete each module's backend APIs, frontend integration, tests and
    documentation before moving to the next module.
-   Use a modular monolith initially; do not introduce microservices
    prematurely.
-   Enforce authorization at the service/resource level, not just in the
    frontend.
-   Use database constraints and transactions to protect important
    business operations.
-   Keep an audit trail for sensitive administrative actions.
-   Build automated tests for business rules and authorization.
-   Document significant architectural decisions.
-   Add technologies to the resume only after implementing and validating them.
-   Do not claim production scale, high availability or performance improvements without evidence.
-   Use cloud resources with budget alerts and a documented teardown process.
