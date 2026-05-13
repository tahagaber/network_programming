package gui.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class ChatArea extends BorderPane {

    private VBox chatBox;
    private ScrollPane chatScrollPane;
    private TextField inputField;
    private Label activeMembersLabel;

    public ChatArea(Runnable onSendAction) {
        getStyleClass().add("main-chat");

        // 1. Header Bar
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20, 30, 20, 30));
        header.getStyleClass().add("header-bar");

        HBox chatInfo = new HBox(15);
        chatInfo.setAlignment(Pos.CENTER_LEFT);
        
        HBox groupedAvatars = new HBox(-12);
        Label av1 = AvatarUtil.createAvatar("A");
        av1.setPrefSize(34, 34);
        av1.getStyleClass().add("avatar");
        Label av2 = AvatarUtil.createAvatar("B");
        av2.setPrefSize(34, 34);
        av2.getStyleClass().add("avatar");
        groupedAvatars.getChildren().addAll(av1, av2);

        VBox chatTitleBox = new VBox(2);
        Label chatTitle = new Label("Global Core Node");
        chatTitle.setStyle("-fx-font-weight: 800; -fx-font-size: 16px; -fx-text-fill: -app-primary;");
        activeMembersLabel = new Label("34 ACTIVE");
        activeMembersLabel.getStyleClass().add("login-subtitle");
        activeMembersLabel.setStyle("-fx-font-size: 11px;");
        chatTitleBox.getChildren().addAll(chatTitle, activeMembersLabel);
        chatInfo.getChildren().addAll(groupedAvatars, chatTitleBox);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox rightIcons = new HBox(20);
        rightIcons.setAlignment(Pos.CENTER);
        Label searchIcon = new Label("🔍");
        Label callIcon = new Label("📞");
        Label videoIcon = new Label("🎥");
        Label moreIcon = new Label("⋮");
        searchIcon.setStyle("-fx-text-fill: -app-text-muted; -fx-font-size: 18px; -fx-cursor: hand;");
        callIcon.setStyle("-fx-text-fill: -app-text-muted; -fx-font-size: 18px; -fx-cursor: hand;");
        videoIcon.setStyle("-fx-text-fill: -app-text-muted; -fx-font-size: 18px; -fx-cursor: hand;");
        moreIcon.setStyle("-fx-text-fill: -app-text-muted; -fx-font-size: 18px; -fx-cursor: hand;");
        rightIcons.getChildren().addAll(searchIcon, callIcon, videoIcon, moreIcon);

        header.getChildren().addAll(chatInfo, spacer, rightIcons);
        setTop(header);

        // 2. Chat Box (Center)
        chatBox = new VBox(20);
        chatBox.setPadding(new Insets(30));
        chatBox.setStyle("-fx-background-color: transparent;");

        chatScrollPane = new ScrollPane(chatBox);
        chatScrollPane.setFitToWidth(true);
        chatScrollPane.getStyleClass().add("chat-scroll-pane");
        chatScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        chatBox.heightProperty().addListener((observable, oldValue, newValue) -> chatScrollPane.setVvalue(1.0)); // Auto-scroll

        setCenter(chatScrollPane);

        // 3. Input Area (Bottom)
        VBox bottomWrapper = new VBox(10);
        bottomWrapper.getStyleClass().add("input-area");
        bottomWrapper.setPadding(new Insets(20, 30, 30, 30));

        HBox inputContainer = new HBox(12);
        inputContainer.getStyleClass().add("input-field-container");
        inputContainer.setAlignment(Pos.CENTER);
        inputContainer.setPadding(new Insets(8, 10, 8, 20));

        Label attachIcon = new Label("➕");
        Label emojiIcon = new Label("☺");
        attachIcon.setStyle("-fx-text-fill: -app-text-muted; -fx-font-size: 16px; -fx-cursor: hand;");
        emojiIcon.setStyle("-fx-text-fill: -app-text-muted; -fx-font-size: 16px; -fx-cursor: hand;");

        inputField = new TextField();
        inputField.setPromptText("Type your message...");
        inputField.getStyleClass().add("input-field");
        HBox.setHgrow(inputField, Priority.ALWAYS);

        Button sendBtn = new Button("Send ➤");
        sendBtn.getStyleClass().add("teal-button");
        sendBtn.setPrefHeight(40);

        inputContainer.getChildren().addAll(attachIcon, emojiIcon, inputField, sendBtn);

        bottomWrapper.getChildren().addAll(inputContainer);
        bottomWrapper.setAlignment(Pos.CENTER);
        setBottom(bottomWrapper);

        // Action Handlers
        sendBtn.setOnAction(e -> onSendAction.run());
        inputField.setOnAction(e -> onSendAction.run());
    }

    public void setActiveMembersCount(int count) {
        activeMembersLabel.setText(count + " ACTIVE");
    }

    public String getInputText() {
        return inputField.getText();
    }

    public void clearInputText() {
        inputField.clear();
    }

    public void addMyMessage(String time, String message) {
        HBox container = new HBox(12);
        container.setAlignment(Pos.TOP_RIGHT);
        container.setPadding(new Insets(5, 5, 5, 80));

        VBox messageVBox = MessageBubble.create("You", time, message, "message-bubble-me", Pos.TOP_RIGHT, Pos.CENTER_RIGHT);
        
        Label av = AvatarUtil.createAvatar("You");
        av.setPrefSize(38, 38);
        av.getStyleClass().add("avatar");
        av.setStyle("-fx-background-radius: 8;");

        container.getChildren().addAll(messageVBox, av);
        chatBox.getChildren().add(container);
    }

    public void addOtherMessage(String sender, String time, String message) {
        HBox container = new HBox(12);
        container.setAlignment(Pos.TOP_LEFT);
        container.setPadding(new Insets(5, 80, 5, 5));

        VBox messageVBox = MessageBubble.create(sender, time, message, "message-bubble-other", Pos.TOP_LEFT, Pos.CENTER_LEFT);
        
        Label av = AvatarUtil.createAvatar(sender);
        av.setPrefSize(38, 38);
        av.getStyleClass().add("avatar");
        av.setStyle("-fx-background-radius: 8;");

        container.getChildren().addAll(av, messageVBox);
        chatBox.getChildren().add(container);
    }

    public void addServerMessage(String message) {
        HBox container = new HBox();
        container.setAlignment(Pos.CENTER);
        container.setPadding(new Insets(15, 0, 15, 0));

        Label content = new Label(message.toUpperCase());
        content.getStyleClass().add("message-bubble-server");
        content.setStyle("-fx-letter-spacing: 1px;");

        container.getChildren().add(content);
        chatBox.getChildren().add(container);
    }
}
