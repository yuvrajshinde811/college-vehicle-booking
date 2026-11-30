# College Vehicle Booking System

**MCA – Advanced Java Programming Mini Project**

A clean, beginner-friendly web application for managing college transport bookings, vehicles, drivers, allocations, and trip records, plus a small independent syllabus demonstration module covering Hibernate, JPA, Spring MVC, and Spring Boot REST APIs.

---

## 1. Architecture & Syllabus Technology Mapping

| Syllabus Area | Where Implemented | Key Concepts Demonstrated |
|---|---|---|
| **JDBC** | `src/main/java/com/college/booking/util/DBConnection.java`, `dao/*.java` | `DriverManager`, `Connection`, `PreparedStatement`, `ResultSet`, `RETURN_GENERATED_KEYS`, explicit JDBC transactions (`setAutoCommit(false)`, `commit()`, `rollback()`) |
| **Servlets & JSP** | `src/main/java/com/college/booking/servlet/*.java`, `filter/AuthFilter.java`, `src/main/webapp/**/*.jsp` | `HttpServlet` lifecycle (`doGet`/`doPost`), `RequestDispatcher`, `HttpSession`, role-based `Filter`, JSTL (`jakarta.tags.core`), JSP fragments (`.jspf`), PBKDF2-SHA256 password hashing |
| **MySQL** | `database/schema.sql`, `database/seed.sql` | 5 normalized relational tables with PK, FK, `UNIQUE`, `CHECK`, `ENUM`, `NOT NULL` constraints |
| **Hibernate (ORM)** | `syllabus-demo/.../hibernate/HibernateVehicleDemo.java`, `hibernate.cfg.xml` | `SessionFactory`, `@Entity` mapping, CRUD (`persist`, `find`, `merge`, `remove`), HQL, JPA/Hibernate Criteria API, first-level `Session` cache |
| **JPA & Spring MVC** | `syllabus-demo/.../repository/VehicleJpaRepository.java`, `service/VehicleService.java`, `controller/VehicleRestController.java` | `JpaRepository`, `@Query` JPQL, IoC & Constructor Dependency Injection (`@Service`), `@RestController`, `@Valid` bean validation, `@RestControllerAdvice` |
| **Spring Boot** | `syllabus-demo/.../SyllabusDemoApplication.java`, `syllabus-demo/postman_collection.json` | `@SpringBootApplication` auto-configuration, embedded Tomcat on port `8082`, RESTful `GET`/`POST`/`PUT`/`DELETE` endpoints, Postman collection |

---

## 2. Project Structure

```text
college-vehicle-booking/
├── database/
│   ├── schema.sql                  # MySQL schema (college_vehicle_booking)
│   ├── seed.sql                    # Sample users, vehicles, drivers, requests, trips
│   └── setup-db.ps1                # Interactive PowerShell DB & db.properties setup
├── docs/
│   ├── PROJECT_REPORT.md           # MCA university project report material
│   └── DEMO_PLAN.md                # 10-minute viva demonstration script
├── src/
│   ├── main/java/com/college/booking/
│   │   ├── dao/                    # UserDao, VehicleDao, DriverDao, RequestDao, TripDao
│   │   ├── filter/                 # AuthFilter (session & role-based access control)
│   │   ├── model/                  # User, Vehicle, Driver, VehicleRequest, Trip
│   │   ├── servlet/                # Login, Logout, Dashboard, Vehicle, Driver, Booking, Allocation, Trip
│   │   └── util/                   # DBConnection, PasswordUtil, WebUtil
│   ├── main/resources/
│   │   └── db.properties.example   # Template for local DB credentials
│   ├── main/webapp/
│   │   ├── assets/css/style.css    # Clean college blue & white UI styles
│   │   ├── login.jsp
│   │   └── WEB-INF/
│   │       ├── web.xml
│   │       └── views/              # Dashboards & management JSPs + shared layout
│   └── test/java/...               # JUnit 5 unit tests (PasswordUtilTest, WebUtilTest)
├── syllabus-demo/                  # Independent Spring Boot + JPA + Hibernate module
│   ├── pom.xml
│   ├── postman_collection.json
│   └── src/...
└── pom.xml
```

---

## 3. Setup & Execution Instructions

### Step 1: Configure MySQL Database
Run the helper script in PowerShell (it prompts securely for your MySQL password, creates `college_vehicle_booking`, loads `seed.sql`, and writes `src/main/resources/db.properties`):

```powershell
cd C:\Users\YUVRAJ\eclipse-workspace-advanced-java\college-vehicle-booking
.\database\setup-db.ps1
```

Alternatively, run `database/schema.sql` and `database/seed.sql` manually in MySQL Workbench or `mysql` CLI, and either:
- Copy `src/main/resources/db.properties.example` to `src/main/resources/db.properties` and set `db.password`, **or**
- Set environment variables `CVB_DB_USER` and `CVB_DB_PASSWORD`.

### Step 2: Build & Run Main Web App (Eclipse + Tomcat 10.1 on Port 8081)
1. In Eclipse (`C:\Users\YUVRAJ\eclipse-workspace-advanced-java`), choose **File -> Import -> Maven -> Existing Maven Projects** and select `college-vehicle-booking`.
2. Right-click `college-vehicle-booking` -> **Run As -> Run on Server** -> choose **My Tomcat server** (configured on port `8081`).
3. Open in browser:
   `http://localhost:8081/college-vehicle-booking/`

### Step 3: Demo Login Accounts (from `database/seed.sql`)

| Role | Username | Password |
|---|---|---|
| **Admin** | `admin` | `admin123` |
| **Staff** | `staff1` | `staff123` |
| **Staff** | `staff2` | `staff123` |
| **Driver** | `driver1` | `driver123` |
| **Driver** | `driver2` | `driver123` |

### Step 4: Run Syllabus Demo Module (Optional, Port 8082)
Set `CVB_DB_PASSWORD` in your terminal, then:

```powershell
cd C:\Users\YUVRAJ\eclipse-workspace-advanced-java\college-vehicle-booking\syllabus-demo
$env:CVB_DB_PASSWORD="YOUR_MYSQL_PASSWORD"
mvn spring-boot:run
```
Import `syllabus-demo/postman_collection.json` into Postman to test `http://localhost:8082/api/vehicles`.

To run the standalone Hibernate `SessionFactory` demo:
```powershell
mvn compile exec:java -Dexec.mainClass="com.college.demo.hibernate.HibernateVehicleDemo"
```
(Or run `HibernateVehicleDemo.java` directly from Eclipse with `CVB_DB_PASSWORD` in Run Configuration -> Environment.)
