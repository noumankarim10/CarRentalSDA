# DriveEasy Rentals - Car Rental & Fleet Management System (CRFMS)

Assignment 5 - Software Design & Analysis. Student: Nouman Karim, roll 25P-0653, section BCS-3A.

## Tech stack
| Layer | Tech |
|---|---|
| Backend | Spring Boot 3.3 (Java 21), Spring MVC REST, Spring Data JPA, Spring Security (stateless JWT, BCrypt), Bean Validation, OpenPDF (PDF export) |
| Frontend | React 18 (Vite), React Router, Axios, Bootstrap 5 + React-Bootstrap (responsive 375 px -> desktop) |
| Database | MySQL 8 (`schema.sql` + `seed.sql`, run automatically on start) |
| Build | Maven (`mvn clean package`), npm/Vite |

## Project structure
```
crfms/
├── backend/src/main/java/com/driveeasy/crfms/
│   ├── config/      SecurityConfig, CorsConfig, WebConfig (SPA hosting), BillingProperties
│   ├── security/    JwtUtil, JwtAuthFilter, UserDetailsServiceImpl, AppPrincipal
│   ├── controller/  one REST controller per concern (Auth, Fleet, Admin, Verification, Booking, Driver, Inspection, ...)
│   ├── service/     one service per concern; service/billing/ = Strategy classes, one per billing rule
│   ├── repository/  Spring Data JPA interfaces
│   ├── entity/      JPA entities (inheritance: User, Vehicle, Charge)
│   ├── dto/         request/response records + Bean Validation
│   └── exception/   GlobalExceptionHandler -> { "error": "...", "status": 404 }
├── backend/src/main/resources/  application.yml, schema.sql, seed.sql
├── frontend/src/    api/ (axios + one module per resource), context/AuthContext, components/, pages/<role>/
├── scripts/         smoke_test.py, build_all.sh
├── docker-compose.yml
└── docs/            report generator
```

