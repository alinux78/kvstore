package com.mc.study.kvstore.log;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.file.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@Component
public class FileLogStore implements LogStore {

    private final Path logPath;
    private final ObjectMapper mapper = new ObjectMapper();
    private final AtomicLong lastIndex = new AtomicLong(0);

    public FileLogStore(@Value("${kvstore.log.path:kvstore.log}") String path) throws IOException {
        this.logPath = Paths.get(path);
        if (!Files.exists(logPath)) {
            Files.createFile(logPath);
        }
        initializeIndex();
    }

    private void initializeIndex() throws IOException {
        try (Stream<String> lines = Files.lines(logPath)) {
            lastIndex.set(lines.count());
        }
    }

    @Override
    public synchronized void append(LogEntry entry) {
        try (BufferedWriter writer = Files.newBufferedWriter(
                logPath, StandardOpenOption.APPEND)) {

            writer.write(mapper.writeValueAsString(entry));
            writer.newLine();
            lastIndex.incrementAndGet();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Stream<LogEntry> replay() {
        try {
            return Files.lines(logPath)
                    .map(line -> {
                        try {
                            return mapper.readValue(line, LogEntry.class);
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public long nextIndex() {
        return lastIndex.incrementAndGet();
    }
}