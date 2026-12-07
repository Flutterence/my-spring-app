package com.example.TestHelllo.services;

@FunctionalInterface
public interface FileStatsCallback {
    void onComplete(Exception err, FileStats stats);
}