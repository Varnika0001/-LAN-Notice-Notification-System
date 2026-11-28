import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;

public class Server {
    private static final int PORT = 5000;
    private static final CopyOnWriteArrayList<ClientHandler> clients = new CopyOnWriteArrayList<>();
    private static final CopyOnWriteArrayList<String> history = new CopyOnWriteArrayList<>();
    private static volatile ClientHandler admin;

    public static void main(String[] args) {
        System.out.println("================================");
        System.out.println("       LANConnect Server");
        System.out.println("================================");
        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("Server started on port " + PORT);
            while (true) {
                Socket socket = server.accept();
                new Thread(new ClientHandler(socket), "LANConnect-client").start();
            }
        } catch (IOException e) {
            System.err.println("Server stopped/error: " + e.getMessage());
        }
    }

    private static void sendAdmin(String message) {
        ClientHandler a = admin;
        if (a != null) a.send(message);
    }
    private static void updateCount() { sendAdmin("CLIENT_COUNT:" + clients.size()); }

    private static void broadcast(String message, boolean priority) {
        String tag = priority ? "[PRIORITY ALERT] " : "[ADMIN NOTICE] ";
        String delivered = tag + message;
        String record = new Date() + " | " + delivered;
        history.add(record);
        for (ClientHandler c : clients) c.send(delivered);
        sendAdmin("ACTIVITY:" + Base64.getEncoder().encodeToString(record.getBytes(StandardCharsets.UTF_8)));
        System.out.println("Broadcast to " + clients.size() + " client(s): " + message);
    }

    private static void sendClientList() {
        sendAdmin("CLIENT_LIST_START");
        for (ClientHandler c : clients) {
            sendAdmin("CLIENT:" + c.id + ":" + c.displayName);
        }
        sendAdmin("CLIENT_LIST_END");
        updateCount();
    }

    private static class ClientHandler implements Runnable {
        final Socket socket;
        BufferedReader in;
        PrintWriter out;
        String id = UUID.randomUUID().toString().substring(0, 8);
        String displayName = "Computer-" + id;
        boolean isAdmin = false;

        ClientHandler(Socket s) { socket = s; }
        void send(String s) {
            PrintWriter w = out;
            if (w != null && !socket.isClosed()) { w.println(s); if (w.checkError()) close(); }
        }

        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
                send("Connected to LANConnect!");
                String line;
                while ((line = in.readLine()) != null) handle(line);
            } catch (IOException ex) {
                System.out.println("Connection ended: " + ex.getMessage());
            } finally { close(); }
        }

        void handle(String line) {
            if (line.equals("REGISTER:ADMIN")) {
                isAdmin = true; admin = this;
                send("REGISTERED:ADMIN");
                updateCount();
                return;
            }
            if (line.startsWith("REGISTER:CLIENT")) {
                String[] p = line.split(":", 3);
                if (p.length == 3 && !p[2].trim().isEmpty()) displayName = p[2].trim().replace(":", "_");
                if (!clients.contains(this)) clients.add(this);
                send("CLIENT_ID:" + id);
                send("CLIENT_REGISTERED:" + displayName);
                updateCount();
                return;
            }
            if (isAdmin) {
                if (line.startsWith("BROADCAST:")) broadcast(line.substring(10).trim(), false);
                else if (line.startsWith("PRIORITY:")) broadcast(line.substring(9).trim(), true);
                else if (line.equals("CLIENT_LIST_REQUEST")) sendClientList();
                else if (line.equals("HISTORY_REQUEST")) {
                    sendAdmin("HISTORY_START");
                    for (String item : history) {
                        sendAdmin("HISTORY_ITEM:" + Base64.getEncoder().encodeToString(item.getBytes(StandardCharsets.UTF_8)));
                    }
                    sendAdmin("HISTORY_END");
                } else if (line.startsWith("PRIVATE:")) {
                    String[] p = line.split(":", 3);
                    if (p.length == 3) {
                        ClientHandler target = clients.stream().filter(c -> c.id.equals(p[1])).findFirst().orElse(null);
                        if (target != null) {
                            String record = new Date() + " | [PRIVATE from Administrator] " + p[2];
                            history.add(record);
                            target.send("[PRIVATE MESSAGE] " + p[2]);
                            sendAdmin("PRIVATE_SENT:" + p[1]);
                        } else sendAdmin("ERROR:Selected client is no longer online.");
                    }
                }
            }
        }

        void close() {
            clients.remove(this);
            if (admin == this) admin = null;
            try { socket.close(); } catch (IOException ignored) {}
            updateCount();
        }
    }
}
