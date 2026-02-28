package com.mc.study.kvstore.consensus;

public sealed interface NodeRole
        permits Leader, Follower, Candidate {
}