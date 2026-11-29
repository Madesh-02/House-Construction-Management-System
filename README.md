# House Construction Management System

A Java Spring Boot and MySQL web application for organizing residential construction projects. It includes a dashboard, project management, task assignment, expense tracking and project document uploads.

> This is a learning/portfolio project. The current version is intended for local development and demonstration. It does not include production authentication or role-based access control yet. Do not expose it to the public internet with real client data.

## Features

- Dashboard with project, task and budget summaries
- Create, view, update and delete construction projects
- Assign tasks to team members and track priority, due date and status
- Record and update project expenses
- Upload, download and delete project documents (10 MB limit)
- Responsive interface for desktop and mobile
- REST API with request validation and basic error responses
- Sample records are inserted automatically on the first run when the database is empty

## Technology

- Java 17
- Spring Boot 3.4.5
- Spring Web, Spring Data JPA, Jakarta Validation
- MySQL 8+
- HTML, CSS and JavaScript
- Maven

## Requirements

Install Java 17, Maven 3.8+ and MySQL 8 or newer.

## Run locally

1. Create a MySQL user or use your local development account.
2. Open `src/main/resources/application.properties`.
3. Change `spring.datasource.username` and `spring.datasource.password` to match your MySQL setup. Replace `YOUR_MYSQL_PASSWORD` with your actual local password. Do not commit real credentials to GitHub.
4. From the project folder, run:

   ```bash
   mvn spring-boot:run
   ```

5. Open `http://localhost:8080` in your browser.

Spring Boot creates the `house_construction_db` database if it does not exist. Hibernate creates or updates the tables. Sample projects, tasks and expenses are added only when the projects table is empty.

## Build a JAR

```bash
mvn clean package
java -jar target/house-construction-management-1.0.0.jar
```

## Main API endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/dashboard/summary` | Dashboard totals |
| GET, POST | `/api/projects` | List or create projects |
| GET, PUT, DELETE | `/api/projects/{id}` | Read, update or delete a project |
| GET | `/api/tasks` | List tasks |
| GET | `/api/tasks/project/{projectId}` | Tasks for one project |
| POST | `/api/tasks?projectId={id}` | Create a task |
| PUT | `/api/tasks/{id}?projectId={id}` | Update a task |
| DELETE | `/api/tasks/{id}` | Delete a task |
| GET | `/api/expenses` | List expenses |
| POST | `/api/expenses?projectId={id}` | Add an expense |
| PUT | `/api/expenses/{id}?projectId={id}` | Update an expense |
| DELETE | `/api/expenses/{id}` | Delete an expense |
| GET | `/api/documents/project/{projectId}` | List project documents |
| POST | `/api/documents/upload` | Upload a document (`projectId` and `file` form fields) |
| GET | `/api/documents/{id}/download` | Download a document |
| DELETE | `/api/documents/{id}` | Delete a document |

## Database tables

- `projects`
- `construction_tasks`
- `expenses`
- `project_documents`

## Project structure

```text
house-construction-management/
├── docs/
│   └── dashboard-design-reference.png
├── src/
│   ├── main/
│   │   ├── java/com/madesh/construction/
│   │   │   ├── controller/
│   │   │   ├── exception/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   └── HouseConstructionApplication.java
│   │   └── resources/
│   │       ├── static/ (HTML, CSS, JavaScript)
│   │       └── application.properties
│   └── test/
├── pom.xml
└── README.md
```

## Before publishing to GitHub

- Replace the local MySQL password with an environment variable or a local-only configuration file.
- Do not upload the `uploads/` folder or real customer documents.
- Add your own screenshots after running the application. The image in `docs/` is a design reference, not a screenshot of the running system.
- Test create, edit and delete operations with your own sample data.

## Current limitations / future improvements

- Add secure user registration, login and role-based access (admin, project manager and worker).
- Add pagination and more advanced search filters.
- Add automated integration tests using a test database.
- Add audit history and project-wise reporting.
