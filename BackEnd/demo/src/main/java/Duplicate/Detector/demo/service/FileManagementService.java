package Duplicate.Detector.demo.service;

import Duplicate.Detector.demo.FileMetaData.FileMetaData;
import Duplicate.Detector.demo.FileTreeMap.FileTreeMap;
import Duplicate.Detector.demo.Trie.PathTrie;
import Duplicate.Detector.demo.hash.FileHashMap;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class FileManagementService {
    private final FileHashMap fileHashMap;
    private final PathTrie pathTrie;
    private final LocalFileStorageService localFileStorageService;
    private final FileTreeMap fileTreeMap;

    public FileManagementService(FileHashMap fileHashMap, PathTrie pathTrie, LocalFileStorageService localFileStorageService, FileTreeMap fileTreeMap) {
        this.fileHashMap = fileHashMap;
        this.pathTrie = pathTrie;
        this.localFileStorageService = localFileStorageService;
        this.fileTreeMap = fileTreeMap;
    }

    public FileMetaData fileInsert(MultipartFile file) throws IOException {
        FileMetaData fileMetaData = fileHashMap.addFile(file);
        Path filePath = localFileStorageService.getFilePath(fileMetaData.getOriginalName());
        String fileHash = fileHashMap.getFileHash(file);
        pathTrie.insert(filePath, fileHash);
        fileTreeMap.insert(fileMetaData.getCreatedAt(), filePath);
        return fileMetaData;
    }

    public List<String> getAllFiles(String prefix){
        if(prefix == null || prefix.isEmpty()){
            throw new IllegalArgumentException("Invalid Path");
        }
        return pathTrie.getAllFiles(prefix);
    }

    public Map<String, String> getAllFileswithHash(String prefix){
        if(prefix == null || prefix.isEmpty()){
            throw new IllegalArgumentException("Invalid Path");
        }
        return pathTrie.getAllFilesWithHash(prefix);
    }

    public Map<String, List<Path>> getDuplicateFilesUnderDir(String prefix){
        if(prefix == null || prefix.isEmpty()){
            throw new IllegalArgumentException("Invalid Path");
        }
        Map<String, String> fileMap = pathTrie.getAllFilesWithHash(prefix);
        List<String> hashUnderDirectory = fileMap.values().stream().toList();

        Map<String, List<Path>> duplicateFiles =  new HashMap<>();
        for(String hash: hashUnderDirectory){
            duplicateFiles.put(fileHashMap.getFile(hash).getOriginalName(), fileHashMap.getReferences(hash));
        }
        return duplicateFiles;
    }

    public List<Path> getFilesFromDate(Instant startDate){
        if(startDate == null){
            throw new IllegalArgumentException("Invalid Date or Time");
        }
        List<Path> filePaths = fileTreeMap.getFilesFromInstant(startDate);
        return filePaths;
    }

    public List<Path> getFilesinRange(Instant startDate, Instant endDate){
        if(startDate == null || endDate == null){
            throw new IllegalArgumentException("Invalid Date or Time");
        }
        List<Path> filePaths = fileTreeMap.getFilesInRange(startDate, endDate);
        return filePaths;
    }

    public boolean delFile(Path path) throws IOException{
        if(path == null || !pathTrie.containsPath(path)){
            throw new IllegalArgumentException("Invalid path");
        }
        String fileHash = pathTrie.getHash(path);
        if(fileHash == null){
            return false;
        }
        if(fileHashMap.getReferences(fileHash).contains(path)){
            return deleteReference(path, fileHash);
        }
        FileMetaData fileMetaData = fileHashMap.getFile(fileHash);
        if(fileMetaData.getStoredPath().equals(path)){
            return deleteMaster(path, fileHash);
        }
        return false;
    }

    private boolean deleteReference(Path refPath, String fileHash){
        pathTrie.delete(refPath.toString());
        fileHashMap.getReferences(fileHash).remove(refPath);

        System.out.println("Reference Deleted SuccessFully" + refPath);
        return true;
    }

    private boolean deleteMaster(Path masterPath, String hash) throws IOException{
        List<Path> references = fileHashMap.getReferences(hash);

        if (references == null || references.isEmpty()) {
            pathTrie.delete(masterPath.toString());
            fileHashMap.remove(hash);
            localFileStorageService.delFile(masterPath);
            System.out.println("Master file deleted completely (no references)");
        } else {
            // Promote first reference to master
            Path newMasterPath = references.get(0);
            references.remove(0);

//
//            // Update physical files
//            fileSystem.promoteToMaster(newMasterPath, masterPath);
//            fileSystem.deletePhysicalFile(masterPath);
//
//            // Update data structures
//            hashToMaster.put(hash, new FileMaster(newMasterPath, master.getFileMetaData()));
//            pathTrie.delete(masterPath);
//            pathTrie.insert(newMasterPath, hash);

            System.out.println("Master deleted. New master: " + newMasterPath);
            System.out.println("Remaining references: " + references.size());
        }

        return true;
    }

    public boolean promoteToMaster(String referencePath, String oldMasterPath) {
        if (referencePath == null || oldMasterPath == null) {
            System.out.println("Invalid paths provided");
            return false;
        }

        String hash = pathTrie.getHash(referencePath);
        if (hash == null) {
            System.out.println("Reference not found in trie: " + referencePath);
            return false;
        }

        FileMetaData oldMaster = fileHashMap.getFile(hash);
        if (oldMaster == null) {
            System.out.println("Master metadata not found for hash: " + hash);
            return false;
        }

        try {
            Path refPhysicalPath = Paths.get(referencePath);
            Path masterPhysicalPath = Paths.get(oldMasterPath);

            // Check if reference file exists
            if (!Files.exists(refPhysicalPath)) {
                System.out.println("Reference file not found: " + referencePath);
                return false;
            }

            // Determine promotion strategy
            PromotionStrategy strategy = determinePromotionStrategy();

            switch (strategy) {
                case MOVE_TO_MASTER_LOCATION:
                    // Move reference file to master's location
                    promoteByMoving(refPhysicalPath, masterPhysicalPath);
                    break;

                case KEEP_AT_REFERENCE_LOCATION:
                    // Keep reference file where it is, update master path
                    promoteByUpdatingMetadata(referencePath, oldMasterPath, hash, oldMaster);
                    break;

                case CREATE_COPY:
                    // Copy reference to master location and keep reference
                    promoteByCopying(refPhysicalPath, masterPhysicalPath);
                    break;
            }

            // Update data structures
            updateDataStructuresAfterPromotion(referencePath, oldMasterPath, hash, oldMaster);

            System.out.println("✅ Successfully promoted reference to master");
            System.out.println("   New master: " + oldMasterPath);
            System.out.println("   Original reference: " + referencePath);

            return true;

        } catch (IOException e) {
            System.out.println("❌ Promotion failed: " + e.getMessage());
            return false;
        }
    }

    private void updateDataStructuresAfterPromotion(String referencePath,
                                                    String masterPath,
                                                    String hash,
                                                    FileMetaData oldMaster) {
        // Create new master metadata
        FileMetaData newMaster = new FileMetaData(
                oldMaster.getFileId(),
                oldMaster.getOriginalName(),
                oldMaster.getStoredName(),
                oldMaster.getMimeType(),
                oldMaster.getOwnerId(),
                masterPath,
                oldMaster.getSize(),
                Instant.now()
        );

        // Update master mapping
        fileHashMap.put(hash, newMaster);

        // Update trie
        pathTrie.delete(referencePath);
        pathTrie.insert(masterPath, hash);

        // Remove from references list
        List<Path> references = fileHashMap.getReferences(hash);
        if (references != null) {
            references.remove(referencePath);
        }

    }

    private void promoteByMoving(Path source, Path destination) throws IOException {
        // Ensure parent directory exists
        Files.createDirectories(destination.getParent());
        // Move file
        Files.move(source, destination, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Moved reference to master location");
    }

    private void promoteByCopying(Path source, Path destination) throws IOException {
        Files.createDirectories(destination.getParent());
        Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Copied reference to master location (reference preserved)");
    }

    private void promoteByUpdatingMetadata(String referencePath, String masterPath,
                                           String hash, FileMetaData oldMaster) {
        // Just update the master path in metadata
        System.out.println("Updated master path to reference location");
        // Physical file stays at reference location
    }

    enum PromotionStrategy {
        MOVE_TO_MASTER_LOCATION,
        KEEP_AT_REFERENCE_LOCATION,
        CREATE_COPY
    }

    public PromotionStrategy determinePromotionStrategy() {
        // Option 1: Based on configuration file
        String strategy = System.getProperty("file.promotion.strategy", "MOVE");
        switch (strategy.toUpperCase()) {
            case "MOVE":
                return PromotionStrategy.MOVE_TO_MASTER_LOCATION;
            case "KEEP":
                return PromotionStrategy.KEEP_AT_REFERENCE_LOCATION;
            case "COPY":
                return PromotionStrategy.CREATE_COPY;
            default:
                return PromotionStrategy.MOVE_TO_MASTER_LOCATION;
        }
    }
}
