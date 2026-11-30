# petClub

**A Veterinary Healthcare Management Platform**

petClub is a veterinary healthcare platform designed to connect pet owners, veterinarians, veterinary clinics, and platform administrators through a unified digital ecosystem.

The platform aims to simplify pet healthcare management by bringing pet profiles, medical histories, vaccination records, appointments, clinic services, document storage, and veterinary workflows into one secure application.

The project is being developed incrementally, with an emphasis on modular architecture, security, data privacy, maintainability, and extensibility.

> **Project status: Under Active Development**
>
> petClub is not yet a completed or production-ready product. Authentication and User Profiles have been completed and accepted. Pet Management is in its design-approved stage, with implementation subject to its Phase 1 authorization and review checkpoint. Other platform capabilities are planned.

---

## Table of Contents

1. Project Overview
2. Product Vision
3. Core User Roles
4. Planned Platform Capabilities
5. Technology Stack
6. System Architecture
7. Repository Structure
8. Backend Architecture
9. Frontend Architecture
10. Database Architecture
11. Authentication and Security
12. File Storage and Data Privacy
13. Development Roadmap
14. Current Implementation Status
15. Local Development Setup
16. Running the Application
17. Testing and Quality Assurance
18. Database Migrations
19. Environment Configuration
20. Security Guidelines
21. Development Principles
22. Documentation
23. Known Limitations and Production Readiness
24. Future Enhancements
25. Contributing and Development Workflow
26. License

---

## 1. Project Overview

petClub is intended to provide a centralized platform for managing the relationship between pet owners and veterinary healthcare providers.

The platform is designed around the following objectives:

- Maintain centralized pet profiles and healthcare information.
- Help pet owners manage their pets' healthcare activities.
- Enable veterinary professionals to access authorized patient information.
- Support clinic operations and appointment workflows.
- Maintain trustworthy medical records with clear data provenance.
- Provide secure document and healthcare record storage.
- Introduce AI-assisted capabilities in future development phases.

The system follows a modular monolith architecture using Spring Boot and Next.js.

This approach allows the application to grow into multiple business domains without introducing unnecessary distributed-system complexity during early development.

## 2. Product Vision

The long-term vision is to build a complete veterinary healthcare ecosystem.

Rather than creating a single dashboard for all users, petClub will provide role-appropriate workspaces within one platform.

The same account may eventually hold multiple roles, with the ability to switch between authorized workspaces.

The platform will prioritize:

- Secure access to healthcare information.
- Reliable medical history and auditability.
- Explicit authorization for sharing pet information.
- Clear separation between owner-provided and veterinarian-verified information.
- Consistent user experience across devices.
- Extensibility for future veterinary services and AI capabilities.

## 3. Core User Roles

### Pet Owner

Pet owners will be able to:

- Create and manage pet profiles.
- Maintain pet healthcare information.
- Upload and manage healthcare documents.
- Track vaccinations and weight history.
- Discover veterinary clinics.
- Book appointments.
- Share selected pet information with authorized clinics.
- Review healthcare history and reminders.

### Veterinarian

Veterinarians will eventually be able to:

- Access authorized pet information.
- Maintain clinical records.
- Record vaccinations and medical treatments.
- Correct clinical records through an auditable process.
- Review patient history.
- Manage veterinary appointments.

### Receptionist

Receptionists will eventually be able to:

- Manage clinic appointments.
- Assist with patient registration.
- Coordinate scheduling.
- Support clinic administrative workflows.

Access to medical information will be governed by explicit permissions and clinic policies.

### Clinic Administrator

Clinic administrators will eventually be able to:

- Manage clinic profiles.
- Manage clinic staff and memberships.
- Configure services and availability.
- Coordinate clinic operations.
- Manage appointment workflows.

### Platform Administrator

Platform administrators will eventually be able to:

- Manage platform-level operations.
- Review clinic and veterinarian verification.
- Manage platform governance.
- Monitor platform-level activity and operational health.

Role-based functionality will be introduced incrementally as the relevant milestones are implemented.

## 4. Planned Platform Capabilities

The following capabilities represent the intended product scope.

| Module | Purpose | Status |
|---|---|---|
| Authentication | Secure account access | Complete |
| User Profiles | User profile management | Complete |
| Pet Management | Pet profiles and healthcare data | Design approved |
| Clinic Management | Clinic profiles, staff and services | Planned |
| Appointments | Veterinary appointment workflows | Planned |
| AI Capabilities | AI-assisted veterinary features | Planned |
| Vaccination and Reminders | Healthcare schedules and notifications | Planned expansion |
| Platform Administration | Platform-level governance | Planned expansion |

