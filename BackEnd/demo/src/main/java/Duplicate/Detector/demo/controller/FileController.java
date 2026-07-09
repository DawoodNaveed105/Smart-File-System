package Duplicate.Detector.demo.controller;

import Duplicate.Detector.demo.FileMetaData.FileMetaData;
import Duplicate.Detector.demo.hash.FileHashMap;
import Duplicate.Detector.demo.service.FileManagementService;
import Duplicate.Detector.demo.service.FileService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/file")
public class FileController {
    FileService fileService;
    private final FileManagementService fileManagementService;

    public FileController(FileManagementService fileManagementService) {
        this.fileManagementService = fileManagementService;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(
            @RequestParam("file")MultipartFile file
            ){
            try{
                FileMetaData fileMetaData = fileManagementService.fileInsert(file);

                return ResponseEntity.ok(
                        Map.ofEntries(
//                                Map.entry("FileId", fileMetaData.id().toHexString()),
                                Map.entry("Original Name", fileMetaData.getOriginalName()),
                                Map.entry("Size", fileMetaData.getSize()),
                                Map.entry("Date/Time", fileMetaData.getCreatedAt()),
                                Map.entry("Path: ", fileMetaData.getStoredPath())
                        )
                );
            }catch (IOException e){
                System.out.println("IO Exception: " + e);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }catch (IllegalArgumentException e){
                System.out.println("Bad Request: " + e);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
            }
    }

    @GetMapping("/getFiles")
    public ResponseEntity<List<String>> getFiles(
            @RequestParam("prefix")String prefix
    ){
        try{
            System.out.println(prefix);
            List<String> filePaths = fileManagementService.getAllFiles(prefix);
            return ResponseEntity.ok(
                    filePaths
            );
        }catch (IllegalArgumentException e){
            System.out.println("Bad Request: " + e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping("/getDuplicateFiles")
    public ResponseEntity<Map<String, List<Path>>> getFilesWithHash(
            @RequestParam("prefix")String prefix
    ){
        try{
            System.out.println(prefix);
            Map<String, List<Path>> filePaths = fileManagementService.getDuplicateFilesUnderDir(prefix);
            return ResponseEntity.ok(
                    filePaths
            );
        }catch (IllegalArgumentException e){
            System.out.println("Bad Request: " + e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping("/getFilesFrom")
    public ResponseEntity<List<Path>> getFilesFromDate(
        @RequestParam("Instant")Instant startInstant
    ){
      try{
          List<Path> filePaths = fileManagementService.getFilesFromDate(startInstant);
          return ResponseEntity.ok(
                  filePaths
          );
      }catch (IllegalArgumentException e){
          System.out.println("Bad Request: " + e);
          return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
      }
    }

    @GetMapping("/getFilesInRange")
    public ResponseEntity<List<Path>> getFilesInRange(
            @RequestParam("startInstant")Instant startInstant,
            @RequestParam("endInstant") Instant endInstant
    ){
        try{
            List<Path> filePaths = fileManagementService.getFilesinRange(startInstant, endInstant);
            return ResponseEntity.ok(
                    filePaths
            );
        }catch (IllegalArgumentException e){
            System.out.println("Bad Request: " + e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @DeleteMapping("/delFile")
    public ResponseEntity<?> delFile(
            @RequestParam("path")Path filePath
    ){
        try{
            boolean isDel = fileManagementService.delFile(filePath);
            return ResponseEntity.ok(
                    isDel
            );
        }catch (IllegalArgumentException e){
            System.out.println("Bad Request: " + e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }catch (IOException e){
            System.out.println("IO Exception: " + e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
//    public ResponseEntity<Resource> downloadFile(
//            @PathVariable String fileId
//    ){
//        try{
//            FileMetaData fileMetaData = fileService.getFileMetaData(fileId);
//            Resource fileResource = fileService.getFileResource(fileId);
//
//            return ResponseEntity.ok().header(
//                    HttpHeaders.CONTENT_DISPOSITION,
//                    "attachments; filename=\"" + fileMetaData.originalName() + "\""
//            )
//                    .contentType(MediaType.parseMediaType(fileMetaData.mimeType()))
//                    .contentLength(fileMetaData.size())
//                    .body(fileResource);
//        }catch (IOException e){
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
//        }
//    }
}
