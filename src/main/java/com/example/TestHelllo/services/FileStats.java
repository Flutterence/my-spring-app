package com.example.TestHelllo.services;

public class FileStats {
    private final long size;
    private final String created;
    private final String modified;
    private final boolean isFile;

    public FileStats(long size, String created, String modified, boolean isFile) {
        this.size = size;
        this.created = created;
        this.modified = modified;
        this.isFile = isFile;
    }

    public long getSize() { return size; }
    public String getCreated() { return created; }
    public String getModified() { return modified; }
    public boolean isFile() { return isFile; }
}