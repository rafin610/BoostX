package com.boostx.app.shizuku;

interface IBoostXMemoryService {
    void destroy() = 16777114;
    String readDumpsysMeminfo() = 1;
    boolean forceStopPackage(String packageName) = 2;
    boolean sendTrimMemory(String processOrPackage, String level) = 3;
}
