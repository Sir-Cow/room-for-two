package sircow.roomfortwo.config;

import sircow.roomfortwo.util.SleepPosition;

public final class ClientModConfig {
    public int maxRenderedOccupants = 64;
    public double renderDistance = 32.0D;
    public SleepPosition sleepPosition = SleepPosition.BACK;

    public ClientModConfig() {}
}
