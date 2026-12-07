package com.example.TestHelllo.services;
@FunctionalInterface
public interface FileCallback {
    void onComplete(Exception err, String result);
}
