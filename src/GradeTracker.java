import java.io.*;
import java.nio.file.*;
import java.util.*;

public class GradeTracker {
    private static final String DATA_FILE = "students.txt";
    private Map<String, Student> students = new LinkedHashMap<>();
    private Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        GradeTracker app = new GradeTracker();
        app.loadFromFile();
        app.run();
    }

    private void run() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1": addStudent(); break;
                case "2": addScoreToStudent(); break;
                case "3": showStudentSummary(); break;
                case "4": showAllSummary(); break;
                case "5": saveToFile(); break;
                case "6": deleteStudent(); break;
                case "0": running = false; saveToFile(); System.out.println("Bye! Data saved."); break;
                default: System.out.println("Invalid choice. Try again."); break;
            }
        }
    }

    private void printMenu() {
        System.out.println("\n=== Student Grade Tracker ===");
        System.out.println("1. Add new student");
        System.out.println("2. Add score to student");
        System.out.println("3. View single student report");
        System.out.println("4. View all students summary");
        System.out.println("5. Save now");
        System.out.println("6. Delete a student");
        System.out.println("0. Exit (saves automatically)");
        System.out.print("Choice: ");
    }

    private void addStudent() {
        System.out.print("Enter student id: ");
        String id = scanner.nextLine().trim();
        if (id.isEmpty()) { System.out.println("Id cannot be empty."); return; }
        if (students.containsKey(id)) { System.out.println("Student with this id already exists."); return; }
        System.out.print("Enter student name: ");
        String name = scanner.nextLine().trim();
        Student s = new Student(id, name);
        students.put(id, s);
        System.out.println("Student added: " + s.getName());
    }

    private void addScoreToStudent() {
        System.out.print("Enter student id: ");
        String id = scanner.nextLine().trim();
        Student s = students.get(id);
        if (s == null) { System.out.println("Student not found."); return; }
        System.out.print("Enter score (numeric): ");
        try {
            double score = Double.parseDouble(scanner.nextLine().trim());
            if (score < 0) { System.out.println("Score must be >= 0."); return; }
            s.addScore(score);
            System.out.println("Score added.");
        } catch (NumberFormatException e) {
            System.out.println("Invalid number.");
        }
    }

    private void showStudentSummary() {
        System.out.print("Enter student id: ");
        String id = scanner.nextLine().trim();
        Student s = students.get(id);
        if (s == null) { System.out.println("Student not found."); return; }
        System.out.println("\n" + s);
    }

    private void showAllSummary() {
        if (students.isEmpty()) {
            System.out.println("No students available.");
            return;
        }
        System.out.println("\n--- All Students Summary ---");
        double overallAvg = 0;
        double overallHigh = Double.MIN_VALUE;
        double overallLow = Double.MAX_VALUE;
        int countWithScores = 0;

        for (Student s : students.values()) {
            System.out.println(s);
            if (!s.getScores().isEmpty()) {
                overallAvg += s.getAverage();
                overallHigh = Math.max(overallHigh, s.getHighest());
                overallLow = Math.min(overallLow, s.getLowest());
                countWithScores++;
            }
        }
        if (countWithScores > 0) {
            overallAvg = overallAvg / countWithScores;
            System.out.printf("\nOverall Average (averaged per student): %.2f%n", overallAvg);
            System.out.printf("Overall Highest Score: %.2f%n", overallHigh);
            System.out.printf("Overall Lowest Score: %.2f%n", overallLow);
        } else {
            System.out.println("\nNo scores recorded yet.");
        }
    }

    private void deleteStudent() {
        System.out.print("Enter id to delete: ");
        String id = scanner.nextLine().trim();
        Student removed = students.remove(id);
        if (removed != null) System.out.println("Removed student: " + removed.getName());
        else System.out.println("Student id not found.");
    }

    // Persistence
    private void saveToFile() {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(DATA_FILE))) {
            for (Student s : students.values()) {
                writer.write(s.toCsvLine());
                writer.newLine();
            }
            System.out.println("Saved " + students.size() + " students to " + DATA_FILE);
        } catch (IOException e) {
            System.out.println("Failed to save data: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        Path p = Paths.get(DATA_FILE);
        if (!Files.exists(p)) return;
        try (BufferedReader reader = Files.newBufferedReader(p)) {
            String line;
            while ((line = reader.readLine()) != null) {
                Student s = Student.fromCsvLine(line);
                if (s != null) students.put(s.getId(), s);
            }
            System.out.println("Loaded " + students.size() + " students from " + DATA_FILE);
        } catch (IOException e) {
            System.out.println("Failed to load data: " + e.getMessage());
        }
    }
}