The implementation status of each feature is maintained in `docs/PROJECT_STATUS.md`.

## 5. Technology Stack

### Backend

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming language |
| Spring Boot 4.1.2 | Backend application framework |
| Maven | Dependency and build management |
| Spring Security | Authentication and authorization |
| PostgreSQL 17 | Relational database |
| Flyway | Database migration management |
| JUnit | Backend testing |
| Testcontainers | Database integration testing |

### Frontend

| Technology | Purpose |
|---|---|
| Next.js 16.4.6 | Frontend application framework |
| React 19.3 | UI library |
| TypeScript 5 | Type-safe development |
| Tailwind CSS 4.3.3 | Styling |
| Node.js 26.13.1 | JavaScript runtime |
| npm 11.7.0 | Package management |

### Infrastructure and Development Tools

| Technology | Purpose |
|---|---|
| Docker Desktop | Local infrastructure |
| Docker Compose | Local service orchestration |
| PostgreSQL | Application database |
| Redis 7.4 Alpine | Supporting infrastructure |
| Git | Version control |
| Visual Studio Code | Development environment |

Technology versions reflect the current project development environment and should be checked against the repository configuration when upgrading.

## 6. System Architecture

petClub follows a **Modular Monolith Architecture**.

The backend is maintained as one Spring Boot application, internally organized into independent business domains.

The frontend is a Next.js application that communicates with the backend through same-origin server-side routes.

### High-level architecture

```text
                 USERS
                   |
                   v
          Next.js Web Application
             React + TypeScript
                   |
                   v
          Same-Origin BFF Routes
                   |
             HttpOnly Cookie
                   |
                   v
          Spring Boot REST API
                   |
        Spring Security / JWT
                   |
                   v
          Business Domain Layer
                   |
       +-----------+-----------+
       |           |           |
       v           v           v
    Identity    Users       Pets
       |           |           |
       +-----------+-----------+
                   |
                   v
             PostgreSQL
                   |
          +--------+--------+
          |                 |
          v                 v
      File Storage       Redis
      (Private)       (Supporting
                       Infrastructure)
```

The diagram represents the intended and existing architectural direction. Not every domain or integration shown is implemented yet.

### Architectural principles

- Keep business domains modular.
- Avoid premature microservices.
- Keep controllers thin.
- Place business logic in services.
- Use repositories for persistence.
- Use DTOs for API communication.
- Enforce authorization at the backend.
- Use database constraints for important integrity rules.
- Use Flyway for schema evolution.
- Keep private files outside public application directories.
- Keep frontend authentication tokens inaccessible to browser JavaScript.

## 7. Repository Structure

Current repository organization:

```text
vetClub/
│
├── ai-service/
│
├── backend/
│   └── petclub-api/
│       ├── src/
│       ├── pom.xml
│       └── mvnw.cmd
│
├── frontend/
│   └── petclub-web/
│       ├── app/
│       ├── public/
│       ├── package.json
│       └── ...
│
├── docs/
│   ├── architecture/
│   │   └── ADR/
│   │
│   ├── database/
│   │
│   ├── requirements/
│   │
│   ├── features/
│   │
│   └── PROJECT_STATUS.md
│
├── infrastructure/
│   └── docker/
│
├── .secrets/
│
├── .env
├── .env.example
├── docker-compose.yml
├── AGENTS.md
└── README.md
```

Some directories and modules are intended for future functionality and may not contain implemented application code yet.

## 8. Backend Architecture

The backend is implemented using Spring Boot.

Base Java package:

`com.petclub`

Existing domains include:

- `com.petclub.identity`
- `com.petclub.common.exception`

The approved Pet Management design introduces:

`com.petclub.pets`

Suggested domain organization:

```text
com.petclub.pets
│
├── pet/
├── ownership/
├── health/
├── medical/
├── vaccination/
├── weight/
├── vault/
├── access/
└── storage/
```

The final package organization will follow existing repository conventions.

### Backend responsibilities

**Controllers**

- Expose versioned REST APIs.
- Validate request structures.
- Return appropriate HTTP responses.
- Delegate business operations to services.

**Services**

- Implement business rules.
- Enforce authorization.
- Coordinate transactions.
- Handle domain workflows.

