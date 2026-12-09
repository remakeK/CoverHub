package com.group.cover_hub.media.infrastructure;

import com.group.cover_hub.common.model.enums.ProcessingType;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class FfmpegService {
    public void process(
            Path inputPath,
            Path outputPath,
            ProcessingType processingType
    ) throws IOException, InterruptedException {

        Path outputDirectory = processingType.isDirectoryOutput()
                ? outputPath
                : outputPath.toAbsolutePath().getParent();

        Files.createDirectories(outputDirectory);

        ProcessBuilder builder = new ProcessBuilder(
                "bash",
                "/app/scripts/convert-" + processingType.getScriptName(),
                inputPath.toAbsolutePath().toString(),
                outputPath.toAbsolutePath().toString()
        );

        builder.redirectErrorStream(true);

        builder.redirectOutput(
                outputDirectory.resolve("ffmpeg.log").toFile()
        );

        Process process = builder.start();

        try {
            int exitCode = process.waitFor();

            if (exitCode != 0) {
                throw new IllegalStateException(
                        "FFmpeg завершился с кодом ошибки: " + exitCode
                );
            }

        } catch (InterruptedException e) {
            process.destroyForcibly();
            throw e;
        }
    }
}