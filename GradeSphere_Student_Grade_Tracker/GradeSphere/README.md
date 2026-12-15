# GradeSphere — Student Grade Tracker

A Spring Boot + Spring JDBC + MySQL web application for CodeAlpha Java Internship Task 1.

## Features
- Separate student and staff sign-in screens.
- Student sign-in checks the exact name + register number pair.
- Staff CRUD for student records and marks.
- Automatic average, grade, highest/lowest mark and class ranking.
- Responsive dashboard, leaderboard and student result view.
- MySQL persistence; SQL schema included.

## Requirements
Java 17+ (your installed JDK 26 is suitable), Maven 3.9+, MySQL 8+.

## 1. Create database and account
Open MySQL Workbench or PowerShell MySQL client and run `src/main/resources/schema.sql`.
The application connects to database `gradesphere`.

## 2. Configure database
Edit `src/main/resources/application.properties`, or set environment variables:
- `DB_URL` (default `jdbc:mysql://localhost:3306/gradesphere?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata`)
- `DB_USERNAME` (default `root`)
- `DB_PASSWORD` (set your own MySQL password)
- `GRADESPHERE_STAFF_PASSWORD` (default demo password `Grade@123`; change before any real use)

The demo staff login is:
- Username: `staff`
- Password: `Grade@123`

## 3. Run in VS Code / PowerShell
Open this folder in VS Code, open Terminal, then run:
```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="YOUR_MYSQL_PASSWORD"
mvn spring-boot:run
```
Open http://localhost:8080

Alternatively, package with `mvn clean package` and run:
```powershell
java -jar target/gradesphere-1.0.0.jar
```

## Student access
Staff must create a student record first. Students sign in with the exact full name and register number saved by staff.

## Security note
This internship/demo starter uses a session role check and a configurable shared staff password. For production, replace this with individual staff accounts, password hashing, CSRF protection, HTTPS, rate limiting and an audited authorization model. Student login uses name + register number as requested, which is not strong authentication for sensitive real-world records.

## API overview
- `POST /api/auth/student`
- `POST /api/auth/staff`
- `POST /api/auth/logout`
- `GET /api/students` (staff)
- `POST /api/students` (staff)
- `PUT /api/students/{id}` (staff)
- `DELETE /api/students/{id}` (staff)
- `GET /api/dashboard` (staff)
- `GET /api/me` (student)
- `GET /api/me/rank` (student)

Schema initializes automatically on startup through `schema.sql`.
