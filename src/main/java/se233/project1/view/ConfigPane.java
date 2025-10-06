package se233.project1.view;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Slider;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class ConfigPane {
    private final VBox root = new VBox(10);

    private final ComboBox<String> outFormat = new ComboBox<>();
    private final Slider bitrate = new Slider(64, 320, 192);

    private final ProgressBar bitrateFill = new ProgressBar(0);

    private final ComboBox<Integer> sampleRate = new ComboBox<>();
    private final ComboBox<String> channels = new ComboBox<>();

    public ConfigPane() {
        root.setPadding(new Insets(8));
        root.setPrefWidth(340);
        root.setStyle("-fx-background-color:#fff; -fx-border-color:#ddd;");

        Label hdr = new Label("Configuration");
        hdr.setStyle("-fx-font-size:18px; -fx-font-weight:bold;");

        // ========== Output format ==========
        outFormat.getItems().addAll("mp3", "wav", "m4a", "flac");
        outFormat.getSelectionModel().select("mp3");

        // ========== Bitrate ==========
        bitrate.setShowTickMarks(true);
        bitrate.setShowTickLabels(true);
        bitrate.setMajorTickUnit(64);
        bitrate.setMinorTickCount(3);
        bitrate.setSnapToTicks(false);

        // progress bar (color tab)
        bitrateFill.setProgress(0);
        bitrateFill.setPrefHeight(8);
        bitrateFill.setMaxWidth(Double.MAX_VALUE);

        bitrateFill.setStyle(
                "-fx-accent: #6dd400;" +
                        "-fx-background-insets: 0;" +
                        "-fx-padding: 0;" +
                        "-fx-background-radius: 4;" +
                        "-fx-border-radius: 4;"
        );

        StackPane bitrateStack = new StackPane(bitrateFill, bitrate);
        bitrateStack.setPadding(new Insets(6, 0, 0, 0));

        // update color tab
        bitrate.valueProperty().addListener((obs, oldV, newV) -> updateBitrateFill());

        // ========== Sample rate / Channels ==========
        sampleRate.getItems().addAll(44100, 48000);
        sampleRate.getSelectionModel().select(Integer.valueOf(44100));

        channels.getItems().addAll("Mono", "Stereo");
        channels.getSelectionModel().select("Stereo");

        // ========== Layout ==========
        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(10);

        int r = 0;
        grid.add(new Label("Output format"), 0, r); grid.add(outFormat, 1, r++);

        grid.add(new Label("Quality (kbps)"), 0, r);
        grid.add(bitrateStack, 1, r++);

        grid.add(new Label("Sample rate"), 0, r); grid.add(sampleRate, 1, r++);
        grid.add(new Label("Channels"),    0, r); grid.add(channels,   1, r++);

        root.getChildren().addAll(hdr, grid);

        updateBitrateFill();
    }

    /** calculate percent of bitrate */
    private void updateBitrateFill() {
        double min = bitrate.getMin();
        double max = bitrate.getMax();
        double val = bitrate.getValue();
        double pct = (val - min) / (max - min); // 0.0..1.0

        bitrateFill.setProgress(pct);

        double hue = 120 * pct; // 0..120
        Color c = Color.hsb(hue, 0.85, 0.85);

        String hex = toHex(c);
        bitrateFill.setStyle(
                "-fx-accent: " + hex + ";" +
                        "-fx-background-insets: 0;" +
                        "-fx-padding: 0;" +
                        "-fx-background-radius: 4;" +
                        "-fx-border-radius: 4;"
        );
    }

    private static String toHex(Color color) {
        int r = (int)Math.round(color.getRed()   * 255);
        int g = (int)Math.round(color.getGreen() * 255);
        int b = (int)Math.round(color.getBlue()  * 255);
        return String.format("#%02X%02X%02X", r, g, b);
    }

    public Node getNode() { return root; }

    // ====== getters for controller ======
    public String getSelectedFormat() { return outFormat.getValue(); }
    public int getBitrateKbps() { return (int) Math.round(bitrate.getValue()); }
    public int getSampleRate() { return sampleRate.getValue(); }
    public int getChannels() { return "Mono".equals(channels.getValue()) ? 1 : 2; }
}
