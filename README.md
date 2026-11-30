---
type: Reference
title: VolMy Service
description: Entry point for local use and architecture documentation of the VolMy backend service.
tags: [readme, project, api]
---

# VolMy Service

VolMy Service is a backend service for managing fundraising campaigns and donors. It provides donor and fundraising HTTP operations, workbook import, and lottery requests.

The UI for this service is available in [VolMy Client](https://github.com/andreytkachuk31/vol-my-client).

## Fundraising imports

Workbook imports keep the first occurrence of each exact name, skip names already in the repository, then call `saveAll` once for the new fundraisings. The database enforces name uniqueness; adding that constraint to a database with duplicate names fails during constraint creation.

## Run locally

The Docker image uses the Maven-built application jar. Build it first, then start the API application and PostgreSQL services from the project root:

```sh
mvn package
docker compose up --build
```

Stop the services with `docker compose down`. Run the configured Maven test lifecycle with `mvn test`.

The donor API is available on `http://localhost:8080/donors`, and fundraising resources are available on `http://localhost:8080/fundraisings`.

