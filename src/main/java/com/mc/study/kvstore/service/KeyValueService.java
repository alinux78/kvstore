package com.mc.study.kvstore.service;

import org.springframework.stereotype.Service;

import com.mc.study.kvstore.storage.KeyValueStore;

import java.util.Optional;

@Service
public class KeyValueService {

    private final KeyValueStore store;

    public KeyValueService(KeyValueStore store) {
        this.store = store;
    }

    public void put(String key, String value) {
        store.put(key, value);
    }

    public Optional<String> get(String key) {
        return store.get(key);
    }

    public void delete(String key) {
        store.delete(key);
    }
}