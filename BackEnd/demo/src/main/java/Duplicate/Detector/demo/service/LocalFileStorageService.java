package Duplicate.Detector.demo.service;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.Date;
import java.util.UUID;

@Service
public class LocalFileStorageService {
    private final FileStorageProperties properties;
    private final Path rootPath;

    public LocalFileStorageService(FileStorageProperties properties) {
        this.properties = properties;
        this.rootPath = Paths.get(properties.basePath());
    }

    public String storeFile(InputStream inputStream, String originalName) throws IOException{

        Path filePath = getFilePath(originalName);

        System.out.println(filePath);
        try(OutputStream outputStream = Files.newOutputStream(filePath, StandardOpenOption.CREATE_NEW)){
            StreamUtils.copy(inputStream, outputStream);
        }

        return rootPath.relativize(filePath).toString();
    }

    public Path getFilePath(String originalName) throws IOException{
        LocalDate today = LocalDate.now();
        Path dateDirectory = rootPath.resolve(
                today.getYear() + File.separator +
                        String.format("%02d", today.getMonthValue()) + File.separator +
                        String.format("%02d", today.getDayOfMonth()) + File.separator
        );

        Files.createDirectories(dateDirectory);

        String fileExtension = getExtension(originalName);
        String storedName = UUID.randomUUID() + (fileExtension.isEmpty() ? "" : "." + fileExtension);
        Path filePath = dateDirectory.resolve(storedName);

        return filePath;
    }

    private String getExtension(String fileName){
        int lastDot = fileName.lastIndexOf('.');
        return lastDot == -1 ? "" : fileName.substring(lastDot + 1);
    }

    public void delFile(Path path) throws IOException{
        if(path == null){
            throw new IllegalArgumentException("Invalid Path");
        }
        boolean result = Files.deleteIfExists(path);
        if (result) {
            System.out.println("File deleted successfully.");
        } else {
            System.out.println("File does not exist.");
        }
    }
}
