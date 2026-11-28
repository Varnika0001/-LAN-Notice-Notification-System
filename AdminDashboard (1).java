import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;

public class AdminDashboard extends JFrame {

    // ================= COLORS =================

    private final Color background = new Color(15, 23, 42);
    private final Color sidebarColor = new Color(30, 41, 59);
    private final Color cardColor = new Color(30, 41, 59);
    private final Color accent = new Color(59, 130, 246);
    private final Color white = new Color(241, 245, 249);
    private final Color muted = new Color(148, 163, 184);
    private final Color green = new Color(34, 197, 94);
    private final Color red = new Color(239, 68, 68);

    // ================= NETWORK =================

    private Socket socket;
    private PrintWriter output;
    private BufferedReader input;

    private static final String SERVER_ADDRESS = "localhost";
    private static final int PORT = 5000;

    // ================= NAVIGATION =================

    private CardLayout pageLayout;
    private JPanel pageContainer;

    private JLabel pageTitle;
    private JLabel statusLabel;

    // ================= DASHBOARD DATA =================

    private JLabel onlineCountLabel;
    private JLabel notificationCountLabel;
    private JLabel priorityCountLabel;

    private int notificationCount = 0;
    private int priorityCount = 0;

    // ================= CLIENTS =================

    private DefaultListModel<ClientOption> clientModel;
    private JList<ClientOption> clientList;

    private JComboBox<ClientOption> privateClientCombo;

    // ================= MESSAGE INPUTS =================

    private JTextArea broadcastInput;
    private JTextArea quickBroadcastInput;
    private JTextArea priorityInput;
    private JTextArea privateInput;

    // ================= HISTORY =================

    private JTextArea historyArea;
    private JTextArea activityArea;

    private boolean receivingClientList = false;
    private boolean receivingHistory = false;

    // ================= CONSTRUCTOR =================

    public AdminDashboard() {

        setTitle("LANConnect - Admin Dashboard");

        setSize(1200, 760);
        setMinimumSize(new Dimension(1000, 650));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        getContentPane().setBackground(background);
        setLayout(new BorderLayout());

        clientModel = new DefaultListModel<>();

        add(createSidebar(), BorderLayout.WEST);
        add(createMainArea(), BorderLayout.CENTER);

        connectToServer();
    }

    // =================================================
    // SIDEBAR
    // =================================================

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();

        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBackground(sidebarColor);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        sidebar.setBorder(
                new EmptyBorder(25, 18, 20, 18)
        );

        JLabel logo = new JLabel("LANConnect");

        logo.setFont(new Font("Arial", Font.BOLD, 25));
        logo.setForeground(white);

        JLabel subtitle = new JLabel("NOTIFICATION SYSTEM");

        subtitle.setFont(new Font("Arial", Font.PLAIN, 11));
        subtitle.setForeground(muted);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(subtitle);
        sidebar.add(Box.createVerticalStrut(40));

        addNavigationButton(sidebar, "Dashboard", "dashboard");
        addNavigationButton(sidebar, "Broadcast Messages", "broadcast");
        addNavigationButton(sidebar, "Priority Notifications", "priority");
        addNavigationButton(sidebar, "Private Messages", "private");
        addNavigationButton(sidebar, "Online Clients", "clients");
        addNavigationButton(sidebar, "Notification History", "history");

        sidebar.add(Box.createVerticalGlue());

        JLabel adminLabel = new JLabel("Administrator");

        adminLabel.setForeground(white);
        adminLabel.setFont(new Font("Arial", Font.BOLD, 15));

        JLabel roleLabel = new JLabel("System Admin");

        roleLabel.setForeground(muted);
        roleLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        sidebar.add(adminLabel);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(roleLabel);

