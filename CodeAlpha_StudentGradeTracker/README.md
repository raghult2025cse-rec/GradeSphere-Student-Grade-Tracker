# CodeAlpha Student Grade Tracker

Java console application for managing student grades and producing a summary report.

## Features
- Add student ID, name, and score
- Store records in an `ArrayList<Student>`
- Reject empty/invalid names and duplicate student IDs
- Validate scores as numeric values from 0 to 100
- View all students
- Calculate average, highest, and lowest scores
- Display a summary report

## CodeAlpha task coverage
Implements the Student Grade Tracker requirements: input/manage grades, calculate average/highest/lowest, use an ArrayList, and display a summary report. The interface is console-based.

## Project files
- `src/Main.java` — menu, input validation, calculations, and reports
- `src/Student.java` — student record class

## Run
From the project root, run:

```bash
javac -d out src/Main.java src/Student.java
java -cp out Main
```

Requires a JDK.

## Storage
Student records are held in memory for the current run and are not retained after the program exits.
