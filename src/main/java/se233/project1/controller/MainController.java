package se233.project1.controller;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;
import se233.project1.model.ConversionJob;
import se233.project1.model.ConversionService;
import se233.project1.view.ConfigPane;
import se233.project1.view.DropZonePane;
import se233.project1.view.LogPane;

import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class MainController {

    private final Stage stage;
    private final DropZonePane dropZone;
    private final ConfigPane config;
    private final LogPane logPane;

    private final ConversionService service = new ConversionService();
    private final AtomicInteger done = new AtomicInteger(0);

    public MainController(Stage stage, DropZonePane dropZone, ConfigPane config, LogPane logPane) {
        this.stage = stage;
        this.dropZone = dropZone;
        this.config = config;
        this.logPane = logPane;

        // Convert button
        dropZone.getConvertButton().setOnAction(e -> onConvert());

        // Clear button
        dropZone.getClearButton().setOnAction(e -> {
            dropZone.getFiles().clear();
            dropZone.refreshList();
        });
    }

    private void onConvert() {
        List<Path> files = dropZone.getFiles();
        if (files.isEmpty()) {
            alertInfo("No files", "Please add at least one audio file.");
            return;
        }

        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Choose output folder");
        File outDir = chooser.showDialog(stage);
        if (outDir == null) return;

        dropZone.setBusy(true);
        logPane.clear();
        done.set(0);
        logPane.updateProgress(0);

        ConversionJob job = new ConversionJob(
                files,
                outDir.toPath(),
                config.getSelectedFormat(),
                config.getSampleRate(),
                config.getChannels(),
                config.getBitrateKbps()
        );

        try {
            service.convertBatch(
                    job,
                    // onLog
                    msg -> Platform.runLater(() -> logPane.log(msg)),
                    // onOneDone
                    () -> Platform.runLater(() -> {
                        int d = done.incrementAndGet();
                        logPane.updateProgress((double) d / Math.max(1, files.size()));
                    }),
                    // onError
                    ex -> Platform.runLater(() -> {
                        String message = ex.getMessage() == null ? ex.toString() : ex.getMessage();
                        logPane.log("ERROR: " + message);
                    }),
                    // onAllDone
                    () -> Platform.runLater(() -> {
                        dropZone.setBusy(false);
                        alertInfo("Done", "All tasks completed.");
                    })
            );
        } catch (RuntimeException ex) {
            dropZone.setBusy(false);
            String hint = """
                    Please install FFmpeg and FFprobe, then add them to PATH or set environment variables:
                    - FFMPEG_PATH=/opt/homebrew/bin/ffmpeg
                    - FFPROBE_PATH=/opt/homebrew/bin/ffprobe

                    On mac (Apple Silicon):
                      brew install ffmpeg
                    """;
            alertError("FFmpeg not found", nonNull(ex.getMessage()) + "\n\n" + hint);
        }
    }

    private void alertInfo(String title, String content) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(content);
        a.showAndWait();
    }

    private void alertError(String title, String content) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(content);
        a.showAndWait();
    }

    private String nonNull(String s) {
        return (s == null || s.isBlank()) ? "(no message)" : s;
    }
}
