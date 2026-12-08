package com.studentmanagement.service;

import com.studentmanagement.exception.StudentNotFoundException;
import com.studentmanagement.model.Student;
import com.studentmanagement.repository.StudentRepository;

import java.io.IOException;
import java.util.List;

/** Application use cases and business rules. */
public class StudentService {
    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public void loadStudents() throws IOException { repository.load(); }
    public void saveStudents() throws IOException { repository.save(); }

    public void addStudent(Student student) throws IOException {
        if (repository.existsById(student.getStudentId()))
            throw new IllegalArgumentException("A student with this ID already exists.");
        repository.add(student);
        repository.save();
    }

    public List<Student> getAllStudents() { return repository.findAll(); }

    public Student searchById(String id) throws StudentNotFoundException {
        return repository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
    }

    public List<Student> searchByName(String name) {
        return repository.findByName(name);
    }

    public void updateStudent(String currentId, Student updated) throws IOException, StudentNotFoundException {
        searchById(currentId);
        repository.update(currentId, updated);
        repository.save();
    }

    public void deleteStudent(String id) throws IOException, StudentNotFoundException {
        searchById(id);
        repository.delete(id);
        repository.save();
    }
}
