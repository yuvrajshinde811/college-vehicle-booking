# 10-Minute University Evaluation Demonstration Plan

**URL:** `http://localhost:8081/college-vehicle-booking/`  
**Optional REST Demo URL:** `http://localhost:8082/api/vehicles` (Postman collection: `syllabus-demo/postman_collection.json`)

---

### 1. Introduction (1 minute)
- Introduce the project title: **College Vehicle Booking System**.
- Explain the three user roles (**Staff**, **Admin**, **Driver**) and why colleges need centralized booking instead of paper registers.

### 2. Problem Statement & Objectives (1 minute)
- Highlight key problems solved: tracking approval status, preventing overlapping vehicle/driver double-booking, and keeping trip completion records.

### 3. Architecture & Technology Stack (1 minute)
- Show the Eclipse project structure (`model`, `dao`, `servlet`, `filter`, `util`, `WEB-INF/views`).
- Explain why the main app uses **Servlets + JSP + JDBC + MySQL** on **Tomcat 10.1 (port 8081)**, and how `syllabus-demo` demonstrates **Hibernate, JPA, Spring MVC, and Spring Boot** on **port 8082**.

### 4. Staff Booking Demonstration (2 minutes)
1. Login as **`staff1` / `staff123`**.
2. Show **Staff Dashboard** summary cards.
3. Open **New Booking Request**, enter destination, future date/time, passenger count (e.g., `6`), and purpose -> Submit.
4. Show **My Booking Requests** displaying `PENDING` status.
5. Logout.

### 5. Admin Approval & Allocation (2 minutes)
1. Login as **`admin` / `admin123`**.
2. Show **Admin Dashboard** statistics.
3. Open **Vehicles** and **Drivers** pages to demonstrate adding/updating availability.
4. Open **Booking Requests**, approve the staff request submitted in Step 4.
5. Open **Allocate Vehicle & Driver**, select the approved request, choose a vehicle with capacity >= 6 (note capacity check!) and an available driver -> Click **Allocate & Schedule Trip**.
6. Optionally demonstrate overlap prevention by trying to allocate the same driver/vehicle to another request within 2 hours.
7. Logout.

### 6. Driver Trip Management (1 minute)
1. Login as **`driver1` / `driver123`**.
2. Show **Driver Dashboard** and open **Assigned & Past Trips**.
3. Update the `SCHEDULED` trip to **`IN_PROGRESS`**, then update to **`COMPLETED`** with distance (e.g., `18.5` km).
4. Logout and briefly show **My Trip History** as `staff1` or **Admin Dashboard** updated completed trip count.

### 7. Database & Advanced Java Concepts (1 minute)
- Show `database/schema.sql` (5 normalized tables with FK & UNIQUE constraints).
- Point out `DBConnection.java` (env-var config), `PasswordUtil.java` (PBKDF2-SHA256), `AuthFilter.java` (role checks), and `TripDao.java` (JDBC transaction + overlap SQL).
- Briefly show `VehicleRestController.java` + Postman `GET /api/vehicles` and `HibernateVehicleDemo.java`.

### 8. Conclusion (1 minute)
- Summarize key takeaways, testing performed, and future enhancements (notifications, PDF trip reports).
