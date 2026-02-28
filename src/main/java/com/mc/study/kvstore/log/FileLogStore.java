package com.mc.study.kvstore.log;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

import static java.nio.file.StandardOpenOption.*;

@Component
public class FileLogStore implements LogStore {

    private final Path logPath;
    private final ObjectMapper mapper = new ObjectMapper();
    private final AtomicLong lastIndex = new AtomicLong(0);
    private final FileChannel channel;

    public FileLogStore(@Value("${kv.log.path:kv.log}") String path)
            throws IOException {

        this.logPath = Paths.get(path);

        channel = FileChannel.open(
                logPath,
                CREATE,
                WRITE,
                APPEND
        );

        initializeIndex();
    }

    private void initializeIndex() throws IOException {
        if (!Files.exists(logPath)) return;

        try (Stream<String> lines = Files.lines(logPath)) {
            lastIndex.set(lines.count());
        }
    }

    @Override
    public synchronized void append(LogEntry entry) {
        try {
            byte[] bytes =
                    (mapper.writeValueAsString(entry) + "\n")
                            .getBytes();

            ByteBuffer buffer = ByteBuffer.wrap(bytes);

            while (buffer.hasRemaining()) {
                channel.write(buffer);
            }

            channel.force(true); // fsync

            lastIndex.set(entry.index());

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