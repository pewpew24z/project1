package se233.project1.model;

import se233.project1.controller.FFmpegRunner;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.function.Consumer;

public class ConversionService {
    private final ExecutorService pool =
            Executors.newFixedThreadPool(Math.max(2, Runtime.getRuntime().availableProcessors() - 1));

    private volatile FFmpegRunner runner;

    private FFmpegRunner getRunner() {
        if (runner == null) {
            synchronized (this) {
                if (runner == null) {
                    runner = new FFmpegRunner();
                }
            }
        }
        return runner;
    }

    public void convertBatch(
            ConversionJob job,
            Consumer<String> onLog,
            Runnable onOneDone,
            Consumer<Throwable> onError,
            Runnable onAllDone) {

        List<Callable<Void>> tasks = new ArrayList<>();
        for (Path in : job.inputFiles()) {
            tasks.add(() -> {
                try {
                    FFmpegRunner r = getRunner();
                    var out = r.buildOutPath(in, job.outputDir(), job.outFormat());
                    r.runOne(in, out, job.outFormat(), job.sampleRate(), job.channels(), job.bitrateKbps());
                    onLog.accept("OK → " + out.getFileName());
                } catch (Throwable t) {
                    onLog.accept("ERROR on " + in.getFileName() + ": " + t.getMessage());
                    onError.accept(t);
                } finally {
                    onOneDone.run();
                }
                return null;
            });
        }

        CompletableFuture.runAsync(() -> {
            try {
                List<Future<Void>> futures = pool.invokeAll(tasks);
                for (Future<Void> f : futures) f.get();
                onAllDone.run();
            } catch (Exception e) {
                onError.accept(e);
            }
        }, pool);
    }
}
