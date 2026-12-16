# Train Ticket Reservation System

## Internship Details
- **Internship Company:** CODTECH IT Solutions Private Limited
- **Intern ID:** CIS721
- **Intern Name:** HARISHA A
- **Duration:** 4 Weeks

## Project Overview
The Train Ticket Reservation System is a Java-based desktop application developed using Java Swing and MySQL. It allows users to register, log in, search for trains, book tickets, view booking history, and cancel tickets.

## Project Scope
The main objective of this project is to simplify train ticket booking and reservation management through a user-friendly application.

## Technologies Used
- Java
- Java Swing
- JDBC
- MySQL
- VS Code
- MySQL Connector/J

## Features
1. User Registration
2. User Login
3. Password Hashing
4. Forgot Password with Email OTP Verification
5. Search Trains
6. Seat Selection
7. Ticket Booking
8. PNR Generation
9. Booking History
10. Ticket Cancellation
11. Waiting List Management
12. Automatic Waiting List Allocation

## Security Features
- Password hashing using PBKDF2WithHmacSHA256.
- Email OTP verification for password reset.
- OTP expiry after 5 minutes.
- Database credentials and API key stored in environment variables.

## Database
Database Name: `train_reservation`

Database connection is established using JDBC and MySQL Connector/J.

## How to Run
1. Install Java JDK.
2. Install MySQL Server.
3. Create the `train_reservation` database and required tables.
4. Add MySQL Connector/J to the `lib` folder.
5. Set the `DB_PASSWORD` environment variable.
6. Set the `RESEND_API_KEY` environment variable for email OTP functionality.
7. Compile the Java files:

```bash
javac -cp ".;lib/mysql-connector-j-26.10.0.jar" *.java
```

8. Run the application:

```bash
java -cp ".;lib/mysql-connector-j-26.10.0.jar" Main
```

## Project Screenshots
Screenshots of the application, including registration, login, train search, booking, cancellation, waiting list, and forgot password functionality, are included in the repository.

## Project Deliverables
- Java Source Code
- README File
- Application Screenshots
- Project Documentation

## Conclusion
This project demonstrates a Java-based train reservation application with database connectivity, ticket booking, cancellation, waiting list management, and password recovery functionality.
