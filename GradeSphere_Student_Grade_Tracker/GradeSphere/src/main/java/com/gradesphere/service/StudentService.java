
package com.gradesphere.service;

import com.gradesphere.model.*;
import com.gradesphere.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class StudentService {

    private final StudentRepository repo;

    public StudentService(StudentRepository repo) {
        this.repo = repo;
    }

    public List<Student> all() {
        return repo.all();
    }

    public Student create(StudentRequest r) {
        repo.insert(r);

        return repo.all().stream()
            .filter(s -> s.registerNumber()
                .equalsIgnoreCase(r.registerNumber().trim()))
            .findFirst()
            .orElseThrow();
    }

    public Student update(long id, StudentRequest r) {
        if (repo.update(id, r) == 0) {
            throw new NoSuchElementException("Student not found");
        }

        return repo.byId(id).orElseThrow();
    }

    public void delete(long id) {
        if (repo.delete(id) == 0) {
            throw new NoSuchElementException("Student not found");
        }
    }

    public Student login(String name, String reg) {
        return repo.byCredentials(name, reg)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "Invalid name or register number. Please check your details."
                )
            );
    }
}
