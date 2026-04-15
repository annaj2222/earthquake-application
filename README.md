# Earthquake Application Documentation

Small full-stack application for fetching, filtering, storing and visualizing recent earthquake data from the USGS GeoJSON feed.

## Tech stack

- Backend: Java 17, Spring Boot, Spring Data JPA
- Database: PostgreSQL
- Frontend: React + Vite
- Tests: JUnit 5, Mockito, H2 for integration-style service tests

## Project structure

- `src/main/java` - Spring Boot backend
- `src/main/resources` - Backend configuration
- `frontend` - React frontend

## Prerequisites

- Java 17
- Node.js 18+ and npm
- PostgreSQL running locally

## Database setup

The backend expects a local PostgreSQL instance with these default values:

- database: `postgres`
- username: `postgres`
- password: `postgres`
- port: `5432`

These values are configured in [src/main/resources/application.properties](src/main/resources/application.properties).

If your local PostgreSQL setup is different, update:

- `spring.datasource.url`
- `spring.datasource.username`
- `spring.datasource.password`

## How to run the backend

From the project root:

```bash
./mvnw.cmd spring-boot:run
```

The backend starts on:

```text
http://localhost:8080
```

## How to run the frontend in development

Start the backend first, then in a second terminal:

```bash
cd frontend
npm install
npm run dev
```

The frontend dev server starts on:

```text
http://localhost:5173
```

The Vite dev server proxies `/api` requests to the Spring Boot backend.

## How frontend and backend are connected

- In development:
  - React runs through Vite on port `5173`
  - API requests go to the backend through the Vite proxy
- In packaged mode:
  - Maven builds the React app automatically
  - frontend assets are copied into the Spring Boot static resources
  - Spring Boot serves the built frontend directly

## Build the full application

From the project root:

```bash
./mvnw.cmd package
```

This command:

1. runs backend tests
2. installs frontend dependencies
3. builds the React frontend
4. copies the frontend build into the Spring Boot package
5. creates the final runnable jar

## Run the packaged application

After packaging:

```bash
java -jar target/earthquake-application-0.0.1-SNAPSHOT.jar
```

## API endpoints

- `POST /api/earthquakes/fetch` - fetch latest USGS data, filter it and store it
- `GET /api/earthquakes` - return all stored earthquakes
- `GET /api/earthquakes/filter/magnitude?minMagnitude=2.0` - filter by magnitude
- `GET /api/earthquakes/filter/time?after=2026-04-15T12:00:00Z` - filter by time
- `GET /api/earthquakes/filter?minMagnitude=3.0&after=2026-04-15T12:00:00Z` - combined filter
- `DELETE /api/earthquakes/{id}` - delete one earthquake record

## Implemented functionality

- Fetches latest earthquake data from the public USGS GeoJSON API
- Parses relevant fields from the response
- Filters records with magnitude greater than `2.0`
- Filters records after a given time
- Deletes old stored records before saving newly fetched data
- Allows deleting a specific earthquake record
- Displays data in a frontend table view
- Includes a simple coordinate-based visualization for earthquake locations
- Handles API failures, null values and invalid payload entries

## Assumptions made

- The assignment feed is the USGS `all_hour.geojson` endpoint
- Only earthquakes with magnitude greater than `2.0` should be persisted when using the fetch operation
- A simple custom SVG location visualization is sufficient for the optional map requirement
- Local PostgreSQL is available for normal application execution

## Optional improvements implemented

- Dedicated React frontend in a separate `frontend` folder
- Automatic frontend build integration inside the Maven package lifecycle
- Custom UI dashboard with filtering, status messages and delete actions
- Combined backend filter endpoint for magnitude and time
- Service integration tests using a real in-memory test database

## Testing

Run all backend tests:

```bash
./mvnw.cmd test
```

Current test coverage includes:

- Spring Boot context loading
- service unit tests with mocked dependencies
- service integration-style tests with Spring context + H2 database

## Notes

- The frontend can be further extended with pagination, sorting and a real map library such as Leaflet.
- For production deployment, secrets should be moved out of `application.properties` and managed through environment variables.
