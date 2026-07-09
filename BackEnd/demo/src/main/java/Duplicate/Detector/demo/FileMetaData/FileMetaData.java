package Duplicate.Detector.demo.FileMetaData;

import java.time.Instant;
import java.util.Date;

public class FileMetaData {
    String fileId;
    String originalName;
    String storedName;
    String mimeType;
    String ownerId;
    String storedPath;
    long size;
    Instant createdAt;

    public FileMetaData(String fileId, String originalName, String storedName, String mimeType, String ownerId, String storedPath, long size, Instant createdAt) {
        this.fileId = fileId;
        this.originalName = originalName;
        this.storedName = storedName;
        this.mimeType = mimeType;
        this.ownerId = ownerId;
        this.storedPath = storedPath;
        this.size = size;
        this.createdAt = createdAt;
    }

    public String getOriginalName() {
        return originalName;
    }

    public String getFileId() {return fileId;}

    public String getStoredName() {
        return storedName;
    }

    public String getMimeType() {
        return mimeType;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public long getSize() {
        return size;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getStoredPath() {
        return storedPath;
    }
}
