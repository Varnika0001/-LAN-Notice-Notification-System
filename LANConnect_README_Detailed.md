# LANConnect — LAN Notice & Notification System

LANConnect is a Java-based client–server application designed to send announcements and notifications to computers connected to the same Local Area Network (LAN). It provides an administrator dashboard for managing messages and a client window for receiving them.

The project demonstrates **Java Socket Programming, TCP communication, multithreading, Java Swing GUI development, and collection handling**.

> **Project status:** Academic/demo prototype. The current implementation provides the features listed below. It is not a production-secure messaging platform.

---

## Table of Contents

- [Features](#features)
- [Application Overview](#application-overview)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [Requirements](#requirements)
- [Getting Started](#getting-started)
- [Running in IntelliJ IDEA](#running-in-intellij-idea)
- [Running on Windows with Batch Files](#running-on-windows-with-batch-files)
- [Using LANConnect](#using-lanconnect)
- [How It Works](#how-it-works)
- [Message Protocol](#message-protocol)
- [Important Configuration for Multiple Computers](#important-configuration-for-multiple-computers)
- [Troubleshooting](#troubleshooting)
- [Limitations and Future Improvements](#limitations-and-future-improvements)
- [Learning Outcomes](#learning-outcomes)

---

## Features

### 1. Administrator Dashboard
- A graphical administrator interface built with Java Swing.
- Sidebar navigation for the different dashboard sections.
- Dashboard overview with counters for connected clients, notification requests, and priority requests.
- Activity area for displaying recent server activity.
- Connection status indicator.

### 2. Broadcast Notifications
- Send a general announcement to all currently connected client computers.
- A quick-broadcast panel is available on the dashboard.
- A separate Broadcast Messages page provides a dedicated message area.
- Clients receive the announcement in their LANConnect message window.

### 3. Priority Notifications
- Send an important announcement to all connected clients.
- Priority messages are visibly marked with a **[PRIORITY ALERT]** prefix.
- Priority requests are counted separately in the dashboard.

### 4. Private Messages
- Select a connected client from the available client list.
- Send a message to the selected client instead of broadcasting it to everyone.
- The recipient sees a **[PRIVATE MESSAGE]** prefix.
- The dashboard can refresh the client list before sending.

### 5. Online Client Management
- View the clients currently registered with the server.
- Each client is assigned a short unique connection ID.
- The client display name is based on the computer's current operating-system username.
- Refresh the list to request the latest connected-client information.
- The server updates the administrator with the current connected-client count.

### 6. Notification History
- View the notification history maintained by the server.
- The history includes broadcast, priority, and private-message records.
- Request and load the history from the dashboard.

**Note:** History is stored in the server's memory. It is cleared when the server process stops; the current version does not use a database or permanent file storage.

### 7. Client Application
- A separate Swing window runs on each receiving computer.
- Displays connection status.
- Shows received broadcast, priority, and private messages.
- Uses a background thread to listen for incoming messages so the GUI remains responsive.

### 8. Concurrent Client Connections
- The server accepts multiple client connections.
- Each connection is handled by a separate thread.
- A thread-safe collection is used to maintain connected clients.

### 9. TCP-Based Communication
- Uses Java `ServerSocket` and `Socket`.
- Messages are exchanged over a TCP connection.
- The server listens on port **5000** by default.
- UTF-8 encoding is used for text communication.

---

## Application Overview

LANConnect follows a basic **client–server architecture**.

```text
                 LANConnect Administrator
                  (Java Swing Dashboard)
                           |
                           | TCP Socket
                           | Port 5000
                           v
                  +-------------------+
                  |  LANConnect      |
                  |  Server          |
                  |  Server.java     |
                  +-------------------+
                    /       |       \
                   /        |        \
          TCP Socket   TCP Socket   TCP Socket
              |            |            |
              v            v            v
        +-----------+ +-----------+ +-----------+
        | Client 1  | | Client 2  | | Client 3  |
        | Client UI | | Client UI | | Client UI |
        +-----------+ +-----------+ +-----------+
```

The administrator dashboard sends commands to the server. The server processes the command and forwards the appropriate message to connected clients.

---

## Technology Stack

| Technology | Purpose |
|---|---|
| Java | Core application and networking logic |
| Java Swing | Administrator and client graphical interfaces |
| `ServerSocket` | Accepts incoming TCP connections |
| `Socket` | Establishes communication between applications |
| `BufferedReader` | Reads incoming text messages |
| `PrintWriter` | Sends text messages over the socket |
| `Thread` / `Runnable` | Handles clients concurrently |
| `CopyOnWriteArrayList` | Stores connected clients and history safely during concurrent access |
| `CardLayout` | Switches between dashboard pages |
| `ActionListener` | Handles button and GUI actions |
| Base64 | Encodes selected history/activity records for transport |

---

## Project Structure

```text
LANConnect/
│
├── src/
│   ├── Server.java
│   ├── Client.java
│   ├── AdminDashboard.java
│   └── Main.java
│
├── README.md
├── .gitignore
├── build.bat
├── run-server.bat
├── run-admin.bat
└── run-client.bat
```

### File Description

| File | Description |
|---|---|
| `Server.java` | Starts the TCP server, accepts connections, registers clients/admin, routes messages, and maintains connected-client and history lists. |
| `Client.java` | Creates the client GUI, connects to the server, registers the client, and displays incoming messages. |
| `AdminDashboard.java` | Contains the administrator dashboard, navigation, message forms, client list, counters, activity area, and history view. |
| `Main.java` | Entry point for launching the administrator dashboard. |
| `build.bat` | Compiles the Java source files into the `build` directory on Windows. |
| `run-server.bat` | Compiles and launches the server. |
| `run-admin.bat` | Compiles and launches the administrator dashboard. |
| `run-client.bat` | Compiles and launches the client application. |
| `.gitignore` | Excludes generated build files and IDE-specific files from Git. |

---

## Requirements

- **JDK 21** or a compatible JDK.
- IntelliJ IDEA, Eclipse, VS Code with Java extensions, or another Java IDE (optional).
- Windows is supported by the included `.bat` scripts.
- For multiple computers, they must be connected to the same LAN and able to communicate with the server computer.
- The server computer's firewall may need to allow Java or TCP port `5000` on a trusted/private network.

Check that Java is installed:

```bash
java -version
javac -version
```

Both commands should display a Java version.

---

## Getting Started

### 1. Download or Clone the Repository

Clone the repository after uploading it to GitHub:

```bash
git clone https://github.com/YOUR-USERNAME/LANConnect.git
```

Or download the repository as a ZIP and extract it.

### 2. Open the Project

Open the `LANConnect` folder in your IDE. Ensure the `src` folder is marked as a source folder if your IDE requires it.

### 3. Compile the Project

From the project root on Windows, run:

```bat
build.bat
```

The compiled `.class` files will be placed in the `build` directory.

Alternatively, compile manually:

```bat
javac -encoding UTF-8 -d build src\Server.java src\Client.java src\AdminDashboard.java src\Main.java
```

Create the `build` directory first if it does not exist.

---

## Running in IntelliJ IDEA

Run the applications in this order:

1. Open `Server.java` and run its `main()` method.
2. Keep the server running.
3. Open `Client.java` and run its `main()` method for each client instance.
4. Open `AdminDashboard.java` and run its `main()` method, or run `Main.java`.

The server console should report that it has started on port `5000`.

**Important:** Do not close the server while testing. The administrator and clients need it to remain active.

---

## Running on Windows with Batch Files

From the project folder, open Command Prompt or use the included scripts:

| Script | Action |
|---|---|
| `run-server.bat` | Compiles and starts the server |
| `run-client.bat` | Compiles and starts a client window |
| `run-admin.bat` | Compiles and starts the administrator dashboard |
| `build.bat` | Compiles all project source files |

For a basic local test, run the server first, then one or more clients, and finally the administrator dashboard.

---

## Using LANConnect

1. Start the server.
2. Start the client application(s).
3. Start the administrator dashboard.
4. Check the dashboard's online-client count.
5. Use **Quick Broadcast** or **Broadcast Messages** to send a general announcement.
6. Use **Priority Notifications** to send an important alert.
7. Use **Private Messages** to select a client and send a direct message.
8. Open **Online Clients** and refresh the list to view registered clients.
9. Open **Notification History** and load the history maintained by the server.

---

## How It Works

### Server
- Opens a `ServerSocket` on port `5000`.
- Waits for incoming connections using `accept()`.
- Creates a client-handler object for each connection.
- Starts a separate thread to handle that connection.
- Processes registration and administrator commands.
- Sends messages to the relevant connected client(s).

### Administrator
- Connects to the server using a TCP socket.
- Registers itself as the administrator.
- Sends broadcast, priority, private-message, client-list, and history commands.
- Receives server responses and updates dashboard components.

### Client
- Connects to the server.
- Registers with a display name.
- Listens for incoming server messages in a background thread.
- Updates the client message area using Swing's event-dispatch thread.

---

## Message Protocol

The current application uses simple text-based commands over TCP.

| Command | Purpose |
|---|---|
| `REGISTER:ADMIN` | Registers the dashboard as the administrator |
| `REGISTER:CLIENT:<name>` | Registers a client with a display name |
| `BROADCAST:<message>` | Sends a general announcement to connected clients |
| `PRIORITY:<message>` | Sends a priority announcement to connected clients |
| `PRIVATE:<clientId>:<message>` | Sends a message to a selected client |
| `CLIENT_LIST_REQUEST` | Requests the current client list |
| `HISTORY_REQUEST` | Requests the server's message history |

The server also sends response/status messages, including client count, client-list boundaries, history boundaries, and private-message status.

---

## Important Configuration for Multiple Computers

The current source uses `localhost` as the server address in the administrator and client applications. **`localhost` means the same computer on which the application is running.** Therefore, the current default is suitable for testing multiple application windows on one computer.

To test across separate computers on a LAN:

1. Run `Server.java` on the host computer.
2. Find the host computer's private IPv4 address (for example, using `ipconfig` on Windows).
3. In `AdminDashboard.java` and `Client.java`, replace the server address `"localhost"` with the host computer's LAN IPv4 address.
4. Keep the port set to `5000`.
5. Allow the application or port through the host computer's firewall for the private network.
6. Start clients on the other computers.

Use only a trusted network for testing.

---

## Troubleshooting

### `Connection refused` or the client cannot connect
- Confirm that the server is running first.
- Verify that the server and client use the same port (`5000`).
- Check the server address. Use `localhost` only when the server is on the same computer.
- For LAN testing, use the server computer's private IP address.

### `Address already in use`
- Another process may already be using port `5000`.
- Close the previous server instance or configure all project components to use another available port consistently.

### `javac is not recognized`
- Install a JDK, not only a JRE.
- Add the JDK `bin` directory to the Windows `PATH`.
- Restart the terminal or IDE after updating environment variables.

### The client list is empty
- Start the client application and wait for it to register.
- Refresh the Online Clients page.
- Ensure the client is connected to the same server.

### Messages are not appearing
- Check that the administrator dashboard is connected to the server.
- Check that the intended client is connected.
- Review the server console for connection errors.
- Confirm that the correct application instance and server address are being used.

---

## Limitations and Future Improvements

The current version is intended for learning and demonstration. Possible improvements include:

- Add administrator authentication and client authorization.
- Add secure/encrypted communication.
- Store notification history persistently using a database or file.
- Add delivery acknowledgements and message timestamps in the client UI.
- Add reconnect logic when the server disconnects.
- Allow configurable server IP address and port through settings.
- Add client-side notification sounds or desktop notifications.
- Improve error reporting and server logging.
- Package the application for easier installation.

**Security note:** The current prototype uses a simple registration command and does not implement robust authentication or encryption. Do not use it to transmit confidential or sensitive information.

---

## Learning Outcomes

This project provides practical experience with:

- Client–server architecture.
- TCP socket communication in Java.
- Concurrent programming and thread management.
- Java Swing GUI components and event handling.
- Collections and thread-safe data structures.
- Input/output streams.
- Basic application debugging and network troubleshooting.

---

## Author

Created as a Java networking and GUI project for academic learning and demonstration.

---

## License

If you intend to make this project open source, add a license file (for example, the MIT License) and update this section to reflect the license you choose.
