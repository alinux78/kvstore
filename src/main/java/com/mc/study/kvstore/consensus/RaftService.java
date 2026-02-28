package com.mc.study.kvstore.consensus;

import com.mc.study.kvstore.cluster.PeerClient;
import com.mc.study.kvstore.config.NodeConfig;
import com.mc.study.kvstore.consensus.rpc.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.concurrent.*;

@Service
public class RaftService {
    private static final Logger logger = LoggerFactory.getLogger(RaftService.class);

    private final NodeState state;
    private final NodeConfig config;
    private final PeerClient peerClient;

    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    private ScheduledFuture<?> electionTask;

    public RaftService(NodeState state,
            NodeConfig config,
            PeerClient peerClient) {

        this.state = state;
        this.config = config;
        this.peerClient = peerClient;

        startElectionTimer();
    }

    private void startElectionTimer() {
        resetElectionTimer();
    }

    private void resetElectionTimer() {

        if (electionTask != null) {
            electionTask.cancel(false);
        }

        long timeout = ThreadLocalRandom.current()
                .nextLong(1500, 3000);

        electionTask = scheduler.schedule(
                this::startElection,
                timeout,
                TimeUnit.MILLISECONDS);
    }

    private void startElection() {

        state.becomeCandidate();
        state.incrementTerm();

        long currentTerm = state.currentTerm();
        int votes = 1; // vote for self

        for (String peer : config.peers()) {

            try {
                RequestVoteRequest request = new RequestVoteRequest(
                        currentTerm,
                        config.nodeId(),
                        0,
                        0);

                RequestVoteResponse response = peerClient.requestVote(peer, request);
                logger.debug("Vote response  from peer " + peer + " is " +response.voteGranted());

                if (response.voteGranted()) {
                    votes++;
                }

                if (response.term() > currentTerm) {
                    state.setTerm(response.term());
                    state.becomeFollower();
                    logger.info("Node {} is FOLLOWER", config.nodeId());
                    return;
                }

            } catch (Exception e) {
                logger.warn("Failed to request vote from peer {}", peer, e);
            }
        }
        logger.info("Node {} received {} votes", config.nodeId(), votes);

        if (votes > (config.peers().size() + 1) / 2) {
            state.becomeLeader();
            logger.info("Node {} is LEADER", config.nodeId());
        } else {
            state.becomeFollower();
        }

        resetElectionTimer();
    }

    public RequestVoteResponse handleRequestVote(RequestVoteRequest request) {

        if (request.term() < state.currentTerm()) {
            return new RequestVoteResponse(state.currentTerm(), false);
        }

        state.setTerm(request.term());
        state.becomeFollower();
        resetElectionTimer();

        return new RequestVoteResponse(state.currentTerm(), true);
    }

    public AppendEntriesResponse handleAppendEntries(AppendEntriesRequest request) {

        if (request.term() < state.currentTerm()) {
            return new AppendEntriesResponse(state.currentTerm(), false);
        }

        state.setTerm(request.term());
        state.becomeFollower();
        resetElectionTimer();

        return new AppendEntriesResponse(state.currentTerm(), true);
    }
}