**Repositories**

- Perform database operations.
- Enforce resource ownership through explicit queries.
- Support efficient retrieval.

**DTOs**

- Separate external API contracts from database entities.
- Prevent unnecessary exposure of internal fields.
- Provide controlled request and response structures.

### API conventions

The backend uses versioned API paths:

`/api/v1`

Endpoints should follow REST conventions and use the project's established error-response structure.

## 9. Frontend Architecture

The frontend uses Next.js App Router, React and TypeScript.

The application follows a server-side authentication and same-origin Backend-for-Frontend (BFF) approach.

### Frontend responsibilities

- Render authenticated pages.
- Handle forms and user interactions.
- Communicate with backend APIs through BFF routes.
- Manage loading, success, empty and error states.
- Protect authenticated routes.
- Keep authentication tokens server-side.

### Authentication boundary

The frontend must not expose JWT access tokens to browser JavaScript.

Authenticated browser requests use the existing HttpOnly cookie and server-side BFF implementation.

### Planned user workspaces

- Pet Owner Dashboard
- Veterinarian Workspace
- Receptionist Workspace
- Clinic Administrator Workspace
- Platform Administrator Workspace

Workspace access will depend on the user's authorized roles and memberships.

## 10. Database Architecture

PostgreSQL is the primary relational database.

The project uses Flyway for version-controlled database migrations.

### Existing database areas

The current migration history includes:

- Users
- Authentication identities
- Clinics
- Clinic memberships
- User profile and photo support

### Planned database areas

Pet Management introduces the following logical entities:

| Entity | Responsibility |
|---|---|
| pet_species | Species reference data |
| pet_breeds | Breed reference data |
| pets | Pet profiles |
| pet_ownerships | Ownership history |
| pet_ownership_transfers | Ownership transfer requests |
| pet_health_entries | Owner-entered health information |
| pet_health_entry_revisions | Health entry history |
| pet_medical_records | Medical records and provenance |
| pet_medical_record_corrections | Clinical correction history |
| pet_vaccinations | Vaccination history |
| pet_vaccination_corrections | Vaccination corrections |
| pet_weight_measurements | Weight history |
| pet_vault_quota_accounts | Owner document quota |
| pet_vault_documents | Pet documents |
| pet_vault_upload_reservations | Upload quota reservations |
| pet_vault_cleanup_jobs | File cleanup processing |
| pet_vault_document_events | Document audit events |
| pet_access_grants | Clinic consent grants |
| pet_access_grant_scopes | Consent categories |
| pet_access_grant_documents | Individually shared documents |

These are approved design entities, not a statement that all corresponding tables have already been created.

### Database principles

- UUID identifiers.
- Foreign-key integrity.
- Explicit constraints.
- Transactional updates for sensitive operations.
- Optimistic concurrency where appropriate.
- Additive Flyway migrations.
- Preservation of historical records.
- No modification of migrations already applied to a database.

## 11. Authentication and Security

Authentication has been implemented using Google Sign-In and backend-issued JWT access tokens.

### Google authentication

The authentication flow uses Google Identity Services.

The backend validates Google identity tokens, including:

- Token signature.
- Issuer.
- Audience.
- Expiration.
- Verified email claim.

The stable Google subject identifier is used to associate the external identity with the application account.

Email address alone is not used to automatically merge accounts.

### JWT authentication

The backend issues RSA-signed JWTs.

Current configuration includes:

- RSA 3072-bit signing key.
- PKCS12 keystore.
- JWT issuer: `https://petclub.local`
- JWT audience: `petclub-api`
- Access token lifetime: 15 minutes.
- JWT identifier (`jti`).
- User UUID as token subject.

The JWT is stored in an HttpOnly cookie by the frontend BFF.

### Security principles

- Stateless backend authentication.
- Server-side token handling.
- Authenticated API endpoints by default.
- Origin validation on sensitive same-origin authentication routes.
- CORS restricted to the configured frontend origin.
- Secrets excluded from version control.
- Resource-level authorization.
- Private file access.
- Explicit consent for future clinic access.

Security requirements will expand as new business domains are introduced.

## 12. File Storage and Data Privacy

The platform will support private file storage for user and pet healthcare documents.

### Existing profile-photo functionality

The User Profiles milestone introduced:

