package com.studentmanagement.main;

import com.studentmanagement.exception.StudentNotFoundException;
import com.studentmanagement.model.Student;
import com.studentmanagement.repository.StudentRepository;
import com.studentmanagement.service.StudentService;
import com.studentmanagement.util.FileManager;
import com.studentmanagement.util.InputValidator;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final String DATA_FILE = "data/students.txt";
    private static final Scanner SCANNER = new Scanner(System.in);
    private static StudentService studentService;

    public static void main(String[] args) {
        try {
            StudentRepository repository = new StudentRepository(new FileManager(DATA_FILE));
            studentService = new StudentService(repository);
            studentService.loadStudents();
            System.out.println("Student records loaded successfully.");
        } catch (IOException exception) {
            System.out.println("Warning: Could not load saved records: " + exception.getMessage());
            System.out.println("The application will continue with an empty in-memory list.");
            try {
                studentService = new StudentService(new StudentRepository(new FileManager(DATA_FILE)));
            } catch (RuntimeException startupException) {
                System.out.println("Unable to initialize application: " + startupException.getMessage());
                return;
            }
        }

        boolean running = true;
        while (running) {
            printMenu();
            int choice = InputValidator.readInt(SCANNER, "Enter your choice: ", 1, 7);
            System.out.println();
            try {
                switch (choice) {
                    case 1 -> addStudent();
                    case 2 -> viewAllStudents();
                    case 3 -> searchStudent();
                    case 4 -> updateStudent();
                    case 5 -> deleteStudent();
                    case 6 -> saveRecords();
                    case 7 -> {
                        saveRecords();
                        System.out.println("Thank you for using Student Management System. Goodbye!");
                        running = false;
                    }
                    default -> System.out.println("Invalid menu choice.");
                }
            } catch (IOException exception) {
                System.out.println("File operation failed: " + exception.getMessage());
                System.out.println("Please check the data folder permissions and try saving again.");
            } catch (IllegalArgumentException exception) {
                System.out.println("Error: " + exception.getMessage());
            } catch (StudentNotFoundException exception) {
                System.out.println(exception.getMessage());
            }
            if (running) pause();
        }
        SCANNER.close();
    }

    private static void printMenu() {
        System.out.println("""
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
                ========================================""");
    }

    private static void addStudent() throws IOException {
        System.out.println("--- Add Student ---");
        String id = InputValidator.readValidated(SCANNER, "Student ID: ",
                value -> value.matches("[A-Za-z0-9_-]{2,20}"),
                "Use 2-20 letters, digits, underscores or hyphens.");
        if (studentService.getAllStudents().stream().anyMatch(s -> s.getStudentId().equalsIgnoreCase(id))) {
            System.out.println("Error: A student with this ID already exists.");
            return;
        }
        Student student = new Student(id,
                InputValidator.readRequired(SCANNER, "Name: "),
                InputValidator.readInt(SCANNER, "Age (1-120): ", 1, 120),
                InputValidator.readValidated(SCANNER, "Email: ",
                        value -> value.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"), "Enter a valid email."),
                InputValidator.readValidated(SCANNER, "Phone number: ",
                        value -> value.matches("[0-9+() -]{7,20}"), "Enter a valid phone number."),
                InputValidator.readRequired(SCANNER, "Course: "),
                InputValidator.readDouble(SCANNER, "Marks (0-100): ", 0, 100));
        studentService.addStudent(student);
        System.out.println("Student added and saved successfully.");
    }

    private static void viewAllStudents() {
        System.out.println("--- All Students ---");
        List<Student> students = studentService.getAllStudents();
        if (students.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }
        printTable(students);
    }

    private static void searchStudent() throws StudentNotFoundException {
        System.out.println("--- Search Student ---");
        System.out.println("1. Search by ID");
        System.out.println("2. Search by name");
        int choice = InputValidator.readInt(SCANNER, "Choose search type: ", 1, 2);
        if (choice == 1) {
            Student student = studentService.searchById(InputValidator.readRequired(SCANNER, "Student ID: "));
            printTable(List.of(student));
        } else {
            String name = InputValidator.readRequired(SCANNER, "Student name: ");
            List<Student> matches = studentService.searchByName(name);
            if (matches.isEmpty()) System.out.println("No matching students found.");
            else printTable(matches);
        }
    }

    private static void updateStudent() throws IOException, StudentNotFoundException {
        System.out.println("--- Update Student ---");
        String currentId = InputValidator.readRequired(SCANNER, "Enter student ID to update: ");
        Student existing = studentService.searchById(currentId);
        System.out.println("Press Enter to keep the current value.");
        String name = readOrKeep("Name", existing.getName());
        int age = readIntOrKeep("Age", existing.getAge(), 1, 120);
        String email = readValidatedOrKeep("Email", existing.getEmail(),
                value -> value.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"), "Enter a valid email.");
        String phone = readValidatedOrKeep("Phone", existing.getPhoneNumber(),
                value -> value.matches("[0-9+() -]{7,20}"), "Enter a valid phone number.");
        String course = readOrKeep("Course", existing.getCourse());
        double marks = readDoubleOrKeep("Marks", existing.getMarks(), 0, 100);
        Student updated = new Student(existing.getStudentId(), name, age, email, phone, course, marks);
        studentService.updateStudent(currentId, updated);
        System.out.println("Student updated and saved successfully.");
    }

    private static void deleteStudent() throws IOException, StudentNotFoundException {
        System.out.println("--- Delete Student ---");
        String id = InputValidator.readRequired(SCANNER, "Enter student ID to delete: ");
        Student student = studentService.searchById(id);
        System.out.println("Selected: " + student.getDisplayName());
        if (!InputValidator.confirm(SCANNER, "Are you sure you want to delete this student?")) {
            System.out.println("Deletion cancelled.");
            return;
        }
        studentService.deleteStudent(id);
        System.out.println("Student deleted successfully.");
    }

    private static void saveRecords() throws IOException {
        studentService.saveStudents();
        System.out.println("Student records saved successfully.");
    }

    private static void printTable(List<Student> students) {
        System.out.printf("%-12s %-20s %-5s %-28s %-16s %-18s %6s%n",
                "ID", "NAME", "AGE", "EMAIL", "PHONE", "COURSE", "MARKS");
        System.out.println("-".repeat(112));
        students.forEach(System.out::println);
        System.out.println("Total records: " + students.size());
    }

    private static String readOrKeep(String label, String current) {
        System.out.printf("%s [%s]: ", label, current);
        String value = SCANNER.nextLine().trim();
        return value.isEmpty() ? current : value;
    }

    private static int readIntOrKeep(String label, int current, int min, int max) {
        while (true) {
            System.out.printf("%s [%d]: ", label, current);
            String value = SCANNER.nextLine().trim();
            if (value.isEmpty()) return current;
            try {
                int number = Integer.parseInt(value);
                if (number >= min && number <= max) return number;
            } catch (NumberFormatException ignored) { }
            System.out.printf("Enter a whole number between %d and %d, or press Enter to keep current.%n", min, max);
        }
    }

    private static double readDoubleOrKeep(String label, double current, double min, double max) {
        while (true) {
            System.out.printf("%s [%.2f]: ", label, current);
            String value = SCANNER.nextLine().trim();
            if (value.isEmpty()) return current;
            try {
                double number = Double.parseDouble(value);
                if (Double.isFinite(number) && number >= min && number <= max) return number;
            } catch (NumberFormatException ignored) { }
            System.out.printf("Enter a number between %.1f and %.1f, or press Enter to keep current.%n", min, max);
        }
    }

    private static String readValidatedOrKeep(String label, String current,
                                               java.util.function.Predicate<String> validator, String error) {
        while (true) {
            System.out.printf("%s [%s]: ", label, current);
            String value = SCANNER.nextLine().trim();
            if (value.isEmpty()) return current;
            if (validator.test(value)) return value;
            System.out.println(error + " Press Enter to keep current value.");
        }
    }

    private static void pause() {
        System.out.print("\nPress Enter to return to the menu...");
        SCANNER.nextLine();
        System.out.println();
    }
}
