package com.studentmanagement.util;

import com.studentmanagement.model.Student;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/** Owns all disk operations; the repository does not deal with file paths. */
public class FileManager {
    private final Path filePath;

    public FileManager(String filePath) {
        this.filePath = Path.of(filePath);
    }

    public List<Student> loadStudents() throws IOException {
        Path parent = filePath.getParent();
        if (parent != null) Files.createDirectories(parent);
        if (Files.notExists(filePath)) {
            Files.createFile(filePath);
            return new ArrayList<>();
        }

        List<Student> students = new ArrayList<>();
        List<String> invalidLines = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank() || line.startsWith("#")) continue;
                try {
                    students.add(Student.fromFileRecord(line));
                } catch (RuntimeException exception) {
                    invalidLines.add("line " + lineNumber);
                }
            }
        }
        if (!invalidLines.isEmpty()) {
            System.err.println("Warning: skipped malformed record(s) at " + String.join(", ", invalidLines) + ".");
        }
        return students;
    }

    public void saveStudents(List<Student> students) throws IOException {
        Path parent = filePath.getParent();
        if (parent != null) Files.createDirectories(parent);
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE)) {
            writer.write("# Student Management System data file");
            writer.newLine();
            for (Student student : students) {
                writer.write(student.toFileRecord());
                writer.newLine();
            }
        }
    }
}