- Private local development storage.
- Random opaque storage references.
- Image content validation.
- JPEG, PNG and WebP input.
- WebP processing.
- Maximum original size of 5 MiB.
- Maximum decoded source size of 40 megapixels.
- Maximum processed dimensions of 2048 × 2048.
- Authenticated retrieval.
- Cleanup and recovery mechanisms.

### Planned Pet Management file handling

Pet Management will reuse the approved image-processing rules while maintaining separate pet-photo storage and cleanup.

The Pet Vault design specifies:

- Private document storage.
- PDF, JPEG, PNG and WebP.
- Maximum document size of 25,000,000 bytes.
- Shared owner quota of 500,000,000 bytes.
- Transactional quota reservations.
- A 30-day document recovery period.
- Quota release only after successful physical deletion.
- Malware scanning before production release.

These Pet Management features are part of the approved design and remain subject to implementation and verification.

## 13. Development Roadmap

Development is divided into controlled milestones.

### Milestone 1 — Foundation

Establish the repository, application structure, development environment and core infrastructure.

**Status:** Complete.

### Milestone 2 — Authentication

Implement:

- Google Sign-In.
- Backend token verification.
- JWT issuance and validation.
- Secure frontend authentication flow.
- Protected dashboard.
- Logout.

**Status:** Complete and accepted.

### Milestone 3 — User Profiles

Implement:

- User profile retrieval and editing.
- Phone number validation.
- Profile photo upload and processing.
- Private photo retrieval.
- Profile photo removal.
- Upload limits and cleanup.
- Profile frontend experience.

**Status:** Complete and accepted on 2026-11-27.

Production release limitations remain documented.

### Milestone 4 — Pet Management

Approved scope:

- Pet profiles.
- Species and breed reference data.
- Primary ownership.
- Ownership transfers.
- Health information.
- Medical records.
- Vaccinations.
- Weight history.
- Pet photos.
- Pet Vault.
- Clinic consent and access control.

Planned implementation phases:

1. Pet foundation.
2. Ownership transfers.
3. Health information.
4. Pet Vault.
5. Clinic access.
6. Verification and closure.

**Status:** Technical design approved and synchronized. Phase 1 implementation is pending its owner-approved implementation checkpoint.

### Milestone 5 — Clinic Management

Planned functionality:

- Clinic registration.
- Clinic profiles.
- Clinic verification.
- Staff management.
- Veterinarian profiles.
- Clinic services.
- Availability management.

**Status:** Planned.

### Milestone 6 — Appointments

Planned functionality:

- Appointment discovery.
- Availability.
- Booking.
- Cancellation.
- Rescheduling.
- Appointment history.
- Clinic scheduling workflows.

**Status:** Planned.

### Milestone 7 — AI Capabilities

Planned functionality:

- AI-assisted pet healthcare information.
- Healthcare history summarization.
- Intelligent reminders.
- Veterinary workflow assistance.
- Other carefully validated AI features.

AI functionality will be designed with appropriate safety and privacy boundaries.

**Status:** Planned.

## 14. Current Implementation Status

The authoritative milestone status is maintained in:

`docs/PROJECT_STATUS.md`

Current high-level summary:

| Area | Status |
|---|---|
| Foundation | Complete |
| Authentication | Complete and accepted |
| User Profiles | Complete and accepted |
| Pet Management design | Approved |
| Pet Management implementation | Not yet completed |
| Clinic Management | Planned |
| Appointments | Planned |
| AI Capabilities | Planned |

Do not interpret an approved design as evidence that the corresponding feature is already implemented.

## 15. Local Development Setup

### Prerequisites

Install the following tools:

| Tool | Version |
|---|---|
| Java JDK | 21 |
| Node.js | 26.x |
| npm | 11.x |
| Git | Required |
| Docker Desktop | Required |
| Docker Compose | Required |

The project currently uses:

- Java Temurin 21.0.13.9
- Node.js 26.13.1
- npm 11.7.0
- Git 2.47.1
- Docker Desktop 29.6.1
- Docker Compose 5.3.0

### Clone the repository

```powershell
git clone <repository-url>
cd vetClub
```

Replace `<repository-url>` with the actual repository URL.

### Configure environment variables

Create the local environment configuration using the safe example file:

```powershell
Copy-Item .env.example .env
```

Configure the required values locally.

Never commit `.env`, private keys, certificates or other secrets.

The frontend may also require a local `.env.local` file. Configure it according to the frontend environment example and authentication documentation.

Do not place private Google client secrets or JWT signing keys in frontend environment variables.

### Start infrastructure

From the repository root:

