package gui.components;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class MessageBubble {
    public static VBox create(String name, String time, String message, String styleClass, Pos alignment, Pos headerAlignment) {
        VBox messageVBox = new VBox(8);
        messageVBox.setAlignment(alignment);

        HBox header = new HBox(12);
        header.setAlignment(headerAlignment);
        
        Label timeLabel = new Label(time);
        timeLabel.getStyleClass().add("login-subtitle");
        timeLabel.setStyle("-fx-font-size: 10px; -fx-font-weight: 600;");
        
        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-text-fill: -app-primary; -fx-font-weight: 800; -fx-font-size: 13px;");
        
        if (headerAlignment == Pos.CENTER_RIGHT) {
            header.getChildren().addAll(timeLabel, nameLabel);
        } else {
            header.getChildren().addAll(nameLabel, timeLabel);
        }

        Label content = new Label(message);
        content.setWrapText(true);
        content.setMaxWidth(450);
        content.getStyleClass().add(styleClass);
        content.setStyle("-fx-line-spacing: 2px;");
        
        messageVBox.getChildren().addAll(header, content);
        return messageVBox;
    }

}
