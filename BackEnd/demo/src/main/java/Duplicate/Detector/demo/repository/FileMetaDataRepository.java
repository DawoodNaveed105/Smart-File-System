//package Duplicate.Detector.demo.repository;
//
//import org.bson.types.ObjectId;
//import org.springframework.data.mongodb.repository.MongoRepository;
//
//import java.util.List;
//import java.util.Optional;
//
//public interface FileMetaDataRepository extends MongoRepository<FileMetaData, ObjectId> {
//    Optional<FileMetaData> findByFileId(ObjectId id);
//    List<FileMetaData> findByFileType(String fileType);
//    List<FileMetaData> countByFileType(String fileType);
//    void deleteByFileType(String fileType);
//}
