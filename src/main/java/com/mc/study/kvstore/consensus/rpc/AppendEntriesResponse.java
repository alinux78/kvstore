package com.mc.study.kvstore.consensus.rpc;

public record AppendEntriesResponse(
        long term,
        boolean success
) {}