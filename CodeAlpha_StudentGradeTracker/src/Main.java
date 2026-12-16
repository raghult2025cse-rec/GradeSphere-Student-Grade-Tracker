import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final ArrayList<Student> students = new ArrayList<>();

    public static void main(String[] args) {
        boolean running = true;

        System.out.println("==================================");
        System.out.println("      STUDENT GRADE TRACKER");
        System.out.println("==================================");

        while (running) {
            displayMenu();
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    addStudent();
                    break;
                case 2:
                    displayAllStudents();
                    break;
                case 3:
                    displaySummaryReport();
                    break;
                case 4:
                    running = false;
                    System.out.println("Thank you for using Student Grade Tracker!");
                    break;
                default:
                    System.out.println("Invalid choice. Please select 1 to 4.");
            }
        }

        scanner.close();
    }

    private static void displayMenu() {
        System.out.println();
        System.out.println("1. Add student grade");
        System.out.println("2. View all students");
        System.out.println("3. View summary report");
        System.out.println("4. Exit");
    }

    private static void addStudent() {
        System.out.println("\n--- Add Student ---");

        String name = readStudentName();
        String studentId = readUniqueStudentId();
        double score = readScore("Enter score (0 to 100): ");

        students.add(new Student(studentId, name, score));
        System.out.println("Student grade added successfully.");
    }

    private static String readStudentName() {
        while (true) {
            System.out.print("Enter student name: ");
            String name = scanner.nextLine().trim();

            // Names may contain letters, spaces, periods, apostrophes, or hyphens.
            if (!name.isEmpty() && name.matches("[\\p{L}][\\p{L} .'-]*")) {
                return name;
            }

            System.out.println("Invalid name. Use letters and spaces only (period, apostrophe, and hyphen are allowed).");
        }
    }

    private static String readUniqueStudentId() {
        while (true) {
            System.out.print("Enter student ID: ");
            String studentId = scanner.nextLine().trim();

            if (studentId.isEmpty()) {
                System.out.println("Student ID cannot be empty.");
                continue;
            }

            boolean exists = false;
            for (Student student : students) {
                if (student.getStudentId().equalsIgnoreCase(studentId)) {
                    exists = true;
                    break;
                }
            }

            if (exists) {
                System.out.println("This student ID already exists. Please enter a different ID.");
            } else {
                return studentId;
            }
        }
    }

    private static double readScore(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();

            try {
                double score = Double.parseDouble(input);
                if (Double.isFinite(score) && score >= 0 && score <= 100) {
                    return score;
                }
                System.out.println("Score must be a valid number between 0 and 100.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid numeric score.");
            }
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private static void displayAllStudents() {
        System.out.println("\n--- Student Grade List ---");

        if (students.isEmpty()) {
            System.out.println("No student records available. Add a student first.");
            return;
        }

        System.out.printf("%-12s %-22s %10s%n", "Student ID", "Name", "Score");
        System.out.println("------------------------------------------------");
        for (Student student : students) {
            System.out.printf("%-12s %-22s %10.2f%n",
                    student.getStudentId(), student.getName(), student.getScore());
        }
    }

    private static void displaySummaryReport() {
        System.out.println("\n--- Summary Report ---");

        if (students.isEmpty()) {
            System.out.println("No student records available. Add a student first.");
            return;
        }

        double total = 0;
        Student highest = students.get(0);
        Student lowest = students.get(0);

        for (Student student : students) {
            total += student.getScore();

            if (student.getScore() > highest.getScore()) {
                highest = student;
            }
            if (student.getScore() < lowest.getScore()) {
                lowest = student;
            }
        }

        double average = total / students.size();

        System.out.println("Number of students : " + students.size());
        System.out.printf("Average score      : %.2f%n", average);
        System.out.printf("Highest score      : %.2f (%s)%n",
                highest.getScore(), highest.getName());
        System.out.printf("Lowest score       : %.2f (%s)%n",
                lowest.getScore(), lowest.getName());

        System.out.println("\nStudent-by-student report:");
        System.out.printf("%-12s %-22s %10s%n", "Student ID", "Name", "Score");
        System.out.println("------------------------------------------------");
        for (Student student : students) {
            System.out.printf("%-12s %-22s %10.2f%n",
                    student.getStudentId(), student.getName(), student.getScore());
        }
    }
}
