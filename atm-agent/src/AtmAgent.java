import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;

public class AtmAgent {

    public static void main(String[] args) throws IOException {
        int port = 8081;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        
        server.createContext("/api/cmd/restart", new RestartHandler());
        server.createContext("/api/ej/download", new DownloadEjHandler());
        server.setExecutor(null); // creates a default executor
        server.start();
        System.out.println("ATM Agent started on port " + port);
    }

    static class RestartHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            if ("POST".equalsIgnoreCase(t.getRequestMethod())) {
                System.out.println("Received Restart Command");
                try {
                    // Execute windows shutdown command
                    Runtime.getRuntime().exec("shutdown -r -t 0");
                    String response = "Restart command executed";
                    t.sendResponseHeaders(200, response.length());
                    OutputStream os = t.getResponseBody();
                    os.write(response.getBytes());
                    os.close();
                } catch (Exception e) {
                    String response = "Error executing restart: " + e.getMessage();
                    t.sendResponseHeaders(500, response.length());
                    OutputStream os = t.getResponseBody();
                    os.write(response.getBytes());
                    os.close();
                }
            } else {
                String response = "Method not allowed";
                t.sendResponseHeaders(405, response.length());
                OutputStream os = t.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        }
    }

    static class DownloadEjHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
             if ("GET".equalsIgnoreCase(t.getRequestMethod())) {
                File ejFile = new File("ej.log");
                if (!ejFile.exists()) {
                    // Create dummy EJ if not exists
                    Files.write(ejFile.toPath(), "DATE TIME TRANSACTION\n2025-12-12 10:00:00 START UP\n".getBytes());
                }

                t.sendResponseHeaders(200, ejFile.length());
                OutputStream os = t.getResponseBody();
                FileInputStream fs = new FileInputStream(ejFile);
                final byte[] buffer = new byte[0x10000];
                int count = 0;
                while ((count = fs.read(buffer)) >= 0) {
                    os.write(buffer,0,count);
                }
                fs.close();
                os.close();
             } else {
                 String response = "Method not allowed";
                 t.sendResponseHeaders(405, response.length());
                 OutputStream os = t.getResponseBody();
                 os.write(response.getBytes());
                 os.close();
             }
        }
    }
}
