# Estimate Management System

Internship capstone project by Divya Kusalkar

**Education:** Bachelor of Engineering in Computer Engineering

The Estimate Management System is a full-stack web application for creating, managing, searching, filtering, and deleting estimates with line-item service costing. It combines a React 19 frontend, a Spring Boot backend, and a MySQL database to deliver a responsive estimate workflow for sales or operations teams.

## Overview

The application supports estimate records with fields such as chain ID, group name, brand name, zone name, delivery date, delivery details, and multiple services per estimate. Each service line calculates its own total, and the estimate total is computed automatically.

## Key Features

- Create, update, view, search, filter, and delete estimates
- Add multiple services per estimate with automatic cost calculation
- Paginated dashboard with sorting and search support
- Validation-driven forms and structured API responses
- Global exception handling on the backend
- Responsive React UI built with reusable components
- MySQL-backed persistence with JPA repositories

## Technology Stack

- Frontend: React 19, Vite, React Router, Axios, Tailwind CSS
- Backend: Spring Boot 3.5.13, Spring Web, Spring Data JPA, Validation, Lombok
- Database: MySQL 8+
- Tooling: Maven, npm, Git, GitHub CLI

## Project Structure

```text
Estimate Management System/
├── backend/
├── frontend/
├── docs/
├── PROJECT_SUMMARY.md
├── IMPLEMENTATION_CHECKLIST.md
└── README.md
```

## Architecture

```text
React Frontend
    ↓
REST API
    ↓
Spring Boot Controller
    ↓
Service Layer
    ↓
JPA Repository Layer
    ↓
MySQL Database
```

## Main API Capabilities

- `GET /api/estimates` - List estimates with pagination
- `GET /api/estimates/search` - Search by chain ID or brand name
- `GET /api/estimates/filter` - Filter by date range
- `GET /api/estimates/{id}` - Get a single estimate
- `POST /api/estimates` - Create a new estimate
- `PUT /api/estimates/{id}` - Update an estimate
- `DELETE /api/estimates/{id}` - Delete an estimate

## Setup

### Prerequisites

- Java 21
- Maven 3.8+
- Node.js 16+
- MySQL 8+

### Backend

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

### Frontend

```bash
cd frontend
npm install
npm run dev
```

### Database

Run the SQL script at `docs/database_schema.sql` to create the schema before starting the application.

## Documentation

- `PROJECT_SUMMARY.md` - High-level project summary
- `IMPLEMENTATION_CHECKLIST.md` - Feature checklist
- `docs/SETUP.md` - Full setup instructions
- `docs/API_REFERENCE.md` - API details
- `docs/DEVELOPMENT_GUIDE.md` - Development reference
- `docs/QUICK_START.md` - Fast startup guide

## Author

Divya Kusalkar

Bachelor of Engineering in Computer Engineering

Internship Capstone Project