package com.mc.study.kvstore.consensus.rpc;

import com.mc.study.kvstore.log.LogEntry;
import java.util.List;

public record AppendEntriesRequest(
        long term,
        String leaderId,
        long prevLogIndex,
        long prevLogTerm,
        List<LogEntry> entries,
        long leaderCommit
) {}