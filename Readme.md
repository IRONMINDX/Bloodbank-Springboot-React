# Blood Bank Management System

A full-stack Blood Bank Management System built using **React, Spring Boot, and MySQL**. The application provides donor registration, blood inventory management, blood request handling, and basic user signup/login functionality.

The project follows a REST API-based architecture, connecting a React frontend to a Spring Boot backend with MySQL as the relational database.

---

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Application Architecture](#application-architecture)
- [Project Structure](#project-structure)
- [Database Design](#database-design)
- [API Documentation](#api-documentation)
- [Getting Started](#getting-started)
- [Running the Application](#running-the-application)
- [Testing](#testing)
- [Current Scope](#current-scope)
- [Future Improvements](#future-improvements)

---

## Overview

The Blood Bank Management System is designed to provide a centralized application for managing donor information, monitoring available blood stock, and handling blood requests.

It consists of two main applications:

- **Frontend:** A React-based user interface for interacting with the system.
- **Backend:** A Spring Boot REST API responsible for business logic, validation, and database operations.

The backend communicates with a MySQL database through Spring Data JPA and Hibernate.

### Main Modules

| Module | Description |
|---|---|
| Donor Management | Register and manage donor information. |
| Blood Inventory | Maintain blood stock records, available units, and required units. |
| Blood Requests | Create, view, update, and delete blood requests. |
| Authentication | Basic user registration and login using stored credentials. |

---

## Features

### 1. Donor Management

- Register new blood donors.
- Store donor details, including name, age, blood group, gender, contact information, and city.
- Record the donor's last donation date.
- Maintain donor availability and additional messages.
- Retrieve, update, and delete donor records through REST API endpoints.
- Validate incoming donor information.

**Donor validation includes:**
- Required name, blood group, gender, phone number, email, and city.
- Valid email format.
- Age between 18 and 70.
- Last donation date cannot be in the future.

### 2. Blood Inventory Management

- Maintain blood stock records.
- Store blood group and available units.
- Track required units.
- Associate inventory records with hospital names and cities.
- Maintain inventory status and last updated date.
- Retrieve inventory records from the backend and display them dynamically on the dashboard.
- Support complete inventory CRUD operations through the REST API.

**Inventory validation includes:**
- Required blood group, hospital name, city, and status.
- Available and required units cannot be negative.
- Last updated date cannot be in the future.

### 3. Blood Request Management

- Submit blood requests.
- Specify requester name, blood group, units required, hospital, and city.
- Record request urgency and status.
- Display existing blood requests.
- Edit existing requests.
- Delete requests.
- Validate request information before database operations.

**Request validation includes:**
- Required requester name, blood group, hospital, city, urgency, status, and requested date.
- At least one unit must be requested.
- Requested date cannot be in the future.

### 4. User Authentication

- User signup with email and password.
- Store registered user information in MySQL.
- Prevent duplicate email registration.
- Validate login credentials against stored user records.
- Return appropriate HTTP status codes for successful and unsuccessful authentication.
- Display success and error messages in the frontend.

---

## Technology Stack

### Frontend

| Technology | Purpose |
|---|---|
| React 19 | Component-based user interface |
| JavaScript (ES Modules) | Frontend application logic |
| Vite 8 | Development server and build tool |
| CSS | Application styling |
| Fetch API | Communication with backend REST endpoints |

### Backend

| Technology | Purpose |
|---|---|
| Java 17 | Backend programming language |
| Spring Boot 4.0.6 | Backend application framework |
| Spring WebMVC | REST API development |
| Spring Data JPA | Database persistence |
| Hibernate | ORM implementation |
| Jakarta Bean Validation | Request validation |
| Lombok | Java development convenience |
| Maven | Dependency management and build automation |

### Database

- MySQL
- Hibernate ORM
- Spring Data JPA

---

## Application Architecture

The application follows a layered backend architecture.

```text
                 USER
                   |
                   v
          REACT FRONTEND
                   |
             Fetch API
                   |
                   v
          SPRING BOOT API
                   |
                   v
              CONTROLLER
                   |
                   v
                SERVICE
                   |
                   v
              REPOSITORY
                   |
                   v
             SPRING DATA JPA
                   |
                   v
                HIBERNATE
                   |
                   v
              MYSQL DATABASE
```

### Backend Layer Responsibilities

**Controller Layer**
- Exposes REST API endpoints.
- Receives HTTP requests.
- Validates request payloads.
- Returns appropriate HTTP responses.

**Service Layer**
- Contains application business logic.
- Processes incoming requests.
- Coordinates database operations.
- Handles entity lookup and missing-record scenarios.

**Repository Layer**
- Uses Spring Data JPA.
- Performs database queries and persistence operations.

**Entity Layer**
- Represents database tables using Java classes.
- Uses JPA annotations for ORM mapping.

**DTO Layer**
- Separates incoming request data and outgoing response data from database entities.

---

## Project Structure

```text
Bloodbank-Springboot-React/
│
├── Frontend/
│   ├── public/
│   │
│   ├── src/
│   │   ├── api/
│   │   │   ├── authApi.js
│   │   │   ├── donorApi.js
│   │   │   ├── inventoryApi.js
│   │   │   └── requestApi.js
│   │   │
│   │   ├── assets/
│   │   │
│   │   ├── components/
│   │   │   ├── BloodCard.jsx
│   │   │   ├── DonorForm.jsx
│   │   │   ├── Footer.jsx
│   │   │   ├── Navbar.jsx
│   │   │   └── bloodbank.css
│   │   │
│   │   ├── pages/
│   │   │   ├── BloodRequestPage.jsx
│   │   │   ├── login.jsx
│   │   │   └── signup.jsx
│   │   │
│   │   ├── App.jsx
│   │   └── main.jsx
│   │
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
│
└── backend/
    ├── src/
    │   ├── main/
    │   │   ├── java/com/example/demo/
    │   │   │   ├── controller/
    │   │   │   ├── dto/
    │   │   │   ├── entity/
    │   │   │   ├── repository/
    │   │   │   ├── service/
    │   │   │   └── BackendApplication.java
    │   │   │
    │   │   └── resources/
    │   │       └── application.properties
    │   │
    │   └── test/
    │       └── java/com/example/demo/
    │
    ├── pom.xml
    ├── mvnw
    └── mvnw.cmd
```

---

## Database Design

The application uses a MySQL database named `bloodbank`.

Hibernate automatically creates or updates entity-backed tables using the configured JPA schema setting.

### Tables

#### 1. `donor`

| Column | Description |
|---|---|
| id | Unique donor identifier |
| full_name | Donor's full name |
| blood_group | Donor's blood group |
| age | Donor's age |
| gender | Gender |
| phone | Contact number |
| email | Email address |
| city | Donor's city |
| last_donation | Last donation date |
| availability | Donor availability |
| message | Additional information |

#### 2. `blood_inventory`

| Column | Description |
|---|---|
| id | Unique inventory identifier |
| blood_group | Blood group |
| available_units | Currently available units |
| required_units | Required units |
| hospital_name | Hospital name |
| city | Hospital city |
| status | Inventory status |
| last_updated | Last update date |

#### 3. `blood_request`

| Column | Description |
|---|---|
| id | Unique request identifier |
| requester_name | Requester's name |
| blood_group | Requested blood group |
| units_required | Number of units requested |
| hospital_name | Hospital name |
| city | Hospital city |
| urgency | Request urgency |
| status | Request status |
| requested_date | Request date |

#### 4. `users`

| Column | Description |
|---|---|
| id | Unique user identifier |
| email | Registered email address |
| password | Stored password |

The current implementation maintains these as separate entity-backed tables without explicit foreign-key relationships between the modules.

---

## API Documentation

Base URL:

```text
http://localhost:8080
```

All endpoints use JSON request and response bodies where applicable.

### Donor APIs

Base path: `/api/donors`

| Method | Endpoint | Description | Success |
|---|---|---|---|
| GET | `/api/donors` | Retrieve all donors | 200 |
| GET | `/api/donors/{id}` | Retrieve donor by ID | 200 |
| POST | `/api/donors` | Register a donor | 201 |
| PUT | `/api/donors/{id}` | Update donor information | 200 |
| DELETE | `/api/donors/{id}` | Delete donor | 204 |

Example donor registration:

```json
{
  "fullName": "John Doe",
  "bloodGroup": "O+",
  "age": 25,
  "gender": "Male",
  "phone": "9876543210",
  "email": "john@example.com",
  "city": "Coimbatore",
  "lastDonation": "2025-06-10",
  "availability": "Available",
  "message": "Available for emergency donations"
}
```

### Blood Inventory APIs

Base path: `/api/inventory`

| Method | Endpoint | Description | Success |
|---|---|---|---|
| GET | `/api/inventory` | Retrieve all inventory records | 200 |
| GET | `/api/inventory/{id}` | Retrieve inventory by ID | 200 |
| POST | `/api/inventory` | Create inventory record | 201 |
| PUT | `/api/inventory/{id}` | Update inventory record | 200 |
| DELETE | `/api/inventory/{id}` | Delete inventory record | 204 |

Example inventory creation:

```json
{
  "bloodGroup": "A+",
  "availableUnits": 15,
  "requiredUnits": 10,
  "hospitalName": "Central Hospital",
  "city": "Coimbatore",
  "status": "Available",
  "lastUpdated": "2025-06-10"
}
```

### Blood Request APIs

Base path: `/api/requests`

| Method | Endpoint | Description | Success |
|---|---|---|---|
| GET | `/api/requests` | Retrieve all requests | 200 |
| GET | `/api/requests/{id}` | Retrieve request by ID | 200 |
| POST | `/api/requests` | Create blood request | 201 |
| PUT | `/api/requests/{id}` | Update blood request | 200 |
| DELETE | `/api/requests/{id}` | Delete blood request | 204 |

Example blood request:

```json
{
  "requesterName": "Jane Doe",
  "bloodGroup": "AB+",
  "unitsRequired": 2,
  "hospitalName": "City Hospital",
  "city": "Coimbatore",
  "urgency": "High",
  "status": "Pending",
  "requestedDate": "2025-06-10"
}
```

### Authentication APIs

Base path: `/api/auth`

| Method | Endpoint | Description | Success |
|---|---|---|---|
| POST | `/api/auth/signup` | Register a user | 201 |
| POST | `/api/auth/login` | Validate user credentials | 200 |

Example signup/login request:

```json
{
  "email": "user@example.com",
  "password": "your-password"
}
```

Authentication response:

```json
{
  "message": "Login successful",
  "email": "user@example.com"
}
```

### Common HTTP Status Codes

| Status | Meaning |
|---|---|
| 200 | Request successful |
| 201 | Resource created |
| 204 | Resource deleted successfully |
| 400 | Invalid request or validation failure |
| 401 | Invalid login credentials |
| 404 | Requested resource not found |
| 409 | Duplicate email during signup |

---

## Getting Started

### Prerequisites

Install the following before running the project:

- Java Development Kit (JDK) 17 or later
- Node.js and npm
- MySQL Server 8.x or compatible version
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/IRONMINDX/Bloodbank-Springboot-React.git

cd Bloodbank-Springboot-React
```

### 2. Configure MySQL

Start your MySQL server and create the database:

```sql
CREATE DATABASE bloodbank;
```

The backend connects using the following configuration in:

`backend/src/main/resources/application.properties`

```properties
spring.application.name=backend

spring.datasource.url=jdbc:mysql://localhost:3306/bloodbank
spring.datasource.username=root
spring.datasource.password=root

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
```

**Important:** The username and password shown above reflect the repository's current local configuration. Change them to match your own MySQL credentials before running the application.

Hibernate's `update` setting manages entity-backed schema updates when the backend starts.

### 3. Install Frontend Dependencies

Open a terminal in the `Frontend` directory:

```bash
cd Frontend
npm install
```

---

## Running the Application

Both the backend and frontend must be running simultaneously.

### Start the Backend

Open a terminal:

```bash
cd backend
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

On Linux/macOS:

```bash
./mvnw spring-boot:run
```

The Spring Boot application runs on:

```text
http://localhost:8080
```

### Start the Frontend

Open another terminal:

```bash
cd Frontend
npm run dev
```

Vite will display the local development URL, normally:

```text
http://localhost:5173
```

Open the displayed URL in your browser.

**Note:** The frontend API modules currently use `http://localhost:8080` as their backend base URL. Make sure the backend is running on that port.

---

## Testing

### Backend Tests

The backend uses Maven and Spring Boot testing dependencies.

Run the test suite from the `backend` directory:

Windows:

```powershell
.\mvnw.cmd test
```

Linux/macOS:

```bash
./mvnw test
```

The tests cover the application context and service-layer functionality for donor management, inventory management, blood requests, and authentication.

### Frontend Linting

From the `Frontend` directory:

```bash
npm run lint
```

### Frontend Production Build

```bash
npm run build
```

Vite generates the production build inside the `Frontend/dist` directory.

---

## Current Scope

The current implementation focuses on the core blood bank management requirements:

- Donor registration and management APIs.
- Blood inventory CRUD APIs and dashboard inventory display.
- Blood request CRUD APIs and frontend management interface.
- Basic signup and login integration.
- MySQL persistence.
- Backend validation and automated tests.

### Current Implementation Notes

- The dashboard retrieves inventory records when the React application mounts. The **View Blood Stock** button navigates to the blood stock section of the dashboard.
- Inventory CRUD operations are available through the backend API; the dashboard currently focuses on displaying inventory records.
- Donor CRUD operations are available through the backend API, while the current frontend provides donor registration.
- Blood request management includes frontend create, view, update, and delete functionality.
- Authentication currently performs basic credential verification. It does not implement persistent sessions, JWT, or role-based access control.
- The current database entities are independent and do not define explicit relationships between the four modules.

### Security Notice

This repository represents a basic academic project implementation, not a production-ready blood bank platform.

The current authentication service stores and compares passwords as plain text. This is **not suitable for real users or production deployment**.

Before production use, implement secure password hashing, proper authentication/session management, authorization, protected endpoints, secure configuration, and appropriate data protection measures.

Do not deploy the current configuration with default database credentials or real personal/medical information.

---

## Future Improvements

Possible enhancements for a future production-oriented version include:

- Secure authentication and authorization.
- Role-based access for administrators and other users.
- Improved relational database design.
- Inventory administration interface.
- Advanced donor search and filtering.
- Blood stock availability alerts.
- Reporting and analytics.
- Improved responsive UI and accessibility.
- Production deployment and environment-based configuration.

---

**Built with React, Spring Boot, and MySQL.**