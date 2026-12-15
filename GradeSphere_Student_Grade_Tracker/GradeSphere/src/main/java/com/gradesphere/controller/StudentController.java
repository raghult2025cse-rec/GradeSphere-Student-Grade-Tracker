
package com.gradesphere.controller;

import com.gradesphere.model.*;
import com.gradesphere.service.StudentService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    private boolean staff(HttpSession s) {
        return "STAFF".equals(s.getAttribute("role"));
    }

    @GetMapping("/students")
    public ResponseEntity<?> all(HttpSession s) {
        return staff(s)
            ? ResponseEntity.ok(service.all())
            : ResponseEntity.status(403)
                .body(Map.of("message", "Staff access required."));
    }

    @PostMapping("/students")
    public ResponseEntity<?> create(
        @Valid @RequestBody StudentRequest r,
        HttpSession s
    ) {
        if (!staff(s))
            return ResponseEntity.status(403)
                .body(Map.of("message", "Staff access required."));

        try {
            return ResponseEntity.status(201).body(service.create(r));
        } catch (DuplicateKeyException e) {
            return ResponseEntity.badRequest()
                .body(Map.of("message", "Register number already exists."));
        }
    }

    @PutMapping("/students/{id}")
    public ResponseEntity<?> update(
        @PathVariable long id,
        @Valid @RequestBody StudentRequest r,
        HttpSession s
    ) {
        if (!staff(s))
            return ResponseEntity.status(403)
                .body(Map.of("message", "Staff access required."));

        try {
            return ResponseEntity.ok(service.update(id, r));
        } catch (DuplicateKeyException e) {
            return ResponseEntity.badRequest()
                .body(Map.of("message", "Register number already exists."));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/students/{id}")
    public ResponseEntity<?> delete(
        @PathVariable long id,
        HttpSession s
    ) {
        if (!staff(s))
            return ResponseEntity.status(403)
                .body(Map.of("message", "Staff access required."));

        try {
            service.delete(id);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Department + Year-wise Top 3
    @GetMapping("/rankings")
    public ResponseEntity<?> rankings(HttpSession s) {

        if (!staff(s))
            return ResponseEntity.status(403)
                .body(Map.of("message", "Staff access required."));

        Map<String, List<Student>> result = service.all()
            .stream()
            .filter(student -> student.rank() != null && student.rank() <= 3)
            .collect(Collectors.groupingBy(
                student -> student.department() + " - " +
                           student.academicYear(),
                LinkedHashMap::new,
                Collectors.toList()
            ));

        return ResponseEntity.ok(result);
    }

    @GetMapping("/dashboard")
    public ResponseEntity<?> dashboard(HttpSession s) {

        if (!staff(s))
            return ResponseEntity.status(403)
                .body(Map.of("message", "Staff access required."));

        List<Student> all = service.all();

        double avg = all.stream()
            .mapToDouble(x -> x.average().doubleValue())
            .average().orElse(0);

        double high = all.stream()
            .mapToDouble(x -> x.highestMark().doubleValue())
            .max().orElse(0);

        double low = all.stream()
            .mapToDouble(x -> x.lowestMark().doubleValue())
            .min().orElse(0);

        return ResponseEntity.ok(Map.of(
            "totalStudents", all.size(),
            "classAverage", Math.round(avg * 100.0) / 100.0,
            "highestMark", high,
            "lowestMark", low,
            "students", all
        ));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(HttpSession s) {

        if (!"STUDENT".equals(s.getAttribute("role")))
            return ResponseEntity.status(403)
                .body(Map.of("message", "Student login required."));

        return service.all().stream()
            .filter(x -> x.id().equals(s.getAttribute("studentId")))
            .findFirst()
            .<ResponseEntity<?>>map(ResponseEntity::ok)
            .orElse(
                ResponseEntity.status(401)
                    .body(Map.of("message", "Please sign in again."))
            );
    }
}
