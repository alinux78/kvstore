package com.mc.study.kvstore.log;

public record LogEntry(
        long index,
        long term,
        Operation operation,
        String key,
        String value
) {}
