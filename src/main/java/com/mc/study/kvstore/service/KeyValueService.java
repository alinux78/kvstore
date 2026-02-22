package com.mc.study.kvstore.service;

import org.springframework.stereotype.Service;

import com.mc.study.kvstore.log.FileLogStore;
import com.mc.study.kvstore.log.LogEntry;
import com.mc.study.kvstore.log.Operation;
import com.mc.study.kvstore.storage.KeyValueStore;

import java.util.Optional;

@Service
public class KeyValueService {

    private final KeyValueStore store;
    private final FileLogStore logStore;

    private long currentTerm = 0;

    public KeyValueService(KeyValueStore store, FileLogStore logStore) {
        this.store = store;
        this.logStore = logStore;
        replayLog();
    }

    private void replayLog() {
        logStore.replay().forEach(entry -> {
            apply(entry);
        });
    }

    public void put(String key, String value) {
        LogEntry entry = new LogEntry(
                logStore.nextIndex(),
                currentTerm,
                Operation.PUT,
                key,
                value
        );

        logStore.append(entry);
        apply(entry);
    }

    public void delete(String key) {
        LogEntry entry = new LogEntry(
                logStore.nextIndex(),
                currentTerm,
                Operation.DELETE,
                key,
                null
        );

        logStore.append(entry);
        apply(entry);
    }

    public Optional<String> get(String key) {
        return store.get(key);
    }

    private void apply(LogEntry entry) {
        switch (entry.operation()) {
            case PUT -> store.put(entry.key(), entry.value());
            case DELETE -> store.delete(entry.key());
        }
    }
}