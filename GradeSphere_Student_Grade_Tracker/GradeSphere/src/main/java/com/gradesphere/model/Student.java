
package com.gradesphere.model;

import java.math.BigDecimal;

public record Student(
    Long id,
    String fullName,
    String registerNumber,
    String department,
    String academicYear,

    BigDecimal mark1,
    BigDecimal mark2,
    BigDecimal mark3,
    BigDecimal mark4,
    BigDecimal mark5,
    BigDecimal mark6,

    BigDecimal total,
    BigDecimal average,
    BigDecimal highestMark,
    BigDecimal lowestMark,
    String grade,
    Integer rank
) {}
