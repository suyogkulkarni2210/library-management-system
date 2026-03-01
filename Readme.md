# 📚 Library Management System - Backend API

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=java">
  <img src="https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen?style=for-the-badge&logo=springboot">
  <img src="https://img.shields.io/badge/Spring%20Security-6.x-green?style=for-the-badge&logo=springsecurity">
  <img src="https://img.shields.io/badge/MySQL-Database-blue?style=for-the-badge&logo=mysql">
</p>

<p align="center">
  <b>A complete RESTful Backend API for Library Management System</b>
</p>

---

## 📋 **Project Overview**

A fully functional Library Management System backend built with Spring Boot that provides APIs for managing books, users, borrowing, returns, reservations, and fines.

---

## ✨ **Features**

### 👤 **User Features**
- User Registration & Login with email
- Role-based access (USER/ADMIN)
- Browse and search books
- Borrow available books (14-day loan period)
- Return books with automatic fine calculation (₹0.50/day late fee)
- Reserve unavailable books
- View borrowing history and fines

### 👑 **Admin Features**
- Complete book management (CRUD operations)
- Genre management
- User management (view, update, delete)
- View all borrowing records and fines
- Monitor system activity

### 📚 **Core Modules**
- **Authentication** - Secure login with BCrypt password encryption
- **Book Management** - Track total and available copies, search by title/author/ISBN
- **Borrowing System** - Issue and return books with due date tracking
- **Reservation System** - Reserve books when copies are unavailable
- **Fine System** - Automatic fine calculation for overdue books

---

## 🛠️ **Tech Stack**

| Layer | Technology |
|-------|------------|
| **Language** | Java 17 |
| **Framework** | Spring Boot 3.x |
| **Security** | Spring Security, BCrypt |
| **Database** | MySQL, JPA/Hibernate |
| **Build Tool** | Maven |
| **API Testing** | Postman |

---

## 📂 **Project Structure**

```
src/main/java/com/example/library/
├── controller/     # REST API endpoints
├── service/        # Business logic layer
├── repository/     # Database operations
├── model/          # JPA entities
├── dto/            # Data transfer objects
├── exception/      # Custom exceptions
└── config/         # Security & configuration
```

---

## 🌐 **Key API Endpoints**

| Module | Endpoints | Description |
|--------|-----------|-------------|
| **Auth** | `/lms/auth/login`, `/lms/auth/register` | User authentication |
| **Books** | `/lms/books` | Book CRUD and search |
| **Genres** | `/lms/genres` | Genre management |
| **Users** | `/lms/users` | User management |
| **Borrowings** | `/api/borrowings/borrow`, `/api/borrowings/return` | Borrow/return books |
| **Reservations** | `/api/reservations/create`, `/api/reservations/cancel` | Book reservations |
| **Fines** | `/lms/fines` | Fine management |

---

## 🚀 **Getting Started**

### Prerequisites
- Java 17
- MySQL
- Maven

### Quick Setup

```bash
# Clone repository
git clone https://github.com/yourusername/library-management-system.git

# Configure database in application.properties
spring.datasource.url=jdbc:mysql://localhost:3306/library_db
spring.datasource.username=root
spring.datasource.password=yourpassword

# Build and run
mvn clean install
mvn spring-boot:run
```

### Default Users (auto-created)
- **Admin**: admin@example.com / adminpass
- **User**: user@example.com / password

---

## 📊 **Database Schema**

- **users** - Store user information and roles
- **books** - Book details with copy tracking
- **genres** - Book categories
- **borrowing_records** - Track book loans
- **reservations** - Book reservations
- **fines** - Overdue fine records

---

## 👨‍💻 **Author**

**Suyog Kulkarni** - [suyogkulkarni2210@gmail.com](mailto:suyogkulkarni2210@gmail.com)

Project Link: [https://github.com/suyogkulkarni2210/library-management-system](https://github.com/suyogkulkarni2210/library-management-system)

---

<p align="center">
  ⭐ Star this repository if you find it useful!
</p>