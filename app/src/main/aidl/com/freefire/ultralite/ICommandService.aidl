package com.freefire.ultralite;

interface ICommandService {
    String setGameMode(String mode, String packageName);
    void destroy() = 16777114;
}
