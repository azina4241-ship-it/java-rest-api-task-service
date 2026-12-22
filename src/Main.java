import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    private static final Map<Integer, String> TASKS = new ConcurrentHashMap<>();
    private static final AtomicInteger NEXT_ID = new AtomicInteger(1);

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/api/tasks", Main::handleTasks);
        server.createContext("/api/health", exchange -> sendJson(exchange, 200, "{\"status\":\"ok\"}"));
        server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool());
        server.start();
        System.out.println("Task API running at http://localhost:8080/api/tasks");
    }

    private static void handleTasks(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        if ("GET".equals(method) && "/api/tasks".equals(path)) {
            StringBuilder json = new StringBuilder("[");
            TASKS.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(entry -> {
                if (json.length() > 1) json.append(",");
                json.append(taskJson(entry.getKey(), entry.getValue()));
            });
            sendJson(exchange, 200, json.append("]").toString());
            return;
        }

        if ("POST".equals(method) && "/api/tasks".equals(path)) {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            String title = extractTitle(body);
            if (title.isBlank()) {
                sendJson(exchange, 400, "{\"error\":\"title is required\"}");
                return;
            }
            int id = NEXT_ID.getAndIncrement();
            TASKS.put(id, title);
            sendJson(exchange, 201, taskJson(id, title));
            return;
        }

        if ("DELETE".equals(method) && path.startsWith("/api/tasks/")) {
            try {
                int id = Integer.parseInt(path.substring("/api/tasks/".length()));
                if (TASKS.remove(id) == null) {
                    sendJson(exchange, 404, "{\"error\":\"task not found\"}");
                } else {
                    sendJson(exchange, 200, "{\"deleted\":true}");
                }
            } catch (NumberFormatException exception) {
                sendJson(exchange, 400, "{\"error\":\"invalid task id\"}");
            }
            return;
        }

        sendJson(exchange, 405, "{\"error\":\"method not allowed\"}");
    }

    private static String extractTitle(String body) {
        String marker = "\"title\"";
        int markerIndex = body.indexOf(marker);
        if (markerIndex < 0) return "";
        int colon = body.indexOf(':', markerIndex + marker.length());
        int firstQuote = body.indexOf('"', colon + 1);
        int secondQuote = body.indexOf('"', firstQuote + 1);
        if (colon < 0 || firstQuote < 0 || secondQuote < 0) return "";
        return body.substring(firstQuote + 1, secondQuote).trim();
    }

    private static String taskJson(int id, String title) {
        return "{\"id\":" + id + ",\"title\":\"" + title.replace("\\", "\\\\").replace("\"", "\\\"") + "\"}";
    }

    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }
}
