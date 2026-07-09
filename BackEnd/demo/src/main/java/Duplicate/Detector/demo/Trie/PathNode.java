package Duplicate.Detector.demo.Trie;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class PathNode {
    Map<String, PathNode> children;
    boolean isEndOfPath;
    String hash;   // stores the content hash (unique identifier)

    public PathNode() {
        this.children = new HashMap<>();
        this.isEndOfPath = false;
        this.hash = null;
    }
}