package Duplicate.Detector.demo.FileTreeMap;

import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

@Component
public class FileTreeMap {
    private final TreeMap<Instant, Path> fileTreeMap;

    public FileTreeMap() {
        this.fileTreeMap = new TreeMap<>();
    }

    public void insert(Instant createdAt, Path filePath){
        if(createdAt == null || filePath == null){
            throw new IllegalArgumentException("Invalid Time or Path");
        }
        fileTreeMap.put(createdAt, filePath);
    }

    public List<Path> getFilesInRange(Instant start, Instant end){
        if(start == null || end == null){
            throw new IllegalArgumentException("Invalid Time");
        }
        SortedMap<Instant, Path> instantMap = fileTreeMap.subMap(start, end);
        List<Path> pathList = instantMap.values().stream().toList();
        return pathList;
    }

    public List<Path> getFilesFromInstant(Instant start){
        if(start == null){
            throw new IllegalArgumentException("Invalid Time");
        }
        SortedMap<Instant, Path> instantMap = fileTreeMap.tailMap(start);
        List<Path> pathList = instantMap.values().stream().toList();
        return pathList;
    }
}
