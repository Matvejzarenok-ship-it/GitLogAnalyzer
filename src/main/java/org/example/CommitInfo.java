package org.example;

/** Хранит информацию об одном Git-коммите. */
public class CommitInfo {
    private final String hash;
    private final String author;
    private final String message;

    public CommitInfo(String hash, String author, String message) {
        this.hash = hash;
        this.author = author;
        this.message = message;
    }

    public String getHash() { return hash; }
    public String getAuthor() { return author; }
    public String getMessage() { return message; }
}