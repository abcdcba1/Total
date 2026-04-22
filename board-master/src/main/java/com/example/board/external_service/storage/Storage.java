package com.example.board.external_service.storage;

public interface Storage {
    public String upload(byte[] data, String path);
    public String getResourceUrl(String key);
}
