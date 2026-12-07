package com.example.TestHelllo.services;

import java.util.List;

@FunctionalInterface
public interface FileListCallback {
    void onComplete(Exception err, List<String> files);
}
