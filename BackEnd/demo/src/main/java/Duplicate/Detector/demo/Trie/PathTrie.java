package Duplicate.Detector.demo.Trie;

import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.*;

@Component
public class PathTrie {
    private PathNode root;
    private String delimiter;

    public PathTrie() {
        this.root = new PathNode();
        this.delimiter = "/";
    }

    public PathTrie(String delimiter) {
        this.root = new PathNode();
        this.delimiter = delimiter;
    }

    // ------------------- Insert methods -------------------
    public void insert(String path, String hash) {
        String[] segments = normalizeAndSplit(path);
        PathNode current = root;
        for (String seg : segments) {
            if (seg.isEmpty()) continue;
            current.children.putIfAbsent(seg, new PathNode());
            current = current.children.get(seg);
//            System.out.println(seg);
        }
        current.isEndOfPath = true;
        current.hash = hash;
    }

    public void insert(Path path, String hash) {
        insert(path.toString(), hash);
    }

    // ------------------- Lookup methods -------------------
    public String getHash(String path) {
        PathNode node = searchNode(normalize(path));
        return (node != null && node.isEndOfPath) ? node.hash : null;
    }

    public String getHash(Path path) {
        return getHash(path.toString());
    }

    public boolean containsPath(String path) {
        PathNode node = searchNode(normalize(path));
        return node != null && node.isEndOfPath;
    }

    public boolean containsPath(Path path) {
        return containsPath(path.toString());
    }

    // Check if any path starts with given prefix (directory exists)
    public boolean directoryExists(String prefix) {
        return searchNode(normalize(prefix)) != null;
    }

    // List immediate children (sub‑paths) of a directory
    public List<String> listChildren(String dirPath) {
        PathNode node = searchNode(normalize(dirPath));
        if (node == null) return Collections.emptyList();
        return new ArrayList<>(node.children.keySet());
    }

    // Get all full paths under a directory (files only)
    public List<String> getAllFiles(String prefix) {
        List<String> results = new ArrayList<>();
        PathNode start = searchNode(normalize(prefix));
        if (start != null) collectPaths(start, prefix, results);
        System.out.println(results);
        return results;
    }

    // Get all (path → hash) pairs under a directory
    public Map<String, String> getAllFilesWithHash(String prefix) {
        Map<String, String> map = new HashMap<>();
        PathNode start = searchNode(normalize(prefix));
        if (start != null) collectPathsWithHash(start, prefix, map);
        return map;
    }

    // Delete a path (returns true if deleted)
    public boolean delete(String path) {
        return deleteRecursive(root, normalizeAndSplit(path), 0);
    }

    // ------------------- Helper methods -------------------
    private String normalize(String path) {
        // Replace Windows backslashes with forward slash
        String normalized = path.replace('\\', '/');
        // Remove trailing slash (except root)
        if (normalized.endsWith("/") && normalized.length() > 1)
            normalized = normalized.substring(0, normalized.length() - 1);
        return normalized;
    }

    private String[] normalizeAndSplit(String path) {
        String normalized = normalize(path);
        if (normalized.isEmpty()) return new String[0];
        // Split on '/', but discard empty tokens
        return normalized.split("/");
    }

    private PathNode searchNode(String path) {
        String[] segments = normalizeAndSplit(path);
        PathNode current = root;
        for (String seg : segments) {
            if (seg.isEmpty()) continue;
            if (!current.children.containsKey(seg)) return null;
            current = current.children.get(seg);
        }
        return current;
    }

    private void collectPaths(PathNode node, String currentPath, List<String> results) {
        if (node.isEndOfPath) results.add(currentPath);
        for (Map.Entry<String, PathNode> entry : node.children.entrySet()) {
            String childPath = currentPath.isEmpty() ? entry.getKey() : currentPath + delimiter + entry.getKey();
            collectPaths(entry.getValue(), childPath, results);
        }
    }

    private void collectPathsWithHash(PathNode node, String currentPath, Map<String, String> results) {
        if (node.isEndOfPath) results.put(currentPath, node.hash);
        for (Map.Entry<String, PathNode> entry : node.children.entrySet()) {
            String childPath = currentPath.isEmpty() ? entry.getKey() : currentPath + delimiter + entry.getKey();
            collectPathsWithHash(entry.getValue(), childPath, results);
        }
    }

    private boolean deleteRecursive(PathNode current, String[] segments, int depth) {
        if (depth == segments.length) {
            if (!current.isEndOfPath) return false;
            current.isEndOfPath = false;
            current.hash = null;
            return current.children.isEmpty();
        }
        String seg = segments[depth];
        if (seg.isEmpty()) return deleteRecursive(current, segments, depth + 1);
        if (!current.children.containsKey(seg)) return false;
        boolean shouldDeleteChild = deleteRecursive(current.children.get(seg), segments, depth + 1);
        if (shouldDeleteChild) {
            current.children.remove(seg);
            return current.children.isEmpty() && !current.isEndOfPath;
        }
        return false;
    }
}