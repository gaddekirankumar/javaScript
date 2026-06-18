import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        StudentRepository repo = new StudentRepository();
        String csvPath = "..\\day3\\students.csv"; // when running from java-app folder; adjust if running elsewhere

        // Try to load existing data
        try {
            repo.loadFromCsv(csvPath);
            System.out.println("Loaded " + repo.list().size() + " students from " + csvPath);
        } catch (IOException e) {
            System.out.println("No existing data found or failed to load: " + e.getMessage());
        }

        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("Student Manager");
            System.out.println("1) Add student");
            System.out.println("2) List students");
            System.out.println("3) Save to CSV");
            System.out.println("4) Load from CSV");
            System.out.println("5) Exit");
            System.out.print("Choose an option: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1":
                    System.out.print("Full name: ");
                    String name = sc.nextLine().trim();
                    System.out.print("Branch: ");
                    String branch = sc.nextLine().trim();
                    int id = repo.nextId();
                    Student s = new Student(id, name, branch);
                    repo.add(s);
                    System.out.println("Added: " + s);
                    break;
                case "2":
                    List<Student> all = repo.list();
                    if (all.isEmpty()) {
                        System.out.println("No students stored.");
                    } else {
                        System.out.printf("%-5s %-30s %-20s%n", "ID", "Name", "Branch");
                        System.out.println("-----------------------------------------------------------");
                        for (Student st : all) {
                            System.out.printf("%-5d %-30s %-20s%n", st.getId(), st.getName(), st.getBranch());
                        }
                    }
                    break;
                case "3":
                    try {
                        repo.saveToCsv(csvPath);
                        System.out.println("Saved " + repo.list().size() + " students to " + csvPath);
                    } catch (IOException e) {
                        System.out.println("Failed to save: " + e.getMessage());
                    }
                    break;
                case "4":
                    try {
                        repo.loadFromCsv(csvPath);
                        System.out.println("Loaded " + repo.list().size() + " students from " + csvPath);
                    } catch (IOException e) {
                        System.out.println("Failed to load: " + e.getMessage());
                    }
                    break;
                case "5":
                    running = false;
                    break;
                default:
                    System.out.println("Unknown option.");
            }
        }

        sc.close();
        System.out.println("Goodbye.");
    }
}
