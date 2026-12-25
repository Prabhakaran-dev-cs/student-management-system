# Student Management System

A console-based Student Management System developed using **Core Java, Object-Oriented Programming (OOP), JDBC, and MySQL**. The project focuses on building a structured Java application with a layered architecture, database connectivity, and maintainable code organization.

## Overview

The Student Management System is designed to manage essential academic information within a college environment.

It provides a foundation for managing students, teachers, departments, courses, semesters, teaching assignments, and student enrollments through a Java application connected to a MySQL database.

The project uses JDBC for database operations and Maven for dependency management and build automation.

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 25 | Core application development |
| Maven | Build and dependency management |
| JDBC | Database connectivity |
| MySQL | Relational database |
| MySQL Connector/J | JDBC driver |
| Git & GitHub | Version control |

## Architecture

The application follows a layered architecture to separate responsibilities and improve maintainability.

| Layer | Responsibility |
|---|---|
| Model | Represents application entities |
| Enums | Defines predefined application values |
| DAO | Defines database operation contracts |
| DAO Implementation | Implements database operations using JDBC |
| Service | Handles application-level business logic |
| Util | Provides database connection and utility functionality |
| Exception | Handles application-specific exceptions |
| Main | Application entry point |

### Database Design

The project uses a relational MySQL database named `student_management_system`.

The database currently contains nine tables:

| Table | Description |
|---|---|
| `students` | Stores student information |
| `teachers` | Stores teacher information |
| `departments` | Stores department details |
| `addresses` | Stores address information |
| `courses` | Stores course details |
| `semesters` | Stores academic semester information |
| `enrollments` | Manages student course enrollments |
| `teaching_assignments` | Maps teachers to courses and semesters |
| `users` | Stores user account-related information |

The schema uses primary keys, foreign keys, unique constraints, and check constraints to maintain data integrity.

## Project Structure

```text
student-management-system/
│
├── pom.xml
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── college/
│       │           └── sms/
│       │               ├── model/
│       │               ├── enums/
│       │               ├── dao/
│       │               ├── dao/impl/
│       │               ├── service/
│       │               ├── util/
│       │               ├── exception/
│       │               └── Main.java
│       │
│       └── resources/
│           ├── db.properties.example
│           └── sql/
│               ├── schema.sql
│               └── data.sql
│
└── README.md
```

## Prerequisites

Make sure the following tools are installed:

- JDK 25 or compatible Java 25 installation
- Apache Maven
- MySQL Server 8.0.16 or later
- Git

Verify your installations:

```bash
java -version
mvn -version
mysql --version
```

## Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/Prabhakaran-dev-cs/student-management-system.git
```

Navigate into the project:

```bash
cd student-management-system
```

### 2. Create the Database

Open MySQL and execute the schema file:

```bash
mysql -u root -p < src/main/resources/sql/schema.sql
```

This creates the `student_management_system` database and its required tables.

### 3. Insert Sample Data

Execute the sample data script:

```bash
mysql -u root -p < src/main/resources/sql/data.sql
```

Run this after successfully creating the schema.

### 4. Configure Database Connection

Navigate to:

```text
src/main/resources/
```

Copy the example configuration file:

```bash
cp src/main/resources/db.properties.example \
   src/main/resources/db.properties
```

Open `db.properties` and update your MySQL credentials:

```properties
db.url=jdbc:mysql://localhost:3306/student_management_system
db.username=your_mysql_username
db.password=your_mysql_password
```

**Important:** Never commit your actual `db.properties` file or database credentials to GitHub.

### 5. Build the Project

Run:

```bash
mvn clean compile
```

Maven will compile the source code and resolve the required dependencies.

### 6. Run the Application

Execute:

```bash
mvn exec:java
```

The application starts through:

```text
com.college.sms.Main
```

## Database Setup Files

The project includes two SQL scripts:

- **schema.sql** – Creates the database and all required tables, constraints, and relationships.
- **data.sql** – Inserts sample records for testing database operations.

Execute `schema.sql` before `data.sql`.

## Design Principles

The project emphasizes practical implementation of:

- Object-Oriented Programming
- Encapsulation and abstraction
- Separation of concerns
- Layered architecture
- DAO design pattern
- JDBC-based database operations
- Exception handling
- Relational database design
- Maven dependency management

## Future Improvements

Potential extensions include:

- Attendance management
- Examination management
- Result management
- Authentication and authorization
- REST API integration using Spring Boot
- Automated unit and integration testing

## Author

**Prabhakaran Ramesh**

GitHub: [@Prabhakaran-dev-cs](https://github.com/Prabhakaran-dev-cs)

---

If you find this project useful, consider giving the repository a ⭐.