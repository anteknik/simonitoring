import java.io.*;
import java.net.*;
import java.util.Scanner;

public class AtmSimulator {
    private static final String CONTROLLER_HOST = "localhost";
    private static final int CONTROLLER_PORT = 8082;
    private static Socket socket;
    private static PrintWriter out;
    private static BufferedReader in;
    private static boolean running = true;
    private static String status = "OFFLINE"; // ONLINE, OFFLINE

    public static void main(String[] args) {
        System.out.println("Starting ATM Simulator...");
        
        // Start the Agent in a separate thread or just assume it's running?
        // User request says "install agent". We can simulate starting it.
        new Thread(() -> {
            try {
                com.sun.net.httpserver.HttpServer.create(new InetSocketAddress(8081), 0).start(); // Just a mock or call the real class
                // Actually better to run the real class
                AtmAgent.main(new String[]{}); 
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();

        connectToController();

        Scanner scanner = new Scanner(System.in);
        while (running) {
            System.out.println("ATM Menu: 1. Go Service 2. Go Out Service 3. Download EJ (Simulated via Agent) 4. Exit");
            String choice = scanner.nextLine();
            
            switch (choice) {
                case "1":
                    sendCommand("STATUS:ONLINE");
                    status = "ONLINE";
                    break;
                case "2":
                    sendCommand("STATUS:OFFLINE");
                    status = "OFFLINE";
                    break;
                case "3":
                    System.out.println("EJ Download is available via Agent at http://localhost:8081/api/ej/download");
                    break;
                case "4":
                    running = false;
                    try { socket.close(); } catch (IOException e) {}
                    System.exit(0);
                    break;
            }
        }
    }

    private static void connectToController() {
        try {
            socket = new Socket(CONTROLLER_HOST, CONTROLLER_PORT);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            
            new Thread(() -> {
                try {
                    String fromServer;
                    while ((fromServer = in.readLine()) != null) {
                        System.out.println("Controller: " + fromServer);
                        if (fromServer.contains("RESTART")) {
                            System.out.println("Received RESTART command from Controller. Executing OS restart...");
                            Runtime.getRuntime().exec("shutdown -r -t 0");
                        } else if (fromServer.contains("GO_SERVICE")) {
                            System.out.println("Received GO_SERVICE command from Controller");
                            status = "ONLINE";
                            sendCommand("STATUS:ONLINE");
                        } else if (fromServer.contains("GO_OUT")) {
                            System.out.println("Received GO_OUT command from Controller");
                            status = "OFFLINE";
                            sendCommand("STATUS:OFFLINE");
                        }
                    }
                } catch (IOException e) {
                    System.out.println("Disconnected from Controller");
                }
            }).start();
            
            System.out.println("Connected to ATM Controller");
            sendCommand("REGISTER:ATM001");
        } catch (IOException e) {
            System.out.println("Could not connect to Controller: " + e.getMessage());
        }
    }

    private static void sendCommand(String msg) {
        if (out != null) {
            out.println(msg);
        }
    }
}
