package Duplicate.Detector.demo.service;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

@ConfigurationProperties(prefix = "app.file-storage")
@Component
public record FileStorageProperties(
        String basePath,
        Map<String, Set<String>> fileTypesWithAllowedMimeTypes
) {
    public FileStorageProperties(){
        this(
                "E:\\DSA\\SemProject\\Files",
                Map.of(
                        "image", Set.of(
                                "image/jpeg",
                                "image/png",
                                "image/gif",
                                "image/webp",
                                "image/bmp",
                                "image/svg+xml",
                                "image/tiff"
                        ),
                        "documents", Set.of(
                                "application/pdf",
                                "application/msword", // .doc
                                "application/vnd.openxmlformats-officedocument.wordprocessingml.document", // .docx
                                "application/vnd.ms-excel", // .xls
                                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", // .xlsx
                                "application/vnd.ms-powerpoint", // .ppt
                                "application/vnd.openxmlformats-officedocument.presentationml.presentation", // .pptx
                                "text/plain",
                                "text/csv",
                                "application/rtf"
                        ),
                        "audio", Set.of(
                                "audio/mpeg", // Covers mp3
                                "audio/wav",
                                "audio/ogg",
                                "audio/flac",
                                "audio/aac",
                                "audio/webm"
                        ),
                        "video", Set.of(
                                "video/mp4",
                                "video/mpeg",
                                "video/webm",
                                "video/quicktime", // .mov
                                "video/x-msvideo" // .avi
                        ),
                        "archives", Set.of(
                                "application/zip",
                                "application/x-zip-compressed",
                                "application/x-rar-compressed",
                                "application/vnd.rar",
                                "application/x-7z-compressed",
                                "application/x-tar"
                        )
                )
        );
    }

    public boolean isMimeTypeAllowed(String mimeType){
        if(mimeType == null) return false;

        return fileTypesWithAllowedMimeTypes.values().stream().anyMatch(set -> set.contains(mimeType.toLowerCase().strip()));
    }
}
