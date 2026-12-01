import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Main {
    static List<String> allMessages = new ArrayList<>();

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        
        server.createContext("/", exchange -> {
            send(exchange, "NexChat Backend is Running!");
        });
        
        server.createContext("/health", exchange -> {
            send(exchange, "{\"status\":\"ok\"}");
        });

        server.createContext("/api/login", exchange -> {
            addCors(exchange);
            if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                send(exchange, "");
                return;
            }
            String body = readBody(exchange);
            System.out.println("Login: " + body);
            send(exchange, "{\"status\":\"ok\", \"message\":\"Login success\"}");
        });

        server.createContext("/api/send", exchange -> {
            addCors(exchange);
            if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                send(exchange, "");
                return;
            }
            String body = readBody(exchange);
            System.out.println("New Message: " + body);
            allMessages.add(body);
            send(exchange, "{\"status\":\"ok\", \"message\":\"Message saved\"}");
        });

        server.createContext("/api/messages", exchange -> {
            addCors(exchange);
            send(exchange, "{\"messages\": " + allMessages.toString() + "}");
        });

        server.setExecutor(null);
        server.start();
        System.out.println("Server started on port " + port);
    }

    static String readBody(HttpExchange exchange) throws IOException {
        return new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    static void addCors(HttpExchange exchange) {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
    }

    static void send(HttpExchange ex, String res) throws IOException {
        byte[] bytes = res.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json");
        ex.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        ex.sendResponseHeaders(200, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.close();
    }
}
