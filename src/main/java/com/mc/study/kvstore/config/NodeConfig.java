package com.mc.study.kvstore.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NodeConfig {

    @Value("${kvstore.node.id}")
    private String nodeId;

    @Value("#{'${kvstore.cluster.peers:}'.split(',')}")
    private List<String> peers;

    public String nodeId() {
        return nodeId;
    }

    public List<String> peers() {
        return peers;
    }
}