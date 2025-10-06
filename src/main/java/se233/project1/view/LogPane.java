package se233.project1.view;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LogPane {
    private final VBox root = new VBox(10);
    private final ProgressBar progress = new ProgressBar(0);
    private final TextArea logs = new TextArea();

    public LogPane() {
        root.setPadding(new Insets(8, 0, 0, 0));
        logs.setEditable(false);
        logs.setPrefRowCount(8);
        progress.setPrefWidth(240);
        root.getChildren().addAll(progress, logs);
    }

    public Node getNode() { return root; }
    public void updateProgress(double v) { progress.setProgress(v); }
    public void clear() { logs.clear(); }

    public void log(String msg) {
        String t = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        logs.appendText("[" + t + "] " + msg + "\n");
    }
}
