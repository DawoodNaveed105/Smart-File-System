package Duplicate.Detector.demo.hash;

import Duplicate.Detector.demo.FileMetaData.FileMetaData;
import Duplicate.Detector.demo.service.FileService;
import Duplicate.Detector.demo.service.LocalFileStorageService;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class FileHashMap {
    private final Map<String, FileMetaData> fileHashMap;
    private final Map<String, List<Path>> fileReferences;
    private final HashFunction hashFunction;
    private final LocalFileStorageService localFileStorageService;
    private final FileService fileService;

    public FileHashMap(FileService fileService ,LocalFileStorageService localFileStorageService) {
        this.fileHashMap = new ConcurrentHashMap<>();
        this.hashFunction = new HashFunction();
        this.fileReferences = new ConcurrentHashMap<>();
        this.localFileStorageService = localFileStorageService;
        this.fileService = fileService;
    }

    public FileMetaData addFile(MultipartFile file) throws IOException {
        byte[] fileContent = file.getBytes();
        if(ObjectUtils.isEmpty(fileContent)){
            throw new IllegalArgumentException("File is Corrupted");
        }

        FileMetaData fileMetaData;
        String fileHash = hashFunction.getHash(fileContent);
//        System.out.println(fileHashMap.containsKey(fileHash));
        if(fileHashMap.containsKey(fileHash)){
            fileMetaData = fileHashMap.get(fileHash);
            fileReferences.computeIfAbsent(fileHash, (path) -> new ArrayList<>()).add(localFileStorageService.getFilePath(file.getOriginalFilename()));
//            System.out.println("REFERENCE CREATED: " + file.getOriginalFilename() + " → points to master: " + fileHashMap.get(fileHash).getOriginalName());
        }else{
            String userId = "12536";
            fileMetaData =  fileService.uploadFile(file, userId);
            fileHashMap.put(fileHash, fileMetaData);
            fileReferences.put(fileHash, new ArrayList<>());
//            System.out.println("MASTER COPY: " + fileMetaData.getOriginalName() + " (Hash: " + fileHash.substring(0, 8) + "...)");
        }
        return fileMetaData;
    }

//    public void removeFile(FileMetaData fileMetaData){
//        Iterator<Map.Entry<String, FileMetaData>> iterator = fileHashMap.entrySet().iterator();
//        while(iterator.hasNext()){
//            Map.Entry<String, FileMetaData> entry =iterator.next();
//            if(entry.getValue().equals(fileMetaData)){
//                iterator.remove();
//            }
//        }
//        System.out.println("Removed File: " + fileMetaData.getOriginalName());
//    }

    public List<Path> getReferences(String fileKey){
        if(fileKey == null || fileKey.isEmpty()){
            throw new IllegalArgumentException("Invalid Key");
        }
        return fileReferences.get(fileKey);
    }

    public int getNumberOfFiles(){
        return fileHashMap.isEmpty() ? -1 : fileHashMap.size();
    }

    public FileMetaData getFile(String fileKey){
        if(fileKey.isEmpty()){
            throw new IllegalArgumentException("Invalid Key");
        }
        return fileHashMap.get(fileKey);
    }

    public String getFileHash(MultipartFile file) throws IOException{
        return hashFunction.getHash(file.getBytes());
    }

    public void remove(String fileHash){
        fileHashMap.remove(fileHash);
    }

    public void put(String hash, FileMetaData fileMetaData){
        fileHashMap.put(hash, fileMetaData);
    }

    public void printFileHashMap(){
        System.out.println("=== Files ===");
        for(Map.Entry<String, FileMetaData> entry: fileHashMap.entrySet()){
            System.out.println(entry);
        }
        System.out.println("Total Files: " + fileHashMap.size());
    }
    
}
