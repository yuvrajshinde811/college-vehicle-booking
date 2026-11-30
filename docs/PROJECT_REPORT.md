# COLLEGE VEHICLE BOOKING SYSTEM
## MCA – Advanced Java Programming Mini Project Report

---

## Certificate

> This is to certify that the mini-project entitled **"College Vehicle Booking System"** submitted by **[Student Name]** (Roll No: **[Roll Number]**) in partial fulfillment of the requirements for the degree of **Master of Computer Applications (MCA)** in **Advanced Java Programming** during the academic year **2026–2027** is a bonafide record of work carried out under my guidance.
>
> **Project Guide:** [Guide Name]  
> **Head of Department:** [HOD Name]  
> **Date:** [Submission Date]

---

## Declaration (with AI-Assistance Disclosure)

I hereby declare that the mini-project **"College Vehicle Booking System"** is submitted as part of my MCA Advanced Java Programming coursework.

**AI-Assistance Disclosure:** In accordance with university transparency rules, I disclose that AI coding assistance was used during this project for structuring the Maven project layout, generating boilerplate DAO/Servlet/JSP templates, drafting unit tests, and organizing documentation. All source code, SQL schemas, and architectural decisions have been reviewed, understood, and verified by me for demonstration and viva explanation.

**[Student Name]**  
**Roll No:** [Roll Number]

---

## Abstract

The **College Vehicle Booking System** is a role-based web application developed in Java using **Jakarta Servlets, JSP, JDBC, and MySQL** (running on **Apache Tomcat 10.1**), accompanied by a focused **Hibernate, JPA, Spring MVC, and Spring Boot** demonstration module. The application streamlines college vehicle reservations by allowing **Staff** members to submit transport requests and track allocations, **Admins** to review requests, manage vehicles and drivers, and assign trips with overlap prevention, and **Drivers** to view assigned schedules and update trip progress.

---

## 1. Introduction

### 1.1 Background and Motivation
Colleges frequently arrange official transportation for faculty meetings, university visits, student industrial tours, and administrative work. Managing requests through paper forms, phone calls, or spreadsheets often causes scheduling conflicts, unclear approval status, and unrecorded trip logs.

### 1.2 Problem Statement
Manual coordination between faculty, transport administrators, and drivers lacks centralized visibility, makes checking vehicle/driver availability error-prone, and does not prevent double-booking of vehicles or drivers on overlapping schedules.

### 1.3 Objectives
1. Provide a simple web portal supporting three roles: **Staff**, **Admin**, and **Driver**.
2. Digitize booking request submission, approval/rejection, and status tracking.
3. Maintain vehicle and driver records with real-time availability status.
4. Enforce conflict-free allocation inside database transactions.
5. Track trip lifecycle (`SCHEDULED` -> `IN_PROGRESS` -> `COMPLETED` / `CANCELLED`) and trip history.
6. Demonstrate core Advanced Java syllabus concepts cleanly without unnecessary complexity.

### 1.4 Scope and Limitations
- **Scope:** Role-based login with PBKDF2 password hashing, vehicle/driver CRUD, booking workflow, overlap-checked trip allocation, trip status management, and a standalone Spring Boot/JPA/Hibernate REST demonstration module.
- **Limitations:** Single-campus fleet assumptions; fixed 2-hour overlap buffer for trip conflict detection; no automated email/SMS notifications or GPS tracking.

---

## 2. System Analysis and Requirements

### 2.1 Existing vs. Proposed System
- **Existing System:** Paper/verbal requests, manual registers, no automated overlap checks, difficult trip history retrieval.
- **Proposed System:** Centralized MySQL-backed web application with role-based dashboards, transaction-safe allocation, and clear audit tables.

### 2.2 Functional Requirements
- **Staff:** Login/logout, view personal summary dashboard, submit booking request, view request status and allocated vehicle/driver, view trip history.
- **Admin:** Login/logout, view booking statistics, approve/reject pending requests, add/edit/filter vehicles and drivers, allocate available vehicle + driver to approved requests, view/update trip records.
- **Driver:** Login/logout, view assigned trips, start and complete trips (with optional distance in km), view completed trips.

### 2.3 Non-Functional Requirements
- Secure password storage (`PBKDF2WithHmacSHA256` with random 16-byte salt).
- Session protection and role-based route authorization (`AuthFilter`).
- Externalized database credentials (`CVB_DB_PASSWORD` / `db.properties`, excluded from Git).
- Clean, responsive desktop/laptop UI using HTML5, CSS3, and JSP.

---

## 3. Technology Stack & System Architecture

### 3.1 Technology Stack
- **Language:** Java (JDK 25.0.2, compiled with `--release 21`)
- **Web Tier:** Jakarta Servlet API 6.0, JSP, JSTL 3.0, HTML5, CSS3
- **Database Access:** JDBC (`mysql-connector-j` 9.1.0)
- **Database:** MySQL Community Server 8.0.45
- **Application Server:** Apache Tomcat 10.1.59 (HTTP port `8081`)
- **Build Tool:** Apache Maven 3.10.1
- **Syllabus Demonstration Module:** Hibernate ORM 6.6, Spring Boot 3.4.2, Spring MVC, Spring Data JPA, Postman

