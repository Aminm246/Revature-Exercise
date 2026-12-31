package com.example.student;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

@Repository
public class StudentRepository {

    private final List<Student> students = new ArrayList<>();
    private long lastId = 0;

    public Student save(Student student) {
        student.setId(++lastId);
        students.add(student);
        return student;
    }

    public List<Student> findAll() {
        return List.copyOf(students);
    }

    public Optional<Student> findById(Long id) {
        return students.stream().filter(s -> s.getId().equals(id)).findFirst();
    }

    public boolean existsByEmail(String email) {
        return students.stream().anyMatch(s -> s.getEmail().equalsIgnoreCase(email));
    }

    public void delete(Student student) {
        students.remove(student);
    }

    public void deleteAll() {
        students.clear();
    }
}