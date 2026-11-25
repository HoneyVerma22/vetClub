
# ADR-001: Local Database and Infrastructure

## Status
Accepted

## Context
petClub requires a relational database and supporting
infrastructure for local development.

## Decision
- PostgreSQL 17 is the primary relational database.
- Redis 7.4 is used for future caching and background jobs.
- Docker Compose manages local infrastructure.
- PostgreSQL is exposed on host port 5433.
- PostgreSQL listens on container port 5432.
- Redis is exposed on host port 6379.

## Rationale
Port 5432 was unavailable on the Windows host.
Using 5433 avoids interfering with existing services.

## Consequences
- Spring Boot connects to localhost:5433.
- PostgreSQL retains its standard internal port.
- Local development services can be started using
  docker compose up -d.
