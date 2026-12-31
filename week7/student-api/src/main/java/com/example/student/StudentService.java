package com.example.student;

import java.util.List;

import jakarta.validation.Validator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StudentService {

    private final StudentRepository repository;
    private final Validator validator;

    public StudentService(StudentRepository repository, Validator validator) {
        this.repository = repository;
        this.validator = validator;
    }

    public synchronized Student add(Student student) {
        if (!validator.validate(student).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid student");
        }
        if (repository.existsByEmail(student.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
        return repository.save(student);
    }

    public List<Student> getAll() {
        return repository.findAll();
    }

    public Student getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
    }

    public synchronized void delete(Long id) {
        repository.delete(getById(id));
    }
}