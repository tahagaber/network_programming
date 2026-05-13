package gui;

import gui.components.ChatArea;
import gui.components.TopBar;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import util.IDUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ChatClientGUI extends Application {

    // --- Components ---
    private ChatArea chatArea;

    // --- Networking Components ---
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String username;

    @Override
    public void start(Stage primaryStage) {
        // Auto-generate username (e.g., "User_57")
        this.username = "User_" + (int) (Math.random() * 1000);
        initGUI(primaryStage);
        connectToServer();
    }

    // ==========================================
    // GUI SETUP
    // ==========================================

    private void initGUI(Stage stage) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("root");

        // Initialize components
        TopBar topBar = new TopBar(username);
        chatArea = new ChatArea(this::sendMessage);

        root.setTop(topBar);
        root.setCenter(chatArea);

        Scene scene = new Scene(root, 1100, 750);

        File cssFile = new File("src/gui/style.css");
        if (cssFile.exists()) {
            scene.getStylesheets().add(cssFile.toURI().toString());
        }

        stage.setTitle("Network Programming");
        stage.setScene(scene);
        stage.setOnCloseRequest(e -> disconnect());
        stage.show();
    }

    // ==========================================
    // NETWORKING LOGIC
    // ==========================================

    private void connectToServer() {
        int port = IDUtils.generatePort("2220550");
        String host = "localhost";

        try {
            socket = new Socket(host, port);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            out.println(username); // Identify ourselves

            Thread listenerThread = new Thread(() -> {
                try {
                    String message;
                    while ((message = in.readLine()) != null) {
                        handleIncomingMessage(message);
                    }
                } catch (IOException e) {
                    Platform.runLater(() -> chatArea.addServerMessage("Connection lost."));
                }
            });
            listenerThread.setDaemon(true);
            listenerThread.start();

        } catch (IOException e) {
            Platform.runLater(() -> chatArea.addServerMessage("Connection failed on port " + port));
        }
    }

    private void handleIncomingMessage(String message) {
        if (message.startsWith("USERLIST:")) {
            parseAndDisplayUsers(message);
        } else {
            parseAndDisplayChat(message);
        }
    }

    private void parseAndDisplayUsers(String message) {
        String userListString = message.substring(9);
        String[] users = userListString.isEmpty() ? new String[0] : userListString.split(",");
        ObservableList<String> userList = FXCollections.observableArrayList(Arrays.asList(users));

        Platform.runLater(() -> {
            chatArea.setActiveMembersCount(users.length);
        });
    }

    private void parseAndDisplayChat(String message) {
        Platform.runLater(() -> {
            Pattern pattern = Pattern.compile("^\\[(.*?)\\] (.*?): (.*)$");
            Matcher matcher = pattern.matcher(message);

            if (matcher.matches()) {
                String rawTime = matcher.group(1);
                String sender = matcher.group(2);
                String content = matcher.group(3);

                String formattedTime = rawTime;
                try {
                    java.time.LocalTime t = java.time.LocalTime.parse(rawTime,
                            java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
                    formattedTime = t.format(java.time.format.DateTimeFormatter.ofPattern("hh:mm a"));
                } catch (Exception ignored) {
                }

                if (sender.equals("Server")) {
                    chatArea.addServerMessage(content);
                } else if (sender.equals(username)) {
                    chatArea.addMyMessage(formattedTime, content);
                } else {
                    chatArea.addOtherMessage(sender, formattedTime, content);
                }
            } else {
                chatArea.addServerMessage(message);
            }
        });
    }

    private void sendMessage() {
        String message = chatArea.getInputText().trim();
        if (!message.isEmpty()) {
            if (out != null) {
                out.println(message);
                chatArea.clearInputText();
            } else {
                chatArea.addServerMessage("Offline. Please start the server first.");
            }
        }
    }

    private void disconnect() {
        try {
            if (out != null)
                out.close();
            if (in != null)
                in.close();
            if (socket != null && !socket.isClosed())
                socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