```powershell
docker compose up -d
```

This starts the configured local infrastructure.

Current host mappings:

| Service | Host |
|---|---|
| PostgreSQL | 127.0.0.1:5433 |
| Redis | 127.0.0.1:6379 |

The PostgreSQL container listens internally on port 5432.

Docker volumes persist database data between container restarts.

To stop services without deleting persisted data:

```powershell
docker compose down
```

**Warning:** Do not use `docker compose down -v` unless you intentionally want to delete the persistent database volumes and have explicitly approved that action.

## 16. Running the Application

### Start the backend

Open a PowerShell terminal:

```powershell
cd backend\petclub-api
```

Run the Spring Boot application:

```powershell
.\mvnw.cmd spring-boot:run
```

The backend uses port:

`8095`

The actual environment variables required by Spring Boot must be configured before starting it. The root `.env` file is not automatically loaded by Spring Boot.

Follow the backend environment configuration and development instructions.

### Start the frontend

Open another terminal:

```powershell
cd frontend\petclub-web
```

Install dependencies:

```powershell
npm install
```

Start the Next.js development server:

```powershell
npm run dev
```

The frontend uses:

`http://localhost:3000`

### Application endpoints

| Component | Local address |
|---|---|
| Frontend | http://localhost:3000 |
| Backend | http://localhost:8095 |
| PostgreSQL | 127.0.0.1:5433 |
| Redis | 127.0.0.1:6379 |

The backend health endpoint should be checked using the health configuration documented in the backend project.

## 17. Testing and Quality Assurance

Testing is performed at multiple levels.

### Backend

The backend uses:

- JUnit.
- PostgreSQL 17 Testcontainers.
- Flyway migration verification.
- Integration testing.
- Security and authorization tests.

Run backend tests:

```powershell
cd backend\petclub-api
.\mvnw.cmd test
```

Build the backend:

```powershell
.\mvnw.cmd package
```

### Frontend

The frontend uses Node.js testing facilities.

Inspect available scripts:

```powershell
npm run
```

Common verification commands, where configured:

```powershell
npm test
npm run lint
npm run build
```

Use the actual scripts defined in `frontend/petclub-web/package.json`.

### Quality requirements

A completed milestone must include:

- Relevant backend tests.
- Relevant frontend tests.
- Database migration verification.
- Type checking.
- Linting.
- Production build verification.
- Security checks appropriate to the feature.
- Manual browser walkthrough.
- Documentation updates.

Only tests that have actually been executed may be reported as passing.

## 18. Database Migrations

Flyway manages database schema changes.

Existing migration files must remain immutable after application.

All new schema changes must be introduced through new additive migrations.

Before introducing a migration:

1. Inspect the existing migration history.
2. Confirm the next available version.
3. Review schema compatibility.
4. Add appropriate constraints and indexes.
5. Run migration integration tests.
6. Verify existing data and functionality remain intact.

Do not manually modify production or development schemas to bypass Flyway.

## 19. Environment Configuration

Environment-specific configuration should remain outside source control.

Typical configuration categories include:

- Database connection.
- Redis connection.
- Google OAuth client ID.
- JWT signing keystore location.
- JWT keystore password.
- Frontend/backend service addresses.
- File storage directories.
- Application environment.
- CORS configuration.

Use `.env.example` as the safe reference for local configuration.

Never publish actual credentials, private keys, keystore passwords, database passwords or access tokens.

## 20. Security Guidelines

Security is a core design requirement.

Developers must:

- Never commit secrets.
- Never expose JWTs to frontend JavaScript.
- Never trust client-supplied ownership identifiers.
- Enforce resource-level authorization in backend services.
- Validate uploaded file contents.
- Use private file storage.
- Avoid public file URLs for private healthcare documents.
- Preserve medical record provenance.
- Record sensitive business operations.
- Protect against unauthorized resource enumeration.
- Use transactional updates for sensitive ownership and quota operations.
- Preserve existing authentication and profile behavior when introducing new features.

Healthcare data must be treated as sensitive information.

## 21. Development Principles

The project follows these engineering principles:

1. **Incremental delivery:** Implement one approved milestone at a time.
2. **Modular monolith:** Keep business domains separated without premature microservices.
3. **Security first:** Authorization and privacy are required from the beginning.
4. **Database integrity:** Use constraints and transactions for important business rules.
5. **API consistency:** Follow existing API versioning and response conventions.
6. **Maintainability:** Keep controllers thin and business logic in services.
7. **Testability:** Verify features through automated tests.
8. **Documentation:** Keep technical designs, requirements and project status synchronized.
9. **Controlled dependencies:** Avoid unnecessary libraries and infrastructure.
10. **Owner acceptance:** Do not move to the next milestone without explicit product-owner acceptance.

