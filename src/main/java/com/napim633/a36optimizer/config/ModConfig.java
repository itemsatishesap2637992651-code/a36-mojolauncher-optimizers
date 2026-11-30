package com.napim633.a36optimizer.manager;

import com.napim633.a36optimizer.A36OptimizerMod;
import com.napim633.a36optimizer.config.ModConfig;

import java.util.concurrent.atomic.AtomicInteger;

public final class PerformanceController {
    private static final AtomicInteger CHUNK_LOADS_THIS_TICK = new AtomicInteger(0);
    private static final AtomicInteger CHUNK_UPDATES_THIS_TICK = new AtomicInteger(0);
    private static volatile boolean frameSpikeDetected = false;
    private static long lastMemoryWarningTimeMs = 0L;

    private PerformanceController() {
    }

    public static void onClientTickStart() {
        CHUNK_LOADS_THIS_TICK.set(0);
        CHUNK_UPDATES_THIS_TICK.set(0);
        frameSpikeDetected = false;
        evaluateHeapPressure();
    }

    public static void reportFrameDurationMs(float frameDurationMs) {
        ModConfig config = A36OptimizerMod.getConfig();
        if (config.enableChunkPacing && frameDurationMs >= config.slowFrameThresholdMs) {
            frameSpikeDetected = true;
        }
    }

    public static boolean allowChunkLoadStep() {
        ModConfig config = A36OptimizerMod.getConfig();
        if (!config.enableChunkPacing) {
            return true;
        }
        int effectiveLimit = frameSpikeDetected
                ? Math.max(1, config.maxChunkLoadsPerTick / 2)
                : config.maxChunkLoadsPerTick;

        return CHUNK_LOADS_THIS_TICK.incrementAndGet() <= effectiveLimit;
    }

    public static boolean allowChunkUpdateStep() {
        ModConfig config = A36OptimizerMod.getConfig();
        if (!config.enableChunkPacing) {
            return true;
        }
        int effectiveLimit = frameSpikeDetected
                ? Math.max(1, config.maxChunkUpdatesPerTick / 2)
                : config.maxChunkUpdatesPerTick;

        return CHUNK_UPDATES_THIS_TICK.incrementAndGet() <= effectiveLimit;
    }

    private static void evaluateHeapPressure() {
        ModConfig config = A36OptimizerMod.getConfig();
        if (!config.enableMemoryMonitor) {
            return;
        }

        Runtime runtime = Runtime.getRuntime();
        long maxMb = runtime.maxMemory() / (1024L * 1024L);
        long totalMb = runtime.totalMemory() / (1024L * 1024L);
        long freeInTotalMb = runtime.freeMemory() / (1024L * 1024L);
        long estimatedAvailableMb = (runtime.maxMemory() - (totalMb - freeInTotalMb)) / (1024L * 1024L);

        long now = System.currentTimeMillis();
        if (estimatedAvailableMb < config.lowFreeMemoryWarningMb
                && (now - lastMemoryWarningTimeMs) >= config.warningCooldownMs) {
            lastMemoryWarningTimeMs = now;
            A36OptimizerMod.LOGGER.warn(
                    "Low available heap margin (~{} MB free of {} MB max). Consider lowering render/simulation distance in MojaLauncher if micro-stutters occur.",
                    estimatedAvailableMb,
                    maxMb
            );
        }
    }
}
