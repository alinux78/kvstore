package com.mc.study.kvstore.consensus.rpc;

public record RequestVoteResponse(
        long term,
        boolean voteGranted
) {}