        return sidebar;
    }

    // =================================================
    // CLICKABLE NAVIGATION
    // =================================================

    private void addNavigationButton(
            JPanel sidebar,
            String text,
            String pageName) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        button.setForeground(muted);
        button.setBackground(sidebarColor);

        button.setHorizontalAlignment(
                SwingConstants.LEFT
        );

        button.setBorder(
                new EmptyBorder(15, 12, 15, 8)
        );

        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);

        button.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 52)
        );

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        button.addActionListener(e -> {

            pageLayout.show(pageContainer, pageName);

            pageTitle.setText(text);

            if (pageName.equals("clients")) {
                requestClientList();
            }

            if (pageName.equals("history")) {
                requestHistory();
            }

            if (pageName.equals("private")) {
                requestClientList();
            }
        });

        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(8));
    }

    // =================================================
    // MAIN AREA
    // =================================================

    private JPanel createMainArea() {

        JPanel main = new JPanel(new BorderLayout(20, 20));

        main.setBackground(background);

        main.setBorder(
                new EmptyBorder(25, 30, 25, 30)
        );

        // Header
        JPanel header = new JPanel(new BorderLayout());

        header.setOpaque(false);

        pageTitle = new JLabel("Dashboard");

        pageTitle.setFont(
                new Font("Arial", Font.BOLD, 28)
        );

        pageTitle.setForeground(white);

        statusLabel = new JLabel(
                "● SERVER STATUS: CONNECTING"
        );

        statusLabel.setForeground(Color.YELLOW);

        statusLabel.setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        header.add(pageTitle, BorderLayout.WEST);
        header.add(statusLabel, BorderLayout.EAST);

        // Pages
        pageLayout = new CardLayout();

        pageContainer = new JPanel(pageLayout);

        pageContainer.setBackground(background);

        pageContainer.add(
                createDashboardPage(),
                "dashboard"
        );

        pageContainer.add(
                createBroadcastPage(),
                "broadcast"
        );

        pageContainer.add(
                createPriorityPage(),
                "priority"
        );

        pageContainer.add(
                createPrivatePage(),
                "private"
        );

        pageContainer.add(
                createClientsPage(),
                "clients"
        );

        pageContainer.add(
                createHistoryPage(),
                "history"
        );

        main.add(header, BorderLayout.NORTH);
        main.add(pageContainer, BorderLayout.CENTER);

        return main;
    }

    // =================================================
    // DASHBOARD PAGE
    // =================================================

    private JPanel createDashboardPage() {

        JPanel page = new JPanel(new BorderLayout(18, 18));

        page.setOpaque(false);

        JPanel stats = new JPanel(
                new GridLayout(1, 3, 15, 0)
        );

        stats.setOpaque(false);

        stats.add(createOnlineCard());
        stats.add(createNotificationCard());
        stats.add(createPriorityCard());

        JPanel lower = new JPanel(
                new GridLayout(1, 2, 18, 0)
        );

        lower.setOpaque(false);

        lower.add(createQuickBroadcastPanel());
        lower.add(createActivityPanel());

        page.add(stats, BorderLayout.NORTH);
        page.add(lower, BorderLayout.CENTER);

        return page;
    }

    // =================================================
    // STATISTICS CARDS
    // =================================================

    private JPanel createOnlineCard() {

        JPanel card = createCard();

        JLabel title = createCardTitle("Online Clients");

        onlineCountLabel = createCardNumber("0");

        JLabel info = createCardInfo(
                "Connected computers"
        );

        card.add(title);
        card.add(Box.createVerticalStrut(15));
        card.add(onlineCountLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(info);

        return card;
    }

    private JPanel createNotificationCard() {

        JPanel card = createCard();

        JLabel title = createCardTitle("Notifications");

        notificationCountLabel = createCardNumber("0");

        JLabel info = createCardInfo(
                "Requests this session"
        );

        card.add(title);
        card.add(Box.createVerticalStrut(15));
        card.add(notificationCountLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(info);

        return card;
    }

    private JPanel createPriorityCard() {

        JPanel card = createCard();

        JLabel title = createCardTitle("Priority Alerts");

        priorityCountLabel = createCardNumber("0");

        JLabel info = createCardInfo(
                "Priority requests"
        );

        card.add(title);
        card.add(Box.createVerticalStrut(15));
        card.add(priorityCountLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(info);

        return card;
    }

    private JPanel createCard() {

        JPanel card = new JPanel();

        card.setBackground(cardColor);

        card.setLayout(
                new BoxLayout(card, BoxLayout.Y_AXIS)
        );

        card.setBorder(
                new EmptyBorder(20, 20, 20, 20)
        );

        return card;
    }

    private JLabel createCardTitle(String text) {

        JLabel label = new JLabel(text);

        label.setForeground(muted);

        label.setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        return label;
    }

    private JLabel createCardNumber(String text) {

        JLabel label = new JLabel(text);

        label.setForeground(white);

        label.setFont(
                new Font("Arial", Font.BOLD, 32)
        );

        return label;
    }

    private JLabel createCardInfo(String text) {

        JLabel label = new JLabel(text);

        label.setForeground(muted);

        label.setFont(
                new Font("Arial", Font.PLAIN, 11)
        );

        return label;
    }

    // =================================================
    // QUICK BROADCAST
    // =================================================

    private JPanel createQuickBroadcastPanel() {

        JPanel panel = createContentPanel();

        JLabel title = createSectionTitle(
                "Quick Broadcast"
        );

        quickBroadcastInput = createMessageArea();

        JButton sendButton = createPrimaryButton(
                "Send Broadcast"
        );

        sendButton.addActionListener(
                e -> sendBroadcast(quickBroadcastInput)
        );

        panel.add(title, BorderLayout.NORTH);

        panel.add(
                new JScrollPane(quickBroadcastInput),
                BorderLayout.CENTER
        );

        panel.add(sendButton, BorderLayout.SOUTH);

        return panel;
    }

    // =================================================
    // RECENT ACTIVITY
    // =================================================

    private JPanel createActivityPanel() {

        JPanel panel = createContentPanel();

        JLabel title = createSectionTitle(
                "Recent Activity"
        );

        activityArea = createReadOnlyArea();

        activityArea.setText(
                "Welcome to LANConnect!\n\n" +
                        "Your activity will appear here."
        );

        panel.add(title, BorderLayout.NORTH);

        panel.add(
                new JScrollPane(activityArea),
                BorderLayout.CENTER
        );

        return panel;
    }

    // =================================================
    // BROADCAST PAGE
    // =================================================

    private JPanel createBroadcastPage() {

        JPanel page = createContentPanel();

        JLabel title = createSectionTitle(
                "Broadcast Notification"
        );

        JTextArea description = createReadOnlyArea();

        description.setText(
                "Send a notification to every connected computer."
        );

        broadcastInput = createMessageArea();

        JButton sendButton = createPrimaryButton(
                "Send Broadcast to All Clients"
        );

        sendButton.addActionListener(
                e -> sendBroadcast(broadcastInput)
        );

        JPanel center = new JPanel(new BorderLayout(10, 10));

        center.setOpaque(false);

        center.add(description, BorderLayout.NORTH);

        center.add(
                new JScrollPane(broadcastInput),
                BorderLayout.CENTER
        );

        page.add(title, BorderLayout.NORTH);
        page.add(center, BorderLayout.CENTER);
        page.add(sendButton, BorderLayout.SOUTH);

        return page;
    }


    // =================================================
    // PRIORITY NOTIFICATION PAGE
    // =================================================

    private JPanel createPriorityPage() {

        JPanel page = createContentPanel();

        JLabel title = createSectionTitle("Priority Notification");

        JTextArea description = createReadOnlyArea();
        description.setText(
                "Send an important, high-priority notification to connected clients."
        );

        priorityInput = createMessageArea();

        JButton sendButton = createPrimaryButton("Send Priority Notification");
        sendButton.addActionListener(e -> sendPriorityNotification());

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setOpaque(false);
        center.add(description, BorderLayout.NORTH);
        center.add(new JScrollPane(priorityInput), BorderLayout.CENTER);

        page.add(title, BorderLayout.NORTH);
        page.add(center, BorderLayout.CENTER);
        page.add(sendButton, BorderLayout.SOUTH);

        return page;
    }

    // =================================================
    // PRIVATE MESSAGE PAGE
    // =================================================

    private JPanel createPrivatePage() {

        JPanel page = createContentPanel();

        JLabel title = createSectionTitle(
                "Private Message"
        );

        privateClientCombo = new JComboBox<>();

        styleCombo(privateClientCombo);

        privateClientCombo.addItem(
                new ClientOption("", "Select a client")
        );

        privateInput = createMessageArea();

        JButton refreshButton = createSecondaryButton(
                "Refresh Clients"
        );

        refreshButton.addActionListener(
                e -> requestClientList()
        );

        JButton sendButton = createPrimaryButton(
                "Send Private Message"
        );

        sendButton.addActionListener(
                e -> sendPrivateMessage()
        );

        JPanel recipientPanel = new JPanel(
                new BorderLayout(10, 10)
        );

        recipientPanel.setOpaque(false);

        recipientPanel.add(
                new JLabel("Recipient:"),
                BorderLayout.WEST
        );

        recipientPanel.add(
                privateClientCombo,
                BorderLayout.CENTER
        );

        recipientPanel.add(
                refreshButton,
                BorderLayout.EAST
        );

        JPanel center = new JPanel(new BorderLayout(10, 10));

        center.setOpaque(false);

        center.add(
                recipientPanel,
                BorderLayout.NORTH
        );

        center.add(
                new JScrollPane(privateInput),
                BorderLayout.CENTER
        );

        page.add(title, BorderLayout.NORTH);
        page.add(center, BorderLayout.CENTER);
        page.add(sendButton, BorderLayout.SOUTH);

        return page;
    }

    // =================================================
    // ONLINE CLIENTS PAGE
    // =================================================

    private JPanel createClientsPage() {

        JPanel page = createContentPanel();

        JLabel title = createSectionTitle(
                "Online Computers"
        );

        clientList = new JList<>(clientModel);

        clientList.setBackground(background);
        clientList.setForeground(white);

        clientList.setFont(
                new Font("Arial", Font.PLAIN, 15)
        );

        clientList.setSelectionBackground(accent);
        clientList.setSelectionForeground(Color.WHITE);

        clientList.setBorder(
                new EmptyBorder(15, 15, 15, 15)
        );

        JButton refreshButton = createPrimaryButton(
                "Refresh Online Clients"
        );

        refreshButton.addActionListener(
                e -> requestClientList()
        );

        page.add(title, BorderLayout.NORTH);

        page.add(
                new JScrollPane(clientList),
                BorderLayout.CENTER
        );

        page.add(refreshButton, BorderLayout.SOUTH);

        return page;
    }

    // =================================================
    // HISTORY PAGE
    // =================================================

    private JPanel createHistoryPage() {

        JPanel page = createContentPanel();

        JLabel title = createSectionTitle(
                "Notification History"
        );

        historyArea = createReadOnlyArea();

        JButton loadButton = createPrimaryButton(
                "Load Saved History"
        );

        loadButton.addActionListener(
                e -> requestHistory()
        );

        page.add(title, BorderLayout.NORTH);

        page.add(
                new JScrollPane(historyArea),
                BorderLayout.CENTER
        );

        page.add(loadButton, BorderLayout.SOUTH);

        return page;
    }

    // =================================================
    // COMMON UI HELPERS
    // =================================================

    private JPanel createContentPanel() {

        JPanel panel = new JPanel(
                new BorderLayout(15, 15)
        );

        panel.setBackground(cardColor);

        panel.setBorder(
                new EmptyBorder(22, 22, 22, 22)
        );

        return panel;
    }

    private JLabel createSectionTitle(String text) {

        JLabel label = new JLabel(text);

        label.setForeground(white);

        label.setFont(
                new Font("Arial", Font.BOLD, 21)
        );

        return label;
    }

    private JTextArea createMessageArea() {

        JTextArea area = new JTextArea();

        area.setBackground(background);
        area.setForeground(white);
        area.setCaretColor(white);

        area.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        area.setLineWrap(true);
        area.setWrapStyleWord(true);

        area.setBorder(
                new EmptyBorder(12, 12, 12, 12)
        );

        return area;
    }

    private JTextArea createReadOnlyArea() {

        JTextArea area = createMessageArea();

        area.setEditable(false);

        return area;
    }

    private JButton createPrimaryButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(accent);
        button.setForeground(Color.WHITE);

        button.setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        button.setFocusPainted(false);

        button.setBorder(
                new EmptyBorder(13, 15, 13, 15)
        );

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    private JButton createSecondaryButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(
                new Color(51, 65, 85)
        );

        button.setForeground(Color.WHITE);

        button.setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        button.setFocusPainted(false);

        button.setBorder(
                new EmptyBorder(10, 12, 10, 12)
        );

        return button;
    }

    private void styleCombo(JComboBox<?> combo) {

        combo.setBackground(background);
        combo.setForeground(white);

        combo.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );
    }

    // =================================================
    // SERVER CONNECTION
    // =================================================

    private void connectToServer() {

        try {

            socket = new Socket(
                    SERVER_ADDRESS,
                    PORT
            );

            output = new PrintWriter(
                    new OutputStreamWriter(
                            socket.getOutputStream(),
                            StandardCharsets.UTF_8
                    ),
                    true
            );

            input = new BufferedReader(
                    new InputStreamReader(
                            socket.getInputStream(),
                            StandardCharsets.UTF_8
                    )
            );

            // Register this dashboard as administrator
            output.println("REGISTER:ADMIN");

            Thread readerThread = new Thread(() -> {

                try {

                    String message;

                    while ((message = input.readLine()) != null) {

                        processServerMessage(message);
                    }

                } catch (IOException e) {

                    SwingUtilities.invokeLater(() -> {

                        statusLabel.setText(
                                "● SERVER STATUS: DISCONNECTED"
                        );

                        statusLabel.setForeground(red);
                    });
                }
            });

            readerThread.setDaemon(true);
            readerThread.start();

        } catch (IOException e) {

            statusLabel.setText(
                    "● SERVER STATUS: OFFLINE"
            );

            statusLabel.setForeground(red);

            JOptionPane.showMessageDialog(
                    this,
                    "Could not connect to the server.\n" +
                            "Please start Server.java first.",
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =================================================
    // SERVER RESPONSE HANDLER
    // =================================================

    private void processServerMessage(String message) {

        SwingUtilities.invokeLater(() -> {

            // Admin registration
            if (message.equals("REGISTERED:ADMIN")) {

                statusLabel.setText(
                        "● SERVER STATUS: CONNECTED"
                );

                statusLabel.setForeground(green);

                addActivity(
                        "Administrator connected"
                );

                requestClientList();

                return;
            }

            // Online count
            if (message.startsWith("CLIENT_COUNT:")) {

                String count = message.substring(
                        "CLIENT_COUNT:".length()
                );

                onlineCountLabel.setText(count);

                return;
            }

            // Client list begins
            if (message.equals("CLIENT_LIST_START")) {

                receivingClientList = true;

                clientModel.clear();

                if (privateClientCombo != null) {

                    privateClientCombo.removeAllItems();

                    privateClientCombo.addItem(
                            new ClientOption(
                                    "",
                                    "Select a client"
                            )
                    );
                }

                return;
            }

            // Client list ends
            if (message.equals("CLIENT_LIST_END")) {

                receivingClientList = false;

                return;
            }

            // Client entry
            if (message.startsWith("CLIENT:")
                    && receivingClientList) {

                String[] parts = message.split(":", 3);

                if (parts.length == 3) {

                    ClientOption option =
                            new ClientOption(
                                    parts[1],
                                    parts[2]
                            );

                    clientModel.addElement(option);

                    if (privateClientCombo != null) {

                        privateClientCombo.addItem(option);
                    }
                }

                return;
            }

            // History begins
            if (message.equals("HISTORY_START")) {

                receivingHistory = true;

                if (historyArea != null) {

                    historyArea.setText(
                            "Saved Notification History\n\n"
                    );
                }

                return;
            }

            // History ends
            if (message.equals("HISTORY_END")) {

                receivingHistory = false;

                if (historyArea != null) {

                    historyArea.append(
                            "\nHistory loaded successfully."
                    );
                }

                return;
            }

            // History record
            if (message.startsWith("HISTORY_ITEM:")
                    && receivingHistory) {

                try {

                    String encoded = message.substring(
                            "HISTORY_ITEM:".length()
                    );

                    byte[] decoded = Base64.getDecoder()
                            .decode(encoded);

                    String record = new String(
                            decoded,
                            StandardCharsets.UTF_8
                    );

                    if (historyArea != null) {

                        historyArea.append(
                                record + "\n"
                        );
                    }

                } catch (IllegalArgumentException e) {

                    if (historyArea != null) {

                        historyArea.append(
                                "Invalid history record.\n"
                        );
                    }
                }

                return;
            }

            // Private message acknowledgement
            if (message.startsWith("PRIVATE_SENT:")) {

                addActivity(
                        "Private message sent to "
                                + message.substring(
                                "PRIVATE_SENT:".length()
                        )
                );

                return;
            }

            // Server error
            if (message.startsWith("ERROR:")) {

                JOptionPane.showMessageDialog(
                        this,
                        message.substring(
                                "ERROR:".length()
                        ),
                        "Server Error",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            System.out.println(
                    "Server message: " + message
            );
        });
    }

    // =================================================
    // BROADCAST
    // =================================================

    private void sendBroadcast(JTextArea source) {

        if (source == null) {
            showMessage("Broadcast input is not initialized.");
            return;
        }

        String message = source.getText().trim();

        if (message.isEmpty()) {

            showMessage(
                    "Please enter a broadcast message."
            );

            return;
        }

        if (!isConnected()) {
            showMessage("Server is not connected.");
            return;
        }

        output.println("BROADCAST:" + message);

        notificationCount++;

        notificationCountLabel.setText(
                String.valueOf(notificationCount)
        );

        source.setText("");

        addActivity(
                "Broadcast request: " + message
        );

        showMessage(
                "Broadcast request sent to the server."
        );
    }

    // =================================================
    // PRIORITY NOTIFICATION
    // =================================================

    private void sendPriorityNotification() {

        String message = priorityInput.getText().trim();

        if (message.isEmpty()) {

            showMessage(
                    "Please enter a priority message."
            );

            return;
        }

        if (!isConnected()) {
            showMessage("Server is not connected.");
            return;
        }

        output.println("PRIORITY:" + message);

        notificationCount++;
        priorityCount++;

        notificationCountLabel.setText(
                String.valueOf(notificationCount)
        );

        priorityCountLabel.setText(
                String.valueOf(priorityCount)
        );

        priorityInput.setText("");

        addActivity(
                "Priority request: " + message
        );

        showMessage(
                "Priority notification request sent."
        );
    }

    // =================================================
    // PRIVATE MESSAGE
    // =================================================

    private void sendPrivateMessage() {

        String message = privateInput.getText().trim();

        if (message.isEmpty()) {

            showMessage(
                    "Please enter a private message."
            );

            return;
        }

        ClientOption selected =
                (ClientOption) privateClientCombo
                        .getSelectedItem();

        if (selected == null
                || selected.id.isEmpty()) {

            showMessage(
                    "Please select an online client."
            );

            return;
        }

        if (!isConnected()) {
            showMessage("Server is not connected.");
            return;
        }

        output.println(
                "PRIVATE:"
                        + selected.id
                        + ":"
                        + message
        );

        notificationCount++;

        notificationCountLabel.setText(
                String.valueOf(notificationCount)
        );

        privateInput.setText("");

        addActivity(
                "Private message request to "
                        + selected.name
        );

        showMessage(
                "Private message request sent."
        );
    }

    // =================================================
    // CLIENT LIST REQUEST
    // =================================================

    private void requestClientList() {

        if (isConnected()) {

            output.println(
                    "CLIENT_LIST_REQUEST"
            );
        }
    }

    // =================================================
    // HISTORY REQUEST
    // =================================================

    private void requestHistory() {

        if (isConnected()) {

            output.println(
                    "HISTORY_REQUEST"
            );
        }
    }

    // =================================================
    // ACTIVITY LOG
    // =================================================

    private void addActivity(String message) {

        if (activityArea == null) {
            return;
        }

        String time = LocalTime.now().format(
                DateTimeFormatter.ofPattern("hh:mm a")
        );

        activityArea.append(
                "\n\n[" + time + "]\n"
                        + message
        );
    }

    // =================================================
    // CONNECTION CHECK
    // =================================================

    private boolean isConnected() {

        return socket != null
                && socket.isConnected()
                && !socket.isClosed()
                && output != null;
    }

    // =================================================
    // MESSAGE DIALOG
    // =================================================

    private void showMessage(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "LANConnect",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // =================================================
    // CLIENT OPTION
    // =================================================

    private static class ClientOption {

        private final String id;
        private final String name;

        ClientOption(String id, String name) {

            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {

            if (id.isEmpty()) {
                return name;
            }

            return name + " (" + id + ")";
        }
    }

    // =================================================
    // CLOSE CONNECTION
    // =================================================

    @Override
    public void dispose() {

        try {

            if (socket != null
                    && !socket.isClosed()) {

                socket.close();
            }

        } catch (IOException e) {

            System.out.println(
                    "Error closing connection: "
                            + e.getMessage()
            );
        }

        super.dispose();
    }

    // =================================================
    // MAIN
    // =================================================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            AdminDashboard dashboard =
                    new AdminDashboard();

            dashboard.setVisible(true);
        });
    }
}
