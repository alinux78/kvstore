package com.mc.study.kvstore.cluster;

import com.mc.study.kvstore.consensus.rpc.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class PeerClient {

    private final RestClient restClient = RestClient.create();

    public RequestVoteResponse requestVote(String peerUrl,
                                           RequestVoteRequest request) {

        return restClient.post()
                .uri(peerUrl + "/internal/request-vote")
                .body(request)
                .retrieve()
                .body(RequestVoteResponse.class);
    }

    public AppendEntriesResponse appendEntries(String peerUrl,
                                               AppendEntriesRequest request) {

        return restClient.post()
                .uri(peerUrl + "/internal/append-entries")
                .body(request)
                .retrieve()
                .body(AppendEntriesResponse.class);
    }
}