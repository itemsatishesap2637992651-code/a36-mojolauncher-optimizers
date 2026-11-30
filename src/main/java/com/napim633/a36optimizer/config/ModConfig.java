package com.napim633.a36optimizer.config;

public class ModConfig {
    public boolean enabled = true;
    public boolean enableChunkPacing = true;
    public boolean enableMemoryMonitor = true;
    public boolean enableParticleCap = true;
    public long slowFrameThresholdMs = 20L;
    public long warningCooldownMs = 15000L;
    public int chunkPacingInterval = 1;
    public int maxChunkLoadsPerTick = 4;
    public int maxChunkUpdatesPerTick = 8;
    public int lowFreeMemoryWarningMb = 512;
    public int particleCap = 250;
    public double entityRenderDistance = 48.0;
}
