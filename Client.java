import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class Client extends JFrame {
    private static final int PORT = 5000;
    private JTextArea messages;
    private JLabel status;

    public Client() {
        setTitle("LANConnect - Client");
        setSize(620, 440);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10,10));
        status = new JLabel("Connecting to LANConnect...");
        messages = new JTextArea();
        messages.setEditable(false);
        messages.setLineWrap(true);
        messages.setWrapStyleWord(true);
        add(status, BorderLayout.NORTH);
        add(new JScrollPane(messages), BorderLayout.CENTER);
        connect();
    }

    private void connect() {
        new Thread(() -> {
            try (Socket socket = new Socket("localhost", PORT);
                 BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                 PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) {
                out.println("REGISTER:CLIENT:" + System.getProperty("user.name", "Client-PC"));
                SwingUtilities.invokeLater(() -> status.setText("● CONNECTED TO SERVER"));
                String line;
                while ((line = in.readLine()) != null) {
                    final String msg = line;
                    if (msg.startsWith("CLIENT_ID:") || msg.startsWith("CLIENT_REGISTERED:") || msg.startsWith("Connected to")) continue;
                    SwingUtilities.invokeLater(() -> messages.append(msg + "\n\n"));
                }
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> status.setText("● DISCONNECTED: " + e.getMessage()));
            }
        }, "LANConnect-client-reader").start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Client().setVisible(true));
    }
}
