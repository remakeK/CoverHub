package com.group.cover_hub.media.infrastructure;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Slf4j
public class TemporaryFileService {
    private final MinioStorageService minioStorageService;

    @Value("${app.media.temp-dir}")
    private String tempDirectory;

    public Path createWorkDirectory(String prefix)
            throws IOException {

        Path root = Path.of(tempDirectory);

        Files.createDirectories(root);

        return Files.createTempDirectory(root, prefix);
    }

    public Path downloadToFile(
            String objectKey,
            Path destination
    ) throws IOException {

        try (InputStream inputStream = minioStorageService.downloadObject(objectKey)) {

            Files.copy(inputStream, destination);
        }

        return destination;
    }

    public Path saveToFile(
            MultipartFile file,
            Path destination
    ) throws IOException {

        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, destination);
        }

        return destination;
    }

    public void deleteDirectory(Path directory) {
        if (directory == null || !Files.exists(directory)) {
            return;
        }

        try (Stream<Path> paths = Files.walk(directory)) {

            for (Path path : paths
                    .sorted(Comparator.reverseOrder())
                    .toList()) {

                Files.deleteIfExists(path);
            }

        } catch (IOException | UncheckedIOException e) {
            log.error(
                    "Не удалось удалить директорию {}",
                    directory,
                    e
            );
        }
    }
}