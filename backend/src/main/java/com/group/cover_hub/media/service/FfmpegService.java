package com.group.cover_hub.media.service;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;


@Service
public class FfmpegService {
    public void processing(
            Path inputPath,
            Path outputPath,
            String mediaType
    ) throws IOException, InterruptedException {
        Path outputDirectory = mediaType.equals("image")
                ? outputPath.getParent()
                : outputPath;

        Files.createDirectories(outputDirectory);

        String suffix = switch (mediaType) {
            case "video" -> "video-to-hls.sh";
            case "audio" -> "audio-to-hls.sh";
            case "image" -> "image-to-thumbnail.sh";
            default -> throw new IllegalArgumentException(
                    "Неподдерживаемый тип медиа: " + mediaType
            );
        };

        ProcessBuilder builder = new ProcessBuilder(
                "bash",
                "/app/scripts/convert-"+suffix,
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
