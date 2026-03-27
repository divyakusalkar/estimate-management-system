# Project Documentation Report

## Estimate Management System

**Student Name:** Divya Kusalkar

**Education:** Bachelor of Engineering in Computer Engineering

**Project Type:** Internship Capstone Project

**Prepared On:** 27 March 2026

## 1. Executive Summary

The Estimate Management System is a full-stack business application designed to manage estimate records and service-level cost calculations. The system provides a clean workflow for creating estimates, attaching multiple services, viewing totals, and managing records through a responsive dashboard.

The project was implemented with a React frontend, a Spring Boot backend, and a MySQL database. It follows a layered architecture that separates presentation, business logic, and persistence concerns, which makes the application easier to maintain and extend.

## 2. Project Objective

The main objective of this project is to provide a structured estimate tracking platform that can:

- Create and maintain estimate records
- Add multiple services to a single estimate
- Calculate line-item and total estimate costs automatically
- Support search, filtering, pagination, update, and deletion
- Present estimate data in a simple and responsive user interface

## 3. Functional Scope

The system includes the following core functions:

- Estimate creation with validation
- Estimate editing and updating
- Estimate deletion with confirmation
- Paginated listing of estimates
- Search by chain ID or brand name
- Date-range filtering
- Automatic service cost calculation
- Total estimate cost calculation
- Error handling and user feedback

## 4. Technology Stack

### Frontend

- React 19
- Vite
- React Router
- Axios
- Tailwind CSS

### Backend

- Spring Boot 3.5.13
- Spring Web
- Spring Data JPA
- Spring Validation
- Lombok

### Database

- MySQL 8+

### Build and Tooling

- Maven
- npm
- Git
- GitHub CLI

## 5. System Architecture

The application follows a layered architecture:

```text
React UI
  ↓
REST API Calls
  ↓
Controller Layer
  ↓
Service Layer
  ↓
Repository Layer
  ↓
MySQL Database
```

This separation ensures that user interface logic, business rules, and database access are handled independently.

## 6. Backend Design

The backend is implemented in Spring Boot and exposes REST endpoints for all major estimate operations. The main components are:

- Controller layer for handling HTTP requests
- Service layer for business logic and validation
- Repository layer for persistence access through JPA
- DTO layer for request and response models
- Exception handling layer for standardized error responses

The backend also includes validation annotations, structured API responses, pagination support, and CORS configuration for frontend integration.

## 7. Frontend Design

The frontend is built with React and Vite. It uses modular components for the dashboard, estimate form, alerts, confirmation dialogs, loading states, pagination, and application layout.

The UI supports:

- Dashboard listing and navigation
- Estimate create and edit forms
- Inline validation feedback
- Search and filter controls
- Confirmation dialogs for destructive actions
- Responsive layout behavior across screen sizes

## 8. Database Design

The data model is centered on two related tables:

- `estimates` - Stores the main estimate record
- `estimate_services` - Stores individual service line items linked to an estimate

The schema uses a one-to-many relationship so each estimate can have multiple services. Totals are calculated from the service rows and stored with the estimate for efficient retrieval.

## 9. API Summary

The backend exposes the following primary endpoints:

- `GET /api/estimates`
- `GET /api/estimates/search`
- `GET /api/estimates/filter`
- `GET /api/estimates/{id}`
- `POST /api/estimates`
- `PUT /api/estimates/{id}`
- `DELETE /api/estimates/{id}`

The API returns JSON responses in a consistent envelope format so the frontend can handle success and error states predictably.

## 10. Key Implementation Notes

- Form validation is enforced on both frontend and backend
- Costs are computed at the service level and estimate level
- Pagination reduces load when the estimate list grows
- Global exception handling improves API consistency
- CORS settings allow local frontend-backend integration during development

## 11. Outcome

The completed project provides a functional estimate management workflow suitable for internship evaluation and demonstration. It shows end-to-end full-stack application development across UI design, API development, database modeling, and validation-driven business logic.

## 12. Conclusion

The Estimate Management System demonstrates a practical implementation of enterprise-style CRUD operations with structured data handling and a modern frontend experience. It is a strong capstone project because it combines application architecture, database design, and user-focused functionality in a single solution.