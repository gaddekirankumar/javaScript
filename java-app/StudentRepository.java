import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class StudentRepository {
    private final List<Student> students = new ArrayList<>();

    // Thread-safe add
    public synchronized void add(Student s) {
        students.add(s);
    }

    // Return a snapshot copy
    public synchronized List<Student> list() {
        return Collections.unmodifiableList(new ArrayList<>(students));
    }

    public synchronized void clear() {
        students.clear();
    }

    public synchronized int nextId() {
        int max = 0;
        for (Student s : students) {
            if (s.getId() > max) max = s.getId();
        }
        return max + 1;
    }

    public void saveToCsv(String path) throws IOException {
        File file = new File(path);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        try (BufferedWriter w = new BufferedWriter(new FileWriter(file))) {
            // header
            w.write("id,name,branch");
            w.newLine();
            for (Student s : students) {
                w.write(s.toCsv());
                w.newLine();
            }
        }
    }

    public void loadFromCsv(String path) throws IOException {
        File file = new File(path);
        if (!file.exists()) return; // nothing to load
        try (BufferedReader r = new BufferedReader(new FileReader(file))) {
            String line;
            String header = r.readLine(); // discard header
            if (header == null) return;
            clear();
            while ((line = r.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                Student s = Student.fromCsv(line);
                if (s != null) add(s);
            }
        }
    }

    // Return JSON array of students (very small helper)
    public synchronized String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        boolean first = true;
        for (Student s : students) {
            if (!first) sb.append(',');
            first = false;
            sb.append('{');
            sb.append("\"id\":").append(s.getId()).append(',');
            sb.append("\"name\":\"").append(escapeJson(s.getName())).append("\",");
            sb.append("\"branch\":\"").append(escapeJson(s.getBranch())).append("\"");
            sb.append('}');
        }
        sb.append(']');
        return sb.toString();
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }
}