### 3.2 System Architecture

```mermaid
flowchart LR
    Browser["Web Browser (JSP / HTML5 / CSS3)"] -->|HTTP :8081| Filter["AuthFilter (Session & Role Check)"]
    Filter --> Servlets["Servlets (Login, Dashboard, Vehicle, Driver, Booking, Allocation, Trip)"]
    Servlets --> DAOs["JDBC DAOs (PreparedStatement & Transactions)"]
    DAOs --> MySQL[("MySQL 8.0: college_vehicle_booking")]
    Postman["Postman / REST Client"] -->|HTTP :8082| SpringBoot["Spring Boot REST API (syllabus-demo)"]
    SpringBoot --> JPA["Spring Data JPA / Hibernate"]
    JPA --> MySQL
```

---

## 4. Database Design

### 4.1 ER Diagram

```mermaid
erDiagram
    USERS ||--o{ VEHICLE_REQUESTS : submits
    USERS ||--o| DRIVERS : "links account"
    VEHICLE_REQUESTS ||--o| TRIPS : "allocated as"
    VEHICLES ||--o{ TRIPS : "assigned to"
    DRIVERS ||--o{ TRIPS : "drives"

    USERS {
        int user_id PK
        varchar username UK
        varchar password_hash
        varchar full_name
        varchar email UK
        varchar department
        enum role
        boolean active
    }
    VEHICLES {
        int vehicle_id PK
        varchar vehicle_number UK
        varchar vehicle_model
        varchar vehicle_type
        int seating_capacity
        enum availability_status
    }
    DRIVERS {
        int driver_id PK
        int user_id FK
        varchar driver_name
        varchar phone_number
        varchar license_number UK
        enum availability_status
    }
    VEHICLE_REQUESTS {
        int request_id PK
        int staff_id FK
        varchar destination
        date travel_date
        time travel_time
        varchar purpose
        int passenger_count
        enum request_status
        varchar admin_remarks
    }
    TRIPS {
        int trip_id PK
        int request_id FK
        int driver_id FK
        int vehicle_id FK
        datetime start_time
        datetime end_time
        decimal distance_km
        enum trip_status
    }
```

### 4.2 Data Dictionary
1. **`users`**: `user_id` (PK, AUTO_INCREMENT), `username` (UNIQUE, NOT NULL), `password_hash` (NOT NULL), `full_name` (NOT NULL), `email` (UNIQUE, NOT NULL), `department` (NULL), `role` (`STAFF|ADMIN|DRIVER`, NOT NULL), `active` (BOOLEAN, DEFAULT TRUE), `created_at` (TIMESTAMP).
2. **`vehicles`**: `vehicle_id` (PK), `vehicle_number` (UNIQUE, NOT NULL), `vehicle_model` (NOT NULL), `vehicle_type` (NOT NULL), `seating_capacity` (INT, CHECK > 0), `availability_status` (`AVAILABLE|IN_USE|MAINTENANCE`), `created_at`.
3. **`drivers`**: `driver_id` (PK), `user_id` (FK -> `users.user_id`, UNIQUE, NULL), `driver_name` (NOT NULL), `phone_number` (NOT NULL), `license_number` (UNIQUE, NOT NULL), `availability_status` (`AVAILABLE|ON_TRIP|UNAVAILABLE`), `created_at`.
4. **`vehicle_requests`**: `request_id` (PK), `staff_id` (FK -> `users.user_id`, NOT NULL), `destination` (NOT NULL), `travel_date` (DATE, NOT NULL), `travel_time` (TIME, NOT NULL), `purpose` (NOT NULL), `passenger_count` (INT, CHECK > 0), `request_status` (`PENDING|APPROVED|REJECTED`), `admin_remarks` (NULL), `created_at`.
5. **`trips`**: `trip_id` (PK), `request_id` (FK -> `vehicle_requests.request_id`, UNIQUE, NOT NULL), `driver_id` (FK -> `drivers.driver_id`), `vehicle_id` (FK -> `vehicles.vehicle_id`), `start_time` (DATETIME), `end_time` (DATETIME), `distance_km` (DECIMAL(8,2)), `trip_status` (`SCHEDULED|IN_PROGRESS|COMPLETED|CANCELLED`), `created_at`.

---

## 5. Key Implementation Details

### 5.1 JDBC Implementation
- `DBConnection.java` loads `com.mysql.cj.jdbc.Driver` and reads credentials from environment variables (`CVB_DB_URL`, `CVB_DB_USER`, `CVB_DB_PASSWORD`) or `db.properties`.
- All 5 DAOs (`UserDao`, `VehicleDao`, `DriverDao`, `RequestDao`, `TripDao`) use `PreparedStatement` and `try-with-resources` to prevent SQL injection and connection leaks.
- `TripDao.allocateTrip()` and `TripDao.updateTripStatus()` use explicit JDBC transactions (`conn.setAutoCommit(false)`, `FOR UPDATE` row locks, `conn.commit()`, `conn.rollback()`).

