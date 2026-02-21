package com.mc.study.kvstore.log;

public interface LogStore {

    void append(String operation);

    void replay();
}