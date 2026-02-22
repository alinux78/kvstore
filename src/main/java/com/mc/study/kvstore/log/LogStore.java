package com.mc.study.kvstore.log;

import java.util.stream.Stream;

public interface LogStore {

    void append(LogEntry entry);

    Stream<LogEntry> replay();
}