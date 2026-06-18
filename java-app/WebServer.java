import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;

public class WebServer {
    private static final int PORT = 8080;
    private static final String STATIC_ROOT = "../day3"; // relative to java-app folder
    private final StudentRepository repo = new StudentRepository();

    public static void main(String[] args) throws Exception {
        new WebServer().start();
    }

    private void start() throws Exception {
        // Load existing CSV if present
        try {
            repo.loadFromCsv(STATIC_ROOT + "/students.csv");
            System.out.println("Loaded " + repo.list().size() + " students from CSV (if existed).");
        } catch (IOException e) {
            System.out.println("No CSV loaded: " + e.getMessage());
        }

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        server.createContext("/api/students", new StudentsHandler());
        server.createContext("/", new StaticHandler());

        server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool());
        server.start();
        System.out.println("Server listening on http://localhost:" + PORT);
    }

    private class StudentsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                String method = exchange.getRequestMethod();
                if ("GET".equalsIgnoreCase(method)) {
                    byte[] resp = repo.toJson().getBytes("UTF-8");
                    Headers h = exchange.getResponseHeaders();
                    h.add("Content-Type", "application/json; charset=utf-8");
                    exchange.sendResponseHeaders(200, resp.length);
                    try (OutputStream os = exchange.getResponseBody()) { os.write(resp); }
                } else if ("POST".equalsIgnoreCase(method)) {
                    InputStream is = exchange.getRequestBody();
                    String body = new BufferedReader(new InputStreamReader(is)).lines().collect(Collectors.joining("\n"));
                    // Expecting JSON like {"name":"...","branch":"..."}
                    String name = extractJsonField(body, "name");
                    String branch = extractJsonField(body, "branch");
                    if (name == null) name = "";
                    if (branch == null) branch = "";
                    int id = repo.nextId();
                    Student s = new Student(id, name, branch);
                    repo.add(s);
                    // Save to CSV for persistence
                    try {
                        repo.saveToCsv(STATIC_ROOT + "/students.csv");
                    } catch (IOException ex) {
                        System.err.println("Failed to save CSV: " + ex.getMessage());
                    }
                    // return created student as json
                    String resp = "{\"id\":" + s.getId() + ",\"name\":\"" + escapeJson(s.getName()) + "\",\"branch\":\"" + escapeJson(s.getBranch()) + "\"}";
                    byte[] bytes = resp.getBytes("UTF-8");
                    Headers h = exchange.getResponseHeaders();
                    h.add("Content-Type", "application/json; charset=utf-8");
                    exchange.sendResponseHeaders(201, bytes.length);
                    try (OutputStream os = exchange.getResponseBody()) { os.write(bytes); }
                } else {
                    exchange.sendResponseHeaders(405, -1);
                }
            } catch (Exception e) {
                e.printStackTrace();
                exchange.sendResponseHeaders(500, -1);
            } finally {
                exchange.close();
            }
        }
    }

    private class StaticHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) path = "/index.html";
            Path file = java.nio.file.Paths.get(STATIC_ROOT, path);
            if (!Files.exists(file) || Files.isDirectory(file)) {
                exchange.sendResponseHeaders(404, -1);
                return;
            }
            String contentType = Files.probeContentType(file);
            if (contentType == null) contentType = "application/octet-stream";
            exchange.getResponseHeaders().add("Content-Type", contentType + "; charset=utf-8");
            byte[] bytes = Files.readAllBytes(file);
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) { os.write(bytes); }
        }
    }

    // Very small helpers (not a full JSON parser)
    private static String extractJsonField(String json, String field) {
        String key = '"' + field + '"';
        int idx = json.indexOf(key);
        if (idx == -1) return null;
        // find colon after the key
        int colon = json.indexOf(':', idx + key.length());
        if (colon == -1) return null;
        // find the first quote after colon
        int quote = -1;
        for (int i = colon + 1; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '"') { quote = i; break; }
            if (!Character.isWhitespace(c)) break; // non-whitespace before quote -> unsupported
        }
        if (quote == -1) return null;
        StringBuilder out = new StringBuilder();
        boolean esc = false;
        for (int i = quote + 1; i < json.length(); i++) {
            char c = json.charAt(i);
            if (esc) { out.append(c); esc = false; }
            else if (c == '\\') { esc = true; }
            else if (c == '"') break;
            else out.append(c);
        }
        return out.toString();
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }
}
