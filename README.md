# Hostel Complaint Ticket System

A web application built with Java Servlets, JSP, JDBC, MySQL, HTML, and CSS to track hostel maintenance complaints with automatic ticket numbers, status workflow, and live summary counts.

## Features

- **Add Student**: Register hostel residents (`roll_no`, `name`, `room_no`, `mobile`) with server-side validation for 10-digit mobile numbers and duplicate roll numbers.
- **Raise Complaint**: File maintenance complaints (`Electrical`, `Water`, `Cleaning`, `Other`) with automatic sequential ticket generation (`TKT-0001`, `TKT-0002`, ...), roll-number existence checks, and minimum 10-character description validation.
- **Complaint List & Status Workflow**: Filter complaints by status (`All`, `Open`, `In Progress`, `Closed`). Wardens can update ticket status; closing a ticket automatically sets `closed_on` to today and locks the ticket from further edits.
- **Summary View**: Live counts of `Open`, `In Progress`, `Closed`, and total complaints, plus breakdown by category.
- **Role-Based Access**:
  - **Warden**: Views all complaints, registers students, raises tickets, and updates complaint statuses.
  - **Student**: Signs in with Roll Number + registered 10-digit mobile, raises complaints under their own roll number, and views only their own complaints.
- **Overdue Highlighting**: Complaints remaining `Open` for more than 3 days are highlighted in red.

## Tech Stack

- **Backend**: Java 17+ / Jakarta Servlets 6.0 & JSP (Apache Tomcat 10.1+)
- **Database**: MySQL 8+ with JDBC (`PreparedStatement`)
- **Frontend**: HTML5, CSS3

## Project Structure

```text
hostel-complaint-tracker/
├── pom.xml
├── sql/
│   └── schema.sql
└── src/
    ├── main/
    │   ├── java/com/hostel/
    │   │   ├── dao/          # StudentDAO, ComplaintDAO (JDBC + PreparedStatement)
    │   │   ├── filter/       # AuthFilter (session & role protection)
    │   │   ├── model/        # Student, Complaint
    │   │   ├── servlet/      # Login, Logout, AddStudent, RaiseComplaint, ComplaintList, UpdateStatus, Summary
    │   │   └── util/         # DBConnection, ValidationUtil, HtmlUtil
    │   ├── resources/
    │   │   └── db.properties # MySQL connection settings
    │   └── webapp/
    │       ├── css/style.css
    │       ├── index.jsp
    │       └── WEB-INF/
    │           ├── web.xml
    │           └── jsp/      # login, add-student, raise-complaint, complaints, summary
    └── test/
        └── java/com/hostel/util/ValidationUtilTest.java
```

## Setup & Run

### 1. Create the MySQL Database & Sample Data

Run `sql/schema.sql` in MySQL Workbench or the `mysql` CLI:

```sql
SOURCE sql/schema.sql;
```

This creates the `hostel_complaints` database, the `students` and `complaints` tables, and inserts **8 sample students** and **12 sample complaints** across `Open`, `In Progress`, and `Closed` statuses.

### 2. Configure Database Credentials

Edit `src/main/resources/db.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/hostel_complaints?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
db.username=root
db.password=your_mysql_password
```

*(Alternatively, set `DB_URL`, `DB_USER`, and `DB_PASSWORD` environment variables.)*

### 3. Build & Deploy on Apache Tomcat 10.1+

#### Using Maven

```bash
mvn clean package
```

Copy `target/hostel-complaints.war` into `<TOMCAT_HOME>/webapps/`, start Tomcat, and open:

```text
http://localhost:8080/hostel-complaints/
```

#### Using Eclipse / IntelliJ IDEA

1. Import as an existing Maven Project (or Dynamic Web Project targeting **Apache Tomcat 10.1** and **Java 17/21**).
2. Ensure `mysql-connector-j` is on the deployment assembly / `WEB-INF/lib`.
3. Run the project on the Tomcat server and open `http://localhost:8080/hostel-complaints/`.

> **Note for Tomcat 9 users**: Tomcat 9 uses `javax.servlet.*` instead of `jakarta.servlet.*`. If deploying on Tomcat 9, update the `jakarta.servlet` imports in the servlet/filter classes and `pom.xml` to `javax.servlet`.

## Login Credentials (Demo)

- **Warden**: Username `warden`, Password `warden123` (override via `WARDEN_PASSWORD` env var)
- **Student**: Any registered Roll No + 10-digit mobile from `students` (e.g., `21CS001` / `9876543210`)
