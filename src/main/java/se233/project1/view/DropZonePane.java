package se233.project1.view;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

public class DropZonePane {
    private final StackPane dropZone;
    private final Label label;

    private final ObservableList<Path> files = FXCollections.observableArrayList();
    private final ListView<Path> fileList = new ListView<>(files);

    private final HBox listActions = new HBox(10);
    private final Button removeBtn = new Button("Remove Selected");
    private final Button clearBtn = new Button("Clear All");
    private final Button convertBtn = new Button("Convert…");

    public DropZonePane() {
        label = new Label("Drop audio files here (mp3, wav, m4a, flac)\n—or click to choose");
        label.setPadding(new Insets(20));
        label.setStyle("-fx-border-color:#e11d48; -fx-border-width:2; -fx-border-style:dashed; -fx-background-color:#fff5f5;");

        dropZone = new StackPane(label);
        dropZone.setMinHeight(140);

        // ===== Drag & Drop =====
        dropZone.setOnDragOver(e -> onDragOver(e));
        dropZone.setOnDragEntered(e -> {
            if (hasSupportedFiles(e)) {
                label.setStyle("-fx-border-color:#be123c; -fx-border-width:2; -fx-border-style:dashed; -fx-background-color:#fff5f5;");
            }
            e.consume();
        });
        dropZone.setOnDragExited(e -> {
            label.setStyle("-fx-border-color:#e11d48; -fx-border-width:2; -fx-border-style:dashed; -fx-background-color:#fff5f5;");
            e.consume();
        });
        dropZone.setOnDragDropped(this::onDragDropped);

        // ===== Click to choose =====
        dropZone.setOnMouseClicked(e ->
                FileChooserLike.pickFiles(dropZone.getScene().getWindow()).forEach(this::addFileIfSupported));

        // ===== File list =====
        fileList.setPlaceholder(new Label("No files added"));
        fileList.getSelectionModel().setSelectionMode(javafx.scene.control.SelectionMode.MULTIPLE);
        fileList.setPrefHeight(180);

        // ===== Actions =====
        removeBtn.setOnAction(e -> {
            var sel = List.copyOf(fileList.getSelectionModel().getSelectedItems());
            files.removeAll(sel);
        });
        clearBtn.setOnAction(e -> files.clear());

        listActions.setAlignment(Pos.CENTER_LEFT);
        listActions.getChildren().addAll(removeBtn, clearBtn, convertBtn);

    }
    public void setBusy(boolean busy) {
        convertBtn.setDisable(busy);
        clearBtn.setDisable(busy);
        removeBtn.setDisable(busy);
        fileList.setDisable(busy);
        dropZone.setDisable(busy);
    }

    private void onDragOver(DragEvent e) {
        if (e.getGestureSource() != dropZone && hasSupportedFiles(e)) {
            e.acceptTransferModes(TransferMode.COPY);
        }
        e.consume();
    }

    private void onDragDropped(DragEvent e) {
        Dragboard db = e.getDragboard();
        boolean success = false;
        if (db.hasFiles()) {
            List<Path> dropped = db.getFiles().stream()
                    .map(File::toPath)
                    .filter(Files::isRegularFile)
                    .filter(this::isSupportedExt)
                    .collect(Collectors.toList());
            if (!dropped.isEmpty()) {
                files.addAll(dropped);
                success = true;
            }
        }
        e.setDropCompleted(success);
        e.consume();
        label.setStyle("-fx-border-color:#e11d48; -fx-border-width:2; -fx-border-style:dashed; -fx-background-color:#fff5f5;");
    }

    private boolean hasSupportedFiles(DragEvent e) {
        Dragboard db = e.getDragboard();
        if (!db.hasFiles()) return false;
        return db.getFiles().stream()
                .map(File::toPath)
                .anyMatch(p -> Files.isRegularFile(p) && isSupportedExt(p));
    }

    private boolean isSupportedExt(Path p) {
        String name = p.getFileName().toString().toLowerCase();
        return name.endsWith(".mp3") || name.endsWith(".wav") || name.endsWith(".m4a") || name.endsWith(".flac");
    }

    private void addFileIfSupported(Path p) {
        if (Files.isRegularFile(p) && isSupportedExt(p)) files.add(p);
    }

    // ======= API for Controller =======
    public Node getNode() { return dropZone; }
    public ListView<Path> getFileList() { return fileList; }
    public HBox getListActions() { return listActions; }
    public Button getConvertButton() { return convertBtn; }
    public Button getClearButton() { return clearBtn; }
    public List<Path> getFiles() { return files; }    // ObservableList implements List
    public void refreshList() { }

    // ===== Simple chooser =====
    static class FileChooserLike {
        static List<Path> pickFiles(javafx.stage.Window owner) {
            javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
            fc.setTitle("Choose audio files");
            fc.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter(
                    "Audio files", "*.mp3", "*.wav", "*.m4a", "*.flac"));
            List<File> chosen = fc.showOpenMultipleDialog(owner);
            if (chosen == null) return List.of();
            return chosen.stream().map(File::toPath).collect(Collectors.toList());
        }
    }
}
