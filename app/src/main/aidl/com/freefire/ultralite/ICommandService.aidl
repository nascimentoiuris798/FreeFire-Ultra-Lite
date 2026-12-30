package com.freefire.ultralite;

interface ICommandService {
    String setGameMode(String mode, String packageName) = 1;
    String rebootDevice() = 2;
    void destroy() = 16777114;
}
