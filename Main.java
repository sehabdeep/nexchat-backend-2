import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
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

        // ===== NAYA - ASLI GOOGLE LOGIN (RENDER WALA) =====
        server.createContext("/auth/google", exchange -> {
            addCors(exchange);
            if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                send(exchange, "");
                return;
            }
            try {
                String body = readBody(exchange);
                System.out.println("Google Login Aaya: " + body);

                // Body se idToken nikalna - {"idToken":"..."}
                String idToken = body.split("\"idToken\":\"")[1].split("\"")[0];

                // 1. Google se pucho - Ye Token asli hai?
                String googleUrl = "https://oauth2.googleapis.com/tokeninfo?id_token=" + URLEncoder.encode(idToken, "UTF-8");
                HttpURLConnection conn = (HttpURLConnection) new URL(googleUrl).openConnection();
                conn.setRequestMethod("GET");
                
                String googleRes = new String(conn.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
                System.out.println("Google ne bola: " + googleRes);

                // 2. Agar Google ne email diya, matlab banda Asli hai
                if (googleRes.contains("\"email\"")) {
                    // Email nikal lo
                    String email = googleRes.split("\"email\": \"")[1].split("\"")[0];
                    String name = "Google User";
                    if (googleRes.contains("\"name\":")) {
                        try { name = googleRes.split("\"name\": \"")[1].split("\"")[0]; } catch(Exception e){}
                    }
                    String photo = "";
                    if (googleRes.contains("\"picture\":")) {
                        try { photo = googleRes.split("\"picture\": \"")[1].split("\"")[0]; } catch(Exception e){}
                    }

                    // 3. Apna NexChat Token banao - Simple wala
                    String myToken = "nexchat_" + System.currentTimeMillis() + "_" + email;

                    String resJson = "{\"success\":true, \"token\":\"" + myToken + "\", \"user\":{\"name\":\"" + name + "\", \"email\":\"" + email + "\", \"photo\":\"" + photo + "\"}}";
                    send(exchange, resJson);
                } else {
                    send(exchange, "{\"success\":false, \"message\":\"Google Token Galat Hai\"}");
                }
            } catch (Exception e) {
                e.printStackTrace();
                send(exchange, "{\"success\":false, \"message\":\"Error: " + e.getMessage() + "\"}");
            }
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