## How to run (fresh machine: JDK 21, Node 18+, MySQL 8 or Docker)
1. **MySQL** - `docker compose up -d mysql` (DB `crfms`, user `crfms`, password `crfmspass`), or create the same DB/user in a local MySQL/XAMPP.
2. **Backend** - `cd backend && mvn clean package && java -jar target/crfms-backend-0.0.1-SNAPSHOT.jar` (http://localhost:8080; schema + seed run automatically).
3. **Frontend (dev)** - `cd frontend && npm install && npm run dev` -> http://localhost:5173 (Vite proxies `/api` to :8080).
4. Open http://localhost:5173 and log in.

*Production-style single jar:* `scripts/build_all.sh` builds React into `backend/src/main/resources/static` and then the jar, so http://localhost:8080 serves UI + API.
Environment overrides: `DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`, `UPLOAD_DIR`. (The JWT secret in `application.yml` is a demo value - change it for anything real.)

## Demo logins (BCrypt-hashed in seed.sql)
| Role | Email | Password |
|---|---|---|
| Admin | admin@driveeasy.pk | admin123 |
| Branch Staff | staff@driveeasy.pk | staff123 |
| Driver | driver@driveeasy.pk | driver123 |
| Customer (verified, 25 y/o) | nouman@driveeasy.pk | cust123 |
| Fleet Manager | fleet@driveeasy.pk | fleet123 |
| Extra: under-21 customer | young@driveeasy.pk | cust123 |
| Extra: expired licence | expired@driveeasy.pk | cust123 |

## Requirement coverage (12 / 12)
| # | Requirement | Where |
|---|---|---|
| 1 | Auth & roles: signup, login, logout, role access, under-21/expired-licence self-drive block | `AuthController/AuthService`, `SecurityConfig`, `@PreAuthorize`; rule in `VerificationService.assertSelfDriveEligible` |
| 2 | Admin CRUD: branches, users, categories, rental rates | `AdminController/AdminService`; pages `admin/Branches, Users, Categories` |
| 3 | Customer verification: CNIC + licence upload, staff approve/reject, blacklist | `VerificationController/Service`; `customer/Verification`, `staff/VerifyCustomers` |
| 4 | Fleet CRUD; status changes automatically | `VehicleService`; `VehicleStatusService` derives status (never user-editable) |
| 5 | Search (city, branch, dates, category, price, transmission) with live availability; self-drive/with driver; other-branch return fee; simulated deposit; cancel; no double booking | `VehicleService.search`, `BookingService.create` (pessimistic row lock + overlap query, `@Transactional`) |
| 6 | Drivers: assign, view trips, toggle availability | `DriverService`; `driver/*` pages |
| 7 | Pickup: photos, fuel %, odometer, digital agreement (timestamp + user) | `InspectionService.pickup`, `BookingService.acceptAgreement` |
| 8 | Return & billing, deposit deduction, invoice (print / PDF) | `InspectionService.returnVehicle`, `BillingService`, `service/billing/*`, `Invoice.jsx` |
| 9 | Maintenance by km or date, due alerts, history, blocks booking | `MaintenanceService`, `MaintenanceRepository.countBlocking` |
| 10 | In-app notifications (confirmation, pickup/return reminders, late) | `NotificationService`, `SchedulerService` (every minute); UI polls every 20 s |
| 11 | Feedback (1-5) & complaints OPEN -> RESOLVED | `FeedbackService`; `customer/Feedback`, `ComplaintsPage` |
| 12 | Dashboards per role + CSV/PDF reports | `DashboardService`, `ReportService`; `/api/reports/revenue-per-branch?format=csv|pdf` |

**Logout** is enforced server-side: access tokens live 15 min and carry a `jti`; `POST /api/auth/logout` puts the `jti` on a deny-list table and revokes the user's refresh tokens. `POST /api/auth/refresh` rotates refresh tokens.

## Billing rules (configurable under `billing:` in application.yml)
Rent = dailyRate x days actually used (capped at days booked, so an early return gives a refund) · Driver = Rs 1,500 x days · Late = hoursLate x Rs 200 (every started hour) · Fuel = (pickup% - return%)/10 x Rs 280 · Extra km = extraKm x Rs 25 (200 km/day free) · Damage = Rs 5,000 flat · Different-branch return = Rs 2,000 · Deposit = 50% of rent, deducted from the bill. The invoice shows line items, total, deposit paid and "Refund due" or "Balance due".

## Design (SOLID / OOP)
* **Inheritance + polymorphism:** `User` -> Customer/BranchStaff/Driver/FleetManager/Admin (`getRole()`), `Vehicle` -> `Car`, `Charge` -> 7 charge types (`getLabel()`); single-table with discriminator columns.
* **Open/Closed + SRP:** billing is a `ChargeCalculator` strategy per rule; adding a rule = adding one `@Component`.
* **Dependency inversion / modularity:** controllers -> services -> repositories; one service per concern; DTOs separate API from entities.
* **Cohesion/coupling:** `VehicleStatusService`, `AvailabilityService`, `NotificationService` are small shared services used by the booking/inspection/maintenance flows.

## How to verify
Start MySQL + backend on a fresh DB, then `pip install requests && python scripts/smoke_test.py` -> prints `ALL SMOKE TESTS PASSED`. It covers login, RBAC (401/403/400), search, booking, double-booking guard, under-21 block, agreement, pickup, return + every billing line, invoice PDF, driver assignment, maintenance blocking, notifications, feedback, complaints, dashboards, CSV/PDF reports and server-side logout.

## Known limitations / honest notes
* **Not compiled or run in the authoring environment** (no Maven Central / MySQL access there). The frontend builds cleanly (`vite build`); the Java backend and smoke test were written carefully but still need a first `mvn clean package` + run on your machine - fix any compile/runtime issue before recording the demo.
* Entities use `SINGLE_TABLE` (discriminator columns) rather than `JOINED`. `schema.sql` creates tables and `ddl-auto: update` fills any gaps.
* Frontend is JavaScript (JSX) with API modules mirroring the backend DTOs; no separate TypeScript types.
* "Remove vehicle" is a soft delete (history is kept). Users are deactivated, not deleted.
* Refund: rent is billed for days actually used (min 1, max days booked); returning early drops the bill below the 50% deposit and the invoice shows "Refund due".
* Branch staff see all branches (no per-branch scoping). Payment is simulated. Notifications use polling, not SSE.
* [TODO] Group members, GitHub URL and Drive video URL are unknown - fill them into the PDF report.
