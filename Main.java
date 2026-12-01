import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class Main {
    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        
        server.createContext("/", exchange -> {
            String res = "NexChat Backend is Running!";
            send(exchange, res);
        });
        
        server.createContext("/health", exchange -> {
            send(exchange, "{\"status\":\"ok\"}");
        });

        server.setExecutor(null);
        server.start();
        System.out.println("Server started on port " + port);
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
