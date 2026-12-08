# Student Management System (Task 1)

A menu-driven, console-based Student Management System built with **Core Java 21** and Maven. It supports adding, viewing, searching, updating, and deleting student records, with persistent storage in a local text file.

## Objectives

- Practice object-oriented programming and separation of concerns.
- Use Java collections for in-memory record management.
- Validate console input and handle expected errors safely.
- Read and write records using buffered file I/O.
- Build and run a maintainable Java project with Maven.

## Technologies

- Java 21 (LTS)
- Apache Maven
- ArrayList and HashMap
- BufferedReader / BufferedWriter
- Git and GitHub-ready structure

No Spring Boot, database, JDBC, frontend, or web framework is used.

## Features

- Add students with a unique ID and validated details.
- List all students in a table.
- Search by exact student ID or partial name.
- Update student details while preserving fields left blank.
- Delete students after explicit confirmation.
- Save after add, update, and delete; load on startup.
- Manually save records from the menu.
- Create `data/` and `students.txt` when missing.
- Skip malformed file records with a warning rather than aborting startup.

## Folder structure

```text
Java-Full-Stack/
└── Task-1/
    ├── src/main/java/com/studentmanagement/
    │   ├── exception/StudentNotFoundException.java
    │   ├── main/Main.java
    │   ├── model/Person.java
    │   ├── model/Student.java
    │   ├── repository/StudentRepository.java
    │   ├── service/StudentService.java
    │   └── util/
    │       ├── FileManager.java
    │       └── InputValidator.java
    ├── data/students.txt
    ├── .gitignore
    ├── pom.xml
    └── README.md
```

## Class responsibilities

| Class | Responsibility |
|---|---|
| `Person` | Abstract base class holding common, encapsulated person details |
| `Student` | Student-specific data, validation, display formatting, and file serialization |
| `StudentRepository` | Stores records in an `ArrayList` and indexes IDs in a `HashMap` |
| `StudentService` | Implements application operations and business rules |
| `FileManager` | Loads and saves student records using buffered character streams |
| `InputValidator` | Reusable console input, numeric validation, and confirmation helpers |
| `StudentNotFoundException` | Checked exception for missing student records |
| `Main` | Menu, user interaction, and application startup/shutdown |

## Java concepts demonstrated

- **Encapsulation:** private fields with validated getters/setters.
- **Inheritance:** `Student` extends the abstract `Person` class.
- **Abstraction:** `Person` declares an abstract display method.
- **Polymorphism:** `Student` overrides `getDisplayName()` and `toString()`.
- **Collections:** `ArrayList` preserves the student list; `HashMap` supports efficient ID lookup.
- **Exception handling:** checked not-found exception, validation exceptions, and file I/O handling.
- **File handling:** UTF-8 `BufferedReader` and `BufferedWriter` via `Files` APIs.
- **Separation of concerns:** model, repository, service, utility, and UI layers.

## Requirements

- JDK 21 installed and available on `PATH`.
- Maven 3.8+ installed and available on `PATH`.

Verify:

```bash
java -version
mvn -version
```

## Build and run

Run these commands from the `Task-1` directory:

```bash
mvn clean compile
mvn exec:java
```

Alternatively, package and run the generated JAR only after configuring a packaging plugin, or launch the compiled main class with the Maven exec plugin as shown above.

The application uses the relative path `data/students.txt`; run it from the project root so records are stored in the expected location.

## Example console session

```text
Student records loaded successfully.
========================================
       STUDENT MANAGEMENT SYSTEM
========================================
1. Add Student
2. View All Students
3. Search Student
4. Update Student
5. Delete Student
6. Save Student Records
7. Exit
========================================
Enter your choice: 1

--- Add Student ---
Student ID: STU101
Name: Asha Kumar
Age (1-120): 21
Email: asha@example.com
Phone number: 9876543210
Course: Java Full Stack
Marks (0-100): 89.5
Student added and saved successfully.

--- All Students ---
ID           NAME                 AGE   EMAIL                        PHONE            COURSE              MARKS
---------------------------------------------------------------------------------------------------------------
STU101       Asha Kumar           21    asha@example.com              9876543210       Java Full Stack     89.50
Total records: 1
```

## File storage

Records are stored in `data/students.txt`, one student per line. Text values are Base64-encoded so tabs and special characters in names/courses do not break the tab-separated record structure. The file is plain local application data, not encrypted. Do not edit it while the program is running.

A header comment is written at the top of the file. Invalid records are skipped with a warning when loading. Back up this file if you need to preserve student data.

## Screenshots

Add screenshots after running the application:

- `docs/screenshots/main-menu.png`
- `docs/screenshots/add-student.png`
- `docs/screenshots/view-students.png`
- `docs/screenshots/search-update-delete.png`

## GitHub preparation

```bash
git init
git add .
git commit -m "Initial commit - Student Management System"
git branch -M main
git remote add origin YOUR_GITHUB_REPOSITORY_URL
git push -u origin main
```

Replace the placeholder with your own repository URL. No remote or push is configured by this project.

## Future improvements

- Add automated unit tests with JUnit.
- Add pagination and sorting for larger student lists.
- Add export/import options such as CSV.
- Add audit timestamps and role-based access if the scope expands.
- Add stronger phone/email validation based on the deployment region.
