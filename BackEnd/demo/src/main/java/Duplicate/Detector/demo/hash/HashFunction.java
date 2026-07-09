package Duplicate.Detector.demo.hash;

import org.springframework.stereotype.Component;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Component
public class HashFunction {
    private final MessageDigest messageDigest;

    public HashFunction(){
        try{
            this.messageDigest =MessageDigest.getInstance("SHA-256");
        }catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 Algorithm not Available", e);
        }
    }

    public String getHash(byte[] fileContent){
        byte[] hashBytes = messageDigest.digest(fileContent);
        return bytesToHex(hashBytes);
    }

    public static String bytesToHex(byte[] bytes){
        StringBuilder result = new StringBuilder();

        for(byte b : bytes){
            result.append(String.format("%02x", b));
        }
        return result.toString();
    }
}
