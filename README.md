# FileSure – Intelligent Company Search Platform

FileSure is a full-stack company search application designed to help users quickly identify companies using registered names, former names, and company registration numbers.

The platform supports typo-tolerant search, state and company-status filtering, and pagination to make company discovery more accurate and convenient.

## Features

- Search companies by current registered name.
- Search using former company names.
- Search by company registration number.
- Fuzzy matching to handle spelling mistakes.
- State and company-status filters.
- Match-type indicators explaining why a company appeared.
- Company details including registration number, state, incorporation date, paid-up capital, and status.
- Pagination for search results.
- Responsive user interface and clear empty-result handling.

## Technology Stack

### Frontend
- React
- JavaScript
- Axios
- CSS
- Lucide React

### Backend
- Java
- Spring Boot
- Spring Data JPA
- Maven
- PostgreSQL

### Database
- PostgreSQL
- pg_trgm extension for similarity-based text matching.

## Project Structure

```text
FileSure/
├── frontend/
│   ├── public/
│   ├── src/
│   │   ├── api/
│   │   ├── App.js
│   │   ├── App.css
│   │   └── index.js
│   └── package.json
│
├── backend/
│   ├── src/
│   ├── pom.xml
│   └── mvnw
│
├── .gitignore
└── README.md
```

## Running Locally

### Prerequisites
- Java
- Maven
- Node.js and npm
- PostgreSQL

### Backend

Configure the following environment variables:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`

Navigate to the backend directory:

```bash
cd backend
./mvnw spring-boot:run
```

On Windows:

```cmd
mvnw.cmd spring-boot:run
```

### Frontend

Open another terminal:

```bash
cd frontend
npm install
npm start
```

The frontend runs at `http://localhost:3000` and the backend at `http://localhost:8080`.

## Search Implementation

FileSure uses PostgreSQL text-search capabilities and `pg_trgm` similarity functions to identify relevant company records.

Search prioritizes stronger matches, including exact registration numbers, exact company names, and former-name matches, before falling back to typo-tolerant matching.

## Project Status

The core company search functionality has been implemented and tested locally. Deployment is in progress.

## Author

Balaji Katyan