## 22. Documentation

The `docs/` directory contains the project's technical and functional documentation.

Important documents include:

| Document | Purpose |
|---|---|
| `docs/PROJECT_STATUS.md` | Authoritative project milestone status |
| `docs/requirements/` | Functional requirements |
| `docs/features/` | Feature-specific technical designs |
| `docs/architecture/ADR/` | Architecture decision records |
| `docs/database/` | Database architecture and migration documentation |

Feature-specific technical designs are the reference for approved business and engineering requirements.

This README provides the overall project introduction and development guide. It does not replace the detailed feature designs.

## 23. Known Limitations and Production Readiness

petClub is under active development.

The following areas require further implementation or verification before production deployment.

### User Profiles

Documented production release blockers include:

- Trusted release-signing-key verification.
- Successful full NVD/OWASP dependency scan.
- Deployment-specific storage review.
- Production security review.
- Backup and recovery policy.
- Ingress request limits.
- Monitoring and operational checks.
- Production concurrency and decoder-safety validation.

User Profiles acceptance does not remove these release blockers.

### Pet Management

The approved design identifies additional production requirements:

- Production private object storage.
- Malware scanning.
- Document and image processing safety.
- Production retention and backup policies.
- Hosting ingress limits.
- Cleanup monitoring and alert delivery.
- Operational recovery procedures.
- Clinic authorization and medical audit review.

### General production readiness

Before release, the platform also requires:

- Complete security review.
- Deployment configuration.
- Logging and monitoring.
- Backup and disaster recovery.
- Performance and load testing.
- Privacy and data-retention review.
- Operational documentation.
- End-to-end browser testing.

Local development functionality must not be represented as production readiness.

## 24. Future Enhancements

Potential future capabilities include:

- Vaccination reminders.
- Appointment reminders.
- Notifications.
- Veterinary clinic discovery.
- Online appointment booking.
- Multi-role workspace switching.
- Advanced healthcare analytics.
- Secure clinic-to-owner communication.
- AI-assisted health record summarization.
- AI-supported veterinary workflows.
- Additional healthcare integrations.

These enhancements are subject to product requirements and separate design approval.

## 25. Contributing and Development Workflow

Development follows a controlled owner-led workflow.

### Roles

**Product Owner**

- Defines requirements.
- Approves business rules.
- Approves technical designs.
- Authorizes implementation.
- Reviews milestone deliverables.
- Accepts completed milestones.

**Implementation Engineer (Codex)**

- Inspects the repository.
- Implements approved designs.
- Writes and executes tests.
- Updates documentation.
- Reports changes and verification results.
- Stops at milestone checkpoints.

**Architecture Partner (ChatGPT)**

- Supports architecture decisions.
- Reviews technical proposals.
- Helps identify design risks.
- Prepares implementation guidance.
- Reviews implementation reports.
- Supports milestone acceptance decisions.

### Standard development lifecycle

```text
Requirements
     |
     v
Technical Design
     |
     v
Product Owner Approval
     |
     v
Implementation Authorization
     |
     v
Incremental Implementation
     |
     v
Automated Testing
     |
     v
Manual Verification
     |
     v
Documentation Update
     |
     v
Owner Review
     |
     v
Milestone Acceptance
     |
     v
Next Milestone
```

Implementation must stop at the agreed checkpoint until the product owner explicitly accepts the work.

### Change management

Changes to approved business rules, architecture, security boundaries, database structure or infrastructure must be presented for review before implementation.

Unrelated existing work must not be overwritten or discarded.

## 26. License

The project license has not yet been specified.

All rights and licensing terms should be defined by the project owner before public distribution.

---

## Project Status

petClub is an actively developed veterinary healthcare platform.

The foundation, authentication and user-profile milestones have been completed and accepted. Pet Management has an approved technical design and is being prepared for incremental implementation. Clinic Management, Appointments and AI Capabilities remain future development milestones.

The long-term goal is to deliver a secure, maintainable and extensible veterinary healthcare ecosystem connecting pet owners and veterinary professionals.

**Built incrementally. Designed for trust. Focused on better pet healthcare.**
