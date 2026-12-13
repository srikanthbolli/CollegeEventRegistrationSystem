# College Event Registration System

A console-based **College Event Registration System** developed using **Core Java (JDK 21)**. This application helps colleges manage events, student registrations, cancellations, participant details, and event reports.

The application uses **text-file storage** to maintain student, event, and registration records even after the program is closed.

---

## 1. Project Overview

The College Event Registration System is a menu-driven Java application designed to simplify college event management.

It provides two user roles:

- **Admin:** Can create events, view student records, check event participants, and generate reports.
- **Student:** Can view available events, register for events, cancel active registrations, and view registration history.

The application includes input validation, duplicate registration prevention, event capacity management, and registration history tracking.

## 2. Problem Statement

Managing college events manually can result in duplicate registrations, incorrect participant counts, capacity issues, and difficulty maintaining student records.

This project addresses these problems by providing a centralized console-based application that manages event information and student registrations efficiently.

## 3. Objectives

- Maintain student details with automatically generated student IDs.
- Allow administrators to create and manage college events.
- Allow students to view and register for available events.
- Prevent duplicate active registrations.
- Restrict registrations when event capacity is full.
- Allow students to cancel their own registrations.
- Maintain registration history, including cancelled registrations.
- Generate event reports and participation statistics.
- Store records permanently using text-file handling.

## 4. Technologies Used

| Technology / Concept | Purpose |
|---|---|
| Java (JDK 21) | Application development |
| IntelliJ IDEA | Development environment |
| OOP Concepts | Application design |
| Encapsulation | Data protection |
| Inheritance | Reusing common User properties |
| Abstraction | Abstract User class |
| Polymorphism | Method overriding |
| ArrayList | Managing dynamic records |
| HashSet | Identifying unique departments |
| LocalDate | Event date validation |
| Scanner | Console input |
| Exception Handling | Managing runtime errors |
| Java File Handling | Reading and writing records |
| Java NIO Files API | File operations |

## 5. Project Modules

### Admin Module
- Add new college events.
- View all available events.
- View registered student details.
- View event participants.
- Generate event reports.

### Student Module
- Register as a student.
- View available events.
- Register for events.
- Cancel active registrations.
- View registration history.

### Event Management Module
- Create events with unique event IDs.
- Store event title, date, category, and capacity.
- Track active registrations.
- Calculate available seats.

### Registration Module
- Validate student and event IDs.
- Prevent duplicate active registrations.
- Check event capacity before registration.
- Allow students to cancel their own registrations.
- Maintain cancelled registration history.

### Report Module
- Display event counts by category.
- Display active registrations for each event.
- Count distinct participating departments.
- Display cancelled registration counts.
- Save reports in `report.txt`.

## 6. Project Structure

The project follows a package-based structure to separate application responsibilities.

```text
collegeEventRegistration/
│
├── data/
│   ├── events.txt
│   ├── registrations.txt
│   ├── report.txt
│   └── students.txt
│
├── src/
│   └── com/
│       └── collegeeventregistration/
│           │
│           ├── entity/
│           │   ├── Admin.java
│           │   ├── CollegeEvent.java
│           │   ├── Registration.java
│           │   ├── RegistrationStatus.java
│           │   ├── Student.java
│           │   └── User.java
│           │
│           ├── mainprogram/
│           │   └── MainProgram.java
│           │
│           ├── service/
│           │   └── EventService.java
│           │
│           └── storagefile/
│               └── FileManager.java
│
└── README.md
```

### Package Description

| Package | Responsibility |
|---|---|
| `entity` | Contains User, Admin, Student, CollegeEvent, and Registration classes. |
| `mainprogram` | Contains the main method and console menus. |
| `service` | Handles application operations and business logic. |
| `storagefile` | Handles reading and writing data files. |
| `data` | Stores student, event, registration, and report records. |

## 7. Application Architecture

The application follows a simple layered architecture.

```text
             User
               |
               v
       MainProgram.java
       (Console Menus)
               |
               v
        EventService.java
        (Business Logic)
               |
               v
        FileManager.java
        (File Handling)
               |
               v
             data/
       ------------------
       students.txt
       events.txt
       registrations.txt
       report.txt
```

### Application Workflow

1. Start the application.
2. Load existing records from text files.
3. Select the Admin or Student menu.
4. Enter the required information.
5. Validate the requested operation.
6. Process the operation through the service layer.
7. Save updated records using FileManager.
8. Display the result in the console.

