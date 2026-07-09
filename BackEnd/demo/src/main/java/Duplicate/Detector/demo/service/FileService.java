package Duplicate.Detector.demo.service;

import Duplicate.Detector.demo.FileMetaData.FileMetaData;
//import Duplicate.Detector.demo.repository.FileMetaDataRepository;
import org.bson.types.ObjectId;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.UUID;

@Service
public class FileService {
    private final FileStorageProperties fileStoragePropertie;
//    private final FileMetaDataRepository fileMetaDataRepository;
    private final LocalFileStorageService localFileStorageService;

    public FileService(FileStorageProperties fileStoragePropertie, LocalFileStorageService localFileStorageService) {
        this.fileStoragePropertie = fileStoragePropertie;
//        this.fileMetaDataRepository = fileMetaDataRepository;
        this.localFileStorageService = localFileStorageService;
    }

    public FileMetaData uploadFile(MultipartFile file, String ownerId) throws IOException {
        validateFile(file);

        String storagePath;
        try(InputStream inputStream = file.getInputStream()){
            storagePath = localFileStorageService.storeFile(inputStream, file.getOriginalFilename());
        }

        FileMetaData fileMetaData = new FileMetaData(
                UUID.randomUUID().toString(),
                file.getOriginalFilename(),
                storagePath,
                file.getContentType(),
                ownerId,
                storagePath,
                file.getSize(),
                Instant.now()
        );
        return fileMetaData;
//        return fileMetaDataRepository.save(fileMetaData);
    }

//    public Resource getFileResource(String fileId) throws IOException{
//        FileMetaData fileMetaData = getFileMetaData(fileId);
//        return localFileStorageService.getFileResource(fileMetaData.getStoredName());
//    }

//    public FileMetaData getFileMetaData(String fileId) throws IOException{
//        ObjectId FileId = new ObjectId(fileId);
//        return fileMetaDataRepository.findByFileId(FileId).orElseThrow(
//                () -> new FileNotFoundException("File Not Found")
//        );
//    }

    public void validateFile(MultipartFile file){
        if(file == null || file.isEmpty()){
            throw new IllegalArgumentException("File is Empty or missing");
        }

        String mimeType = file.getContentType();

        String[] fileType = mimeType.split("/");
        if(!fileStoragePropertie.isMimeTypeAllowed(mimeType)){
            throw new IllegalArgumentException("Invalid Mime Type");
        }
    }


}
