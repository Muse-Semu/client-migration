# Client Migration Tool Pro

A professional full-stack application to migrate clients from a "Legacy" system to a "New" system.

## Features
- **Professional UI**: Modern, responsive design using Vuetify 3 with dark/light mode support.
- **Batch Migration**: Select multiple clients and migrate them in one click.
- **Real-time Feedback**: Instant visual confirmation of actions.
- **Full-Stack**: Spring Boot Backend + Vue 3 Frontend.

## Structure
- `backend/`: Spring Boot (Java 17+) REST API
- `frontend/`: Vue 3 + Vuetify Frontend

## How to Run

### Quick Start 


### Manual Start

#### Backend
1. Navigate to `backend` folder.
2. Run `mvn spring-boot:run` (or `.\mvnw.cmd spring-boot:run`).
3. Server runs on `http://localhost:8090`.

#### Frontend
1. Navigate to `frontend` folder.
2. Run `npm install` (first time).
3. Run `npm run dev`.
4. Access UI at `http://localhost:5173`.

## technical Specification
### Backend API
- `GET /api/legacy/clients`: List legacy clients.
- `GET /api/new/clients`: List migrated clients.
- `POST /api/migrate/{id}`: Migrate a single client.
- `POST /api/migrate/batch`: Migrate multiple clients (Body: `["id1", "id2"]`).

### Frontend
- Built with **Vue 3 Composition API**.
- Styled with **Vuetify 3** (Material Design).
- Uses **Axios** for API communication.