## 8. Data Storage

The application uses text files to store records.

| File | Description |
|---|---|
| `students.txt` | Stores student ID, name, and department. |
| `events.txt` | Stores event details and capacity. |
| `registrations.txt` | Stores registration IDs, student IDs, event IDs, and status. |
| `report.txt` | Stores generated event reports. |

Records are stored using the pipe (`|`) separator.

### Example Student Record

```text
1|Ananya Rao|CSE
2|Ravi Shah|ECE
```

### Example Event Record

```text
1|Java Challenge|2026-11-05|Technical|50
```

### Example Registration Record

```text
1|1|1|ACTIVE
2|2|1|ACTIVE
3|1|2|CANCELLED
```

Registration statuses:

- `ACTIVE` – Student is currently registered.
- `CANCELLED` – Student has cancelled the registration.

## 9. Business Rules and Validations

- Student names and departments cannot be empty.
- Event titles cannot be empty.
- Event dates must follow `yyyy-MM-dd` format.
- Supported categories are Technical, Cultural, Sports, and Other.
- Event capacity must be between 1 and 1000.
- Duplicate active registrations are not allowed.
- Registration is rejected when an event is full.
- Students can cancel only their own active registrations.
- Cancelled registrations remain in the registration history.
- Invalid menu choices and nonnumeric inputs are handled.
- Existing records are loaded when the application restarts.

## 10. How to Run the Project

### Prerequisites

- Java Development Kit (JDK 21)
- IntelliJ IDEA or another Java IDE
- Basic knowledge of Core Java

### Steps to Execute

1. Clone or download the project repository.
2. Open IntelliJ IDEA.
3. Select **File → Open**.
4. Choose the `collegeEventRegistration` project folder.
5. Configure JDK 21 as the Project SDK.
6. Check that all Java classes are inside their respective packages.
7. Ensure the application has access to the `data` directory.
8. Open `MainProgram.java`.
9. Right-click and select **Run 'MainProgram.main()'**.

### Git Clone Command

```bash
git clone <your-github-repository-url>
```

After cloning, open the project folder in IntelliJ IDEA and run the main class.

## 11. Key Java Concepts Implemented

### Encapsulation
Private fields are used to protect object data and provide controlled access through methods.

### Inheritance
The `Admin` and `Student` classes extend the abstract `User` class.

### Abstraction
The abstract `User` class defines common user behavior through abstract methods.

### Polymorphism
The `showProfile()` method is overridden in the Admin and Student classes.

### Collections
- `ArrayList` manages students, events, and registrations.
- `HashSet` identifies distinct departments.

### File Handling
Java file-handling classes are used to read and write application records.

### Exception Handling
Exceptions are handled to prevent application failures caused by invalid inputs or file operations.

### LocalDate
`LocalDate` is used to validate and manage event dates.

## 12. Sample Test Scenarios

| Test Case | Expected Result |
|---|---|
| Register a new student | Student ID generated successfully |
| Add a new event | Event created successfully |
| Register for an event | Registration saved |
| Register twice for the same event | Duplicate registration rejected |
| Register when event is full | Registration rejected |
| Cancel own registration | Status changed to CANCELLED |
| Cancel another student's registration | Cancellation rejected |
| Enter an invalid date | Validation error displayed |
| Restart application | Previously saved records loaded |
| Generate event report | Report displayed and saved |

## 13. Future Enhancements

- Implement secure login and password authentication.
- Integrate MySQL for database management.
- Develop a graphical user interface using Java Swing or JavaFX.
- Convert the application into a web application using Spring Boot.
- Add email notifications for registration and cancellation.
- Implement event search and filtering.
- Generate downloadable PDF reports.

## 14. Conclusion

The College Event Registration System provides an organized solution for managing college events and student participation.

It reduces manual registration problems through input validation, duplicate registration prevention, event capacity management, cancellation tracking, and report generation.

This project demonstrates the practical implementation of Core Java, object-oriented programming, collections, exception handling, date validation, and file handling.

---

## Project Information

- **Project Name:** College Event Registration System
- **Project Type:** Console-Based Java Application
- **Programming Language:** Java
- **Java Version:** JDK 21
- **IDE:** IntelliJ IDEA
- **Storage:** Text Files
- **Architecture:** Package-Based Layered Architecture
