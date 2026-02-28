package com.mc.study.kvstore.consensus;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class NodeState {

    // Persistent (Raft spec)
    private final AtomicLong currentTerm = new AtomicLong(0);
    private final AtomicReference<String> votedFor = new AtomicReference<>(null);

    // Volatile
    private final AtomicLong commitIndex = new AtomicLong(0);
    private final AtomicLong lastApplied = new AtomicLong(0);

    private final AtomicReference<NodeRole> role =
            new AtomicReference<>(new Follower());

    public long currentTerm() {
        return currentTerm.get();
    }

    public void incrementTerm() {
        currentTerm.incrementAndGet();
    }

    public void setTerm(long term) {
        currentTerm.set(term);
    }

    public NodeRole role() {
        return role.get();
    }

    public void becomeLeader() {
        role.set(new Leader());
    }

    public void becomeFollower() {
        role.set(new Follower());
    }

    public void becomeCandidate() {
        role.set(new Candidate());
    }

    public long commitIndex() {
        return commitIndex.get();
    }

    public void advanceCommitIndex(long index) {
        commitIndex.set(index);
    }
}