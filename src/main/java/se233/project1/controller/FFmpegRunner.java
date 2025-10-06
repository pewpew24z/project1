package se233.project1.controller;

import net.bramp.ffmpeg.FFmpeg;
import net.bramp.ffmpeg.FFmpegExecutor;
import net.bramp.ffmpeg.FFprobe;
import net.bramp.ffmpeg.builder.FFmpegBuilder;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FFmpegRunner {
    private final FFmpegExecutor executor;

    public FFmpegRunner() {
        try {
            String ffmpegPath  = resolveExecutablePath("ffmpeg",  System.getenv("FFMPEG_PATH"));
            String ffprobePath = resolveExecutablePath("ffprobe", System.getenv("FFPROBE_PATH"));
            FFmpeg ffmpeg = new FFmpeg(ffmpegPath);
            FFprobe ffprobe = new FFprobe(ffprobePath);
            this.executor = new FFmpegExecutor(ffmpeg, ffprobe);
        } catch (Exception e) {
            throw new RuntimeException(
                    "FFmpeg/FFprobe not found. Install them, add to PATH, or set env FFMPEG_PATH/FFPROBE_PATH.", e);
        }
    }

    // -------- Path resolution (no atPath()) --------
    private String resolveExecutablePath(String baseName, String envOverride) throws Exception {
        // 1) ENV override
        if (envOverride != null && !envOverride.isBlank() && Files.isExecutable(Paths.get(envOverride))) {
            return envOverride;
        }

        // 2) Common locations by OS
        String os = System.getProperty("os.name").toLowerCase();
        boolean isWindows = os.contains("win");
        String exe = isWindows ? baseName + ".exe" : baseName;

        String[] common = isWindows
                ? new String[] {
                "C:\\\\ffmpeg\\\\bin\\\\" + exe,
                "C:\\\\Program Files\\\\ffmpeg\\\\bin\\\\" + exe
        }
                : new String[] {
                "/usr/local/bin/" + exe,
                "/opt/homebrew/bin/" + exe
        };

        for (String p : common) {
            Path path = Paths.get(p);
            if (Files.isExecutable(path)) return path.toString();
        }

        // 3) Walk through PATH
        String pathEnv = System.getenv("PATH");
        if (pathEnv != null) {
            String sep = File.pathSeparator;
            for (String dir : pathEnv.split(java.util.regex.Pattern.quote(sep))) {
                Path candidate = Paths.get(dir, exe);
                if (Files.isExecutable(candidate)) return candidate.toString();
            }
        }

        throw new IllegalStateException("Cannot find executable: " + baseName);
    }

    // -------- API used by service --------
    public Path buildOutPath(Path in, Path outDir, String fmt) {
        String name = in.getFileName().toString();
        int dot = name.lastIndexOf('.');
        String base = dot > 0 ? name.substring(0, dot) : name;
        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        return outDir.resolve(base + "_conv_" + ts + "." + fmt);
    }

    public void runOne(Path in, Path out, String fmt, int sampleRate, int channels, int kbps) {
        String acodec = switch (fmt) {
            case "mp3" -> "libmp3lame";
            case "m4a" -> "aac";
            case "wav" -> "pcm_s16le";
            case "flac" -> "flac";
            default -> throw new IllegalArgumentException("Unsupported format: " + fmt);
        };

        boolean lossy = fmt.equals("mp3") || fmt.equals("m4a");

        FFmpegBuilder builder = new FFmpegBuilder()
                .setInput(in.toAbsolutePath().toString())
                .addOutput(out.toAbsolutePath().toString())
                .setAudioCodec(acodec)
                .setAudioSampleRate(sampleRate)
                .setAudioChannels(channels)
                .done();

        if (lossy) {
            int bps = Math.max(32, kbps) * 1000; // kbps -> bps
            builder = new FFmpegBuilder()
                    .setInput(in.toString())
                    .addOutput(out.toString())
                    .setAudioCodec(acodec)
                    .setAudioBitRate(bps)
                    .setAudioSampleRate(sampleRate)
                    .setAudioChannels(channels)
                    .done();
        }

        executor.createJob(builder).run();
    }
}
