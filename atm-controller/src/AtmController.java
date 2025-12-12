import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.Executors;

public class AtmController {
    private static final int SOCKET_PORT = 8082;
    private static final int WEB_PORT = 8080;
    private static Map<String, ClientHandler> atms = new HashMap<>();

    public static void main(String[] args) throws IOException {
        System.out.println("Starting ATM Controller...");

        // Start Socket Server for ATMs
        new Thread(() -> startSocketServer()).start();

        // Start Web Server for Dashboard
        HttpServer webServer = HttpServer.create(new InetSocketAddress(WEB_PORT), 0);
        webServer.createContext("/", new WebHandler());
        webServer.createContext("/api/command", new CommandHandler());
        webServer.setExecutor(Executors.newCachedThreadPool());
        webServer.start();
        System.out.println("Web Dashboard available at http://localhost:" + WEB_PORT);
    }

    private static void startSocketServer() {
        try (ServerSocket serverSocket = new ServerSocket(SOCKET_PORT)) {
            System.out.println("Socket Server listening on " + SOCKET_PORT);
            while (true) {
                Socket socket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(socket);
                new Thread(handler).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    static class ClientHandler implements Runnable {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private String atmId;
        private String status = "UNKNOWN";

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    System.out.println("Received: " + inputLine);
                    processMessage(inputLine);
                }
            } catch (IOException e) {
                System.out.println("ATM " + atmId + " disconnected");
            } finally {
                if (atmId != null) atms.remove(atmId);
                try { socket.close(); } catch (IOException e) {}
            }
        }

        private void processMessage(String msg) {
            if (msg.startsWith("REGISTER:")) {
                atmId = msg.split(":")[1];
                atms.put(atmId, this);
                System.out.println("Registered ATM: " + atmId);
                out.println("REGISTRATION_OK");
            } else if (msg.startsWith("STATUS:")) {
                status = msg.split(":")[1];
                System.out.println("ATM " + atmId + " Status: " + status);
            }
        }

        public void sendCommand(String cmd) {
            if (out != null) {
                out.println(cmd);
            }
        }
    }

    static class WebHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            String path = t.getRequestURI().getPath();
            if (path.equals("/")) {
                path = "/index.html";
            }
            
            File file = new File("d:/program/esp32/atm_system/atm-web" + path);
            if (file.exists()) {
                t.sendResponseHeaders(200, file.length());
                OutputStream os = t.getResponseBody();
                FileInputStream fs = new FileInputStream(file);
                final byte[] buffer = new byte[0x10000];
                int count = 0;
                while ((count = fs.read(buffer)) >= 0) {
                    os.write(buffer, 0, count);
                }
                fs.close();
                os.close();
            } else {
                // Return 404
                String response = "404 Not Found";
                t.sendResponseHeaders(404, response.length());
                OutputStream os = t.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        }
    }

    static class CommandHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            String query = t.getRequestURI().getQuery();
            Map<String, String> params = queryToMap(query);
            String id = params.get("id");
            String cmd = params.get("cmd");

            if ("GET_DATA".equals(cmd)) {
                // Return JSON list of ATMs
                StringBuilder json = new StringBuilder("[");
                int i = 0;
                for (Map.Entry<String, ClientHandler> entry : atms.entrySet()) {
                    if (i > 0) json.append(",");
                    json.append(String.format("{\"id\":\"%s\",\"status\":\"%s\"}", entry.getKey(), entry.getValue().status));
                    i++;
                }
                json.append("]");
                
                t.getResponseHeaders().add("Content-Type", "application/json");
                t.sendResponseHeaders(200, json.length());
                OutputStream os = t.getResponseBody();
                os.write(json.toString().getBytes());
                os.close();
                return;
            }

            if (id != null && cmd != null && atms.containsKey(id)) {
                atms.get(id).sendCommand(cmd);
                String resp = "{\"status\":\"ok\"}";
                t.sendResponseHeaders(200, resp.length());
                t.getResponseBody().write(resp.getBytes());
            } else {
                String resp = "{\"status\":\"error\", \"message\":\"ATM not found\"}";
                t.sendResponseHeaders(404, resp.length());
                t.getResponseBody().write(resp.getBytes());
            }
            t.getResponseBody().close();
        }

        private Map<String, String> queryToMap(String query) {
            Map<String, String> result = new HashMap<>();
            if (query == null) return result;
            for (String param : query.split("&")) {
                String[] entry = param.split("=");
                if (entry.length > 1) {
                    result.put(entry[0], entry[1]);
                }
            }
            return result;
        }
    }
}
