package com.mc.study.kvstore.consensus;

import com.mc.study.kvstore.consensus.rpc.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal")
public class RaftRpcController {

    private final RaftService raftService;

    public RaftRpcController(RaftService raftService) {
        this.raftService = raftService;
    }

    @PostMapping("/request-vote")
    public RequestVoteResponse requestVote(@RequestBody RequestVoteRequest request) {
        return raftService.handleRequestVote(request);
    }

    @PostMapping("/append-entries")
    public AppendEntriesResponse appendEntries(@RequestBody AppendEntriesRequest request) {
        return raftService.handleAppendEntries(request);
    }
}