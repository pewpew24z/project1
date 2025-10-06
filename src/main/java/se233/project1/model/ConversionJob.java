package se233.project1.model;

import java.nio.file.Path;
import java.util.List;

public record ConversionJob(
        List<Path> inputFiles,   //original file
        Path outputDir,          // output folder
        String outFormat,        // output file (mp3, wav, m4a, flac)
        int sampleRate,
        int channels,            // (1 = Mono, 2 = Stereo)
        int bitrateKbps          // Bitrate
) { }
