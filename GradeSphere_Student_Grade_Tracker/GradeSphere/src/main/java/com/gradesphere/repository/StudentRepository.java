
package com.gradesphere.repository;

import com.gradesphere.model.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.*;
import java.util.*;

@Repository
public class StudentRepository {

    private final JdbcTemplate jdbc;

    public StudentRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Student> MAPPER = (rs, n) -> {

        BigDecimal[] marks = {
            rs.getBigDecimal("mark1"),
            rs.getBigDecimal("mark2"),
            rs.getBigDecimal("mark3"),
            rs.getBigDecimal("mark4"),
            rs.getBigDecimal("mark5"),
            rs.getBigDecimal("mark6")
        };

        BigDecimal total = BigDecimal.ZERO;
        BigDecimal highest = marks[0];
        BigDecimal lowest = marks[0];

        for (BigDecimal mark : marks) {
            total = total.add(mark);
            highest = highest.max(mark);
            lowest = lowest.min(mark);
        }

        BigDecimal average = total.divide(
            BigDecimal.valueOf(6), 2, RoundingMode.HALF_UP
        );

        String grade =
            average.compareTo(new BigDecimal("90")) >= 0 ? "O" :
            average.compareTo(new BigDecimal("80")) >= 0 ? "A+" :
            average.compareTo(new BigDecimal("70")) >= 0 ? "A" :
            average.compareTo(new BigDecimal("60")) >= 0 ? "B+" :
            average.compareTo(new BigDecimal("50")) >= 0 ? "B" : "RA";

        return new Student(
            rs.getLong("id"),
            rs.getString("full_name"),
            rs.getString("register_number"),
            rs.getString("department"),
            rs.getString("academic_year"),
            marks[0], marks[1], marks[2],
            marks[3], marks[4], marks[5],
            total, average, highest, lowest, grade, null
        );
    };

    public List<Student> all() {

        List<Student> base = jdbc.query(
            "SELECT * FROM students", MAPPER
        );

        Map<String, Integer> ranks = new HashMap<>();
        Map<String, BigDecimal> previousAverages = new HashMap<>();
        Map<String, Integer> positions = new HashMap<>();

        base.sort(
            Comparator.comparing(Student::department)
                .thenComparing(Student::academicYear)
                .thenComparing(Student::average, Comparator.reverseOrder())
                .thenComparing(Student::registerNumber)
        );

        List<Student> result = new ArrayList<>();

        for (Student s : base) {

            String group = s.department() + "|" + s.academicYear();

            int position = positions.getOrDefault(group, 0) + 1;
            positions.put(group, position);

            BigDecimal previous = previousAverages.get(group);

            int rank;

            if (previous == null ||
                s.average().compareTo(previous) != 0) {
                rank = position;
            } else {
                rank = ranks.get(group);
            }

            ranks.put(group, rank);
            previousAverages.put(group, s.average());

            result.add(new Student(
                s.id(), s.fullName(), s.registerNumber(),
                s.department(), s.academicYear(),
                s.mark1(), s.mark2(), s.mark3(),
                s.mark4(), s.mark5(), s.mark6(),
                s.total(), s.average(),
                s.highestMark(), s.lowestMark(),
                s.grade(), rank
            ));
        }

        return result;
    }

    public Optional<Student> byId(long id) {
        return all().stream()
            .filter(s -> s.id() == id)
            .findFirst();
    }

    public Optional<Student> byCredentials(String name, String reg) {
        return all().stream()
            .filter(s ->
                s.registerNumber().equalsIgnoreCase(reg.trim()) &&
                s.fullName().equalsIgnoreCase(name.trim())
            )
            .findFirst();
    }

    public void insert(StudentRequest r) {
        jdbc.update(
            "INSERT INTO students(full_name,register_number,department,academic_year,mark1,mark2,mark3,mark4,mark5,mark6) VALUES(?,?,?,?,?,?,?,?,?,?)",
            r.fullName().trim(),
            r.registerNumber().trim(),
            r.department().trim(),
            r.academicYear().trim(),
            r.mark1(), r.mark2(), r.mark3(),
            r.mark4(), r.mark5(), r.mark6()
        );
    }

    public int update(long id, StudentRequest r) {
        return jdbc.update(
            "UPDATE students SET full_name=?,register_number=?,department=?,academic_year=?,mark1=?,mark2=?,mark3=?,mark4=?,mark5=?,mark6=? WHERE id=?",
            r.fullName().trim(),
            r.registerNumber().trim(),
            r.department().trim(),
            r.academicYear().trim(),
            r.mark1(), r.mark2(), r.mark3(),
            r.mark4(), r.mark5(), r.mark6(),
            id
        );
    }

    public int delete(long id) {
        return jdbc.update(
            "DELETE FROM students WHERE id=?", id
        );
    }
}
