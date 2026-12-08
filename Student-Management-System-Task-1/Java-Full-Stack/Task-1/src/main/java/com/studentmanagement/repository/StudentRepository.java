package com.studentmanagement.repository;

import com.studentmanagement.model.Student;
import com.studentmanagement.util.FileManager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** In-memory collection repository backed by FileManager. */
public class StudentRepository {
    private final List<Student> students = new ArrayList<>();
    private final Map<String, Student> studentsById = new HashMap<>();
    private final FileManager fileManager;

    public StudentRepository(FileManager fileManager) {
        this.fileManager = fileManager;
    }

    public void load() throws IOException {
        students.clear();
        studentsById.clear();
        for (Student student : fileManager.loadStudents()) {
            if (studentsById.containsKey(normalize(student.getStudentId()))) {
                System.err.println("Warning: duplicate ID in file skipped: " + student.getStudentId());
                continue;
            }
            students.add(student);
            studentsById.put(normalize(student.getStudentId()), student);
        }
    }

    public void save() throws IOException {
        fileManager.saveStudents(students);
    }

    public boolean existsById(String id) {
        return studentsById.containsKey(normalize(id));
    }

    public Optional<Student> findById(String id) {
        return Optional.ofNullable(studentsById.get(normalize(id)));
    }

    public List<Student> findByName(String name) {
        String search = name.trim().toLowerCase();
        return students.stream()
                .filter(student -> student.getName().toLowerCase().contains(search))
                .toList();
    }

    public List<Student> findAll() {
        return new ArrayList<>(students);
    }

    public void add(Student student) {
        String key = normalize(student.getStudentId());
        if (studentsById.containsKey(key)) throw new IllegalArgumentException("Student ID already exists.");
        students.add(student);
        studentsById.put(key, student);
    }

    public void update(String currentId, Student updated) {
        Student existing = studentsById.get(normalize(currentId));
        if (existing == null) throw new IllegalArgumentException("Student not found.");
        String newKey = normalize(updated.getStudentId());
        if (!normalize(currentId).equals(newKey) && studentsById.containsKey(newKey))
            throw new IllegalArgumentException("Another student already uses that ID.");

        int index = students.indexOf(existing);
        students.set(index, updated);
        studentsById.remove(normalize(currentId));
        studentsById.put(newKey, updated);
    }

    public boolean delete(String id) {
        Student removed = studentsById.remove(normalize(id));
        if (removed == null) return false;
        students.remove(removed);
        return true;
    }

    private String normalize(String id) {
        return id == null ? "" : id.trim().toLowerCase();
    }
}
