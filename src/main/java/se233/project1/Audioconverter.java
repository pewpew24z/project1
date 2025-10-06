package se233.project1;

import se233.project1.controller.MainController;
import se233.project1.view.ConfigPane;
import se233.project1.view.DropZonePane;
import se233.project1.view.LogPane;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Audioconverter extends Application {
    @Override
    public void start(Stage stage) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(16));

        Label title = new Label("Audio Converter");
        title.setStyle("-fx-font-size: 22px;");
        root.setTop(title);

        DropZonePane dropZone = new DropZonePane();
        VBox center = new VBox(10, dropZone.getNode(), dropZone.getFileList(), dropZone.getListActions());
        root.setCenter(center);

        // Right: Config panel
        ConfigPane config = new ConfigPane();
        root.setRight(config.getNode());

        // Bottom: Log + progress
        LogPane logPane = new LogPane();
        root.setBottom(logPane.getNode());

        new MainController(stage, dropZone, config, logPane);

        Scene scene = new Scene(root, 980, 620);
        stage.setTitle("Audio Converter");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

