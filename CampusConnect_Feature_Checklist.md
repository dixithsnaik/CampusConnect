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

## Section 16 -- Infrastructure and Production Engineering

-   [ ] Modular monolith architecture
-   [ ] Centralized exception handling
-   [ ] Request validation
-   [ ] Structured logging
-   [ ] API versioning
-   [ ] OpenAPI/Swagger documentation
-   [ ] PostgreSQL indexing and query optimization
-   [ ] Redis caching
-   [ ] RabbitMQ messaging
-   [ ] Transactional outbox pattern
-   [ ] Idempotent APIs
-   [ ] Database transactions and concurrency control
-   [ ] JUnit and Mockito tests
-   [ ] Testcontainers integration tests
-   [ ] Docker and Docker Compose
-   [ ] GitHub Actions CI/CD
-   [ ] AWS S3 integration
-   [ ] AWS RDS PostgreSQL
-   [ ] AWS ECS deployment
-   [ ] Application Load Balancer
-   [ ] API Gateway (if justified by the deployment architecture)
-   [ ] CloudWatch monitoring
-   [ ] Prometheus and Grafana
-   [ ] Load testing using k6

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
16. Infrastructure and Production Engineering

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
