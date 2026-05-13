# Socket Chat Application - Technical Documentation

This document provides a comprehensive explanation of the project structure, architecture, and logic. It is designed to help you understand and present the project to your professor in detail.

---

## 1. Project Architecture (The Big Picture)
The project follows the **Client-Server Model**. 
- **The Server**: Acts as the central hub. It listens for connections and routes messages between users.
- **The Client**: The application that users interact with. It sends messages to the server and displays messages received from others.

Communication is handled via **TCP Sockets**, which ensure that data is delivered reliably and in the correct order.

---

## 2. File Structure & Organization
The project is organized into logical packages to keep the code clean and maintainable:

### `src/server/` (The Backbone)
- **`ServerApp.java`**: The main entry point for the server. It opens a `ServerSocket` on a specific port and waits for clients to connect.
- **`ClientHandler.java`**: A dedicated class that handles individual client connections. Each connected user gets their own `Thread` (Multithreading), allowing the server to handle multiple users simultaneously without lagging.

### `src/gui/` (The User Interface)
- **`Main.java`**: A small wrapper class used to launch the JavaFX application correctly.
- **`ChatClientGUI.java`**: The main controller for the client side. It manages the connection to the server and handles the switching between the networking logic and the UI updates.
- **`style.css`**: The design system. It uses a **Stealth Dark** theme with CSS variables to ensure a consistent, modern look across all components.

### `src/gui/components/` (UI Building Blocks)
- **`ChatArea.java`**: Manages the main chat screen, including the message display area (ScrollPane) and the input field.
- **`TopBar.java`**: A simplified header showing the app name ("Network Programming") and the user's avatar.
- **`MessageBubble.java`**: A factory class that creates the stylized message containers for "Self", "Other", and "Server" messages.
- **`AvatarUtil.java`**: A utility to generate colorful circular avatars based on the user's name.

### `src/util/` (Helpers)
- **`IDUtils.java`**: Contains logic for port generation and other utility functions.

---

## 3. Detailed Logic Flow

### A. How the Server Handles Multiple Users (Multithreading)
When `ServerApp` starts, it enters an infinite loop. Inside this loop, it calls `serverSocket.accept()`. This method "blocks" (waits) until a user tries to connect. Once a user connects:
1. A new `Socket` object is created for that specific connection.
2. A `ClientHandler` is created for that socket.
3. A new `Thread` is started for that handler. This means the server can immediately go back to waiting for the *next* user while the handler deals with the current one.

### B. Broadcasting Messages
The Server maintains a list of all active `ClientHandlers`. When one user sends a message:
1. The server receives it.
2. The server iterates through its list of active handlers.
3. The server sends that message to every single handler's output stream. This is how everyone sees the same message.

### C. The GUI Design Logic
The UI is built using **JavaFX**. 
- We use a `BorderPane` as the root layout.
- The **TopBar** is placed at the top.
- The **ChatArea** occupies the center.
- All styling is decoupled into `style.css`. We use `transparent` backgrounds for containers to allow the root background to show through, creating a seamless "dark mode" experience.

---

## 4. Key Concepts for Presentation
When presenting to your professor, focus on these "buzzwords":
1. **TCP/IP Sockets**: The reliable transport layer used.
2. **Multithreading**: Essential for handling concurrent users.
3. **Synchronization**: The server uses a `synchronizedList` to store clients to prevent data corruption when multiple threads try to add/remove users at the same time.
4. **Decoupled Architecture**: Separating the GUI logic from the Networking logic makes the code more professional.
5. **Event-Driven UI**: Using `Platform.runLater()` in JavaFX to update the UI from a background thread (the networking listener).

---

## 5. How to Run
1. Start `ServerApp.java` first. It will start listening on the generated port.
2. Start `Main.java` (one or more times). Each instance will auto-generate a username and connect to the server.
3. Start chatting!

---

## 6. Project Sequence (How it starts)
To give a clear walkthrough, here is the chronological sequence:
1. **Server Launch**: `ServerApp` opens port `2220550` and starts a `while(true)` loop.
2. **Client Startup**: `Main.java` starts, which triggers `ChatClientGUI`.
3. **Auto-Identification**: The client generates a random name and sends it immediately to the server.
4. **Registration**: The server receives the name, creates a `ClientHandler`, adds it to a `List`, and notifies everyone: *"User X has joined"*.
5. **Continuous Listening**: Both Client and Server start background threads to listen for incoming data without freezing the UI.

---

## 7. Error Handling & Robustness
A professional application must handle failures. We implemented several checks:
- **Null Checks**: The server ensures that if a client sends a null message (forced exit), the connection is closed gracefully without crashing.
- **Thread Safety**: We used `Collections.synchronizedList` for our client list to prevent "ConcurrentModificationException" when users join and leave at the same time.
- **Graceful Shutdown**: When a user closes the window, the client sends a signal to the server to remove them from the active list and close the socket properly.

---

## 8. Future Enhancements (Roadmap)
If this project were to be expanded into a commercial product, we would add:
1. **End-to-End Encryption**: Using AES encryption to ensure messages are private.
2. **Database Integration**: Using MySQL or PostgreSQL to save chat history.
3. **File Sharing**: Implementing a byte-stream protocol to send images and documents.
4. **User Authentication**: A real login system with passwords and profiles.

---

## 9. Technical Requirements
- **Language**: Java 17+
- **GUI Framework**: JavaFX 17+
- **Protocol**: TCP (Transmission Control Protocol)
- **Port**: 2220550 (Dynamically generated)

---
**END OF DOCUMENTATION**