### 5.2 Servlet and JSP Implementation
- `AuthFilter` intercepts all requests (`@WebFilter("/*")`), redirects unauthenticated sessions to `/login`, and returns HTTP `403` when a user accesses another role's route.
- `LoginServlet` verifies PBKDF2 password hashes and replaces the HTTP session (`session.invalidate()` -> `getSession(true)`) to prevent session fixation.
- JSP views under `/WEB-INF/views/` use JSTL (`<c:forEach>`, `<c:if>`, `<c:choose>`, `<c:out>`) and shared layout fragments (`layout-top.jspf`, `layout-bottom.jspf`).

### 5.3 JPA, Spring MVC, Spring Boot, and Hibernate Implementation (`syllabus-demo`)
- `VehicleEntity.java` maps the `vehicles` table with Jakarta Persistence annotations (`@Entity`, `@Table`, `@Id`, `@GeneratedValue`) and Bean Validation (`@NotBlank`, `@Min`, `@Pattern`).
- `VehicleJpaRepository.java` extends `JpaRepository<VehicleEntity, Integer>` with custom `@Query` JPQL queries.
- `VehicleService.java` and `VehicleRestController.java` demonstrate Spring IoC/Dependency Injection, `GET`/`POST`/`PUT`/`DELETE` REST endpoints, and `@RestControllerAdvice` global error handling.
- `HibernateVehicleDemo.java` demonstrates native Hibernate `SessionFactory`, CRUD (`persist`, `find`, `merge`, `remove`), HQL, Criteria API, and first-level `Session` caching.

---

## 6. Testing and Verification (Actual Recorded Results)

1. **Main Application Build & Unit Tests (`mvn clean test package`):**
   - Compiled 22 main Java source files and 2 test files (`--release 21`).
   - `PasswordUtilTest`: 2/2 passed (random-salt PBKDF2 round-trip verification and empty password guard).
   - `WebUtilTest`: 2/2 passed (positive integer parsing and non-blank input validation).
   - Packaged `target/college-vehicle-booking.war` (`BUILD SUCCESS`).
2. **Syllabus Demo Build & Spring MVC MockMvc Tests (`mvn clean test package`):**
   - Compiled 8 main Java source files and 1 test class (`VehicleRestControllerTest`).
   - `VehicleRestControllerTest`: 4/4 passed (`GET /api/vehicles`, 404 via `GlobalExceptionHandler`, 400 validation error on invalid JSON, 201 creation).
   - Packaged `syllabus-demo/target/syllabus-demo-1.0.0.jar` (`BUILD SUCCESS`).
3. **Tomcat 10.1.59 WAR Deployment Verification:**
   - Deployed `college-vehicle-booking.war` to Tomcat 10.1.59 on port `8081`:
     - `GET /college-vehicle-booking/login` -> HTTP `200` (login form rendered)
     - `GET /college-vehicle-booking/assets/css/style.css` -> HTTP `200`
     - `GET /college-vehicle-booking/dashboard` (unauthenticated) -> HTTP `302` redirect to `/college-vehicle-booking/login`
4. **Live MySQL Workflow Testing:**
   - Pending local MySQL password configuration (`setup-db.ps1` / `CVB_DB_PASSWORD`). Once database credentials are configured by the student, execute the end-to-end manual checklist in `docs/DEMO_PLAN.md` and capture UI + MySQL table screenshots for submission.

---

## 7. Build and Deployment

1. Run `.\database\setup-db.ps1` to initialize `college_vehicle_booking` in MySQL 8.0 and generate local `db.properties`.
2. Import `college-vehicle-booking` as an Existing Maven Project in Eclipse.
3. Run on `My Tomcat server` (Tomcat 10.1, port `8081`) at `http://localhost:8081/college-vehicle-booking/`.
4. Optionally run `syllabus-demo` (`mvn spring-boot:run`) on port `8082` and test endpoints with `syllabus-demo/postman_collection.json`.

---

## 8. Conclusion and Future Scope
The **College Vehicle Booking System** meets the academic and operational objectives of an MCA Advanced Java mini-project by combining clean Servlet/JSP/JDBC architecture with focused Hibernate, JPA, Spring MVC, and Spring Boot demonstrations. Future enhancements include email notifications on request approval, printable trip log PDFs, and fuel/maintenance expense tracking.

---

## 9. References
- Jakarta Servlet 6.0 & Jakarta Server Pages 3.1 Specifications
- Apache Tomcat 10.1 Documentation
- MySQL 8.0 Reference Manual & Connector/J Documentation
- Spring Boot 3.4 & Spring Data JPA Reference Documentation
- Hibernate ORM 6.6 User Guide

---

## Annexure: Repository Structure
See Section 2 of `README.md` for the complete directory layout.
