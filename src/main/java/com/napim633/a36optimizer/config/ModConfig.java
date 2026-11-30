package com.napim633.a36optimizer.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("a36-mojolauncher-optimizer.json");

    public boolean enableChunkPacing = true;
    public int maxChunkLoadsPerTick = 4;
    public int maxChunkUpdatesPerTick = 6;
    public float slowFrameThresholdMs = 90.0f;

    public boolean enableEntityDistanceCulling = true;
    public double maxEntityRenderDistanceBlocks = 48.0;
    public double maxDroppedItemRenderDistanceBlocks = 24.0;

    public boolean enableParticleCap = true;
    public int maxParticlesPerTextureSheet = 240;

    public boolean enableMemoryMonitor = true;
    public long lowFreeMemoryWarningMb = 1200L;
    public long warningCooldownMs = 15000L;

    public static ModConfig loadOrCreate() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                ModConfig loaded = GSON.fromJson(reader, ModConfig.class);
                if (loaded != null) {
                    loaded.validateAndClamp();
                    loaded.save();
                    return loaded;
                }
            } catch (IOException e) {
            }
        }

        ModConfig created = new ModConfig();
        created.validateAndClamp();
        created.save();
        return created;
    }

    public void validateAndClamp() {
        if (maxChunkLoadsPerTick < 1) {
            maxChunkLoadsPerTick = 1;
        } else if (maxChunkLoadsPerTick > 32) {
            maxChunkLoadsPerTick = 32;
        }

        if (maxChunkUpdatesPerTick < 1) {
            maxChunkUpdatesPerTick = 1;
        } else if (maxChunkUpdatesPerTick > 64) {
            maxChunkUpdatesPerTick = 64;
        }

        if (slowFrameThresholdMs < 20.0f) {
            slowFrameThresholdMs = 20.0f;
        } else if (slowFrameThresholdMs > 1000.0f) {
            slowFrameThresholdMs = 1000.0f;
        }

        if (maxEntityRenderDistanceBlocks < 16.0) {
            maxEntityRenderDistanceBlocks = 16.0;
        } else if (maxEntityRenderDistanceBlocks > 128.0) {
            maxEntityRenderDistanceBlocks = 128.0;
        }

        if (maxDroppedItemRenderDistanceBlocks < 8.0) {
            maxDroppedItemRenderDistanceBlocks = 8.0;
        } else if (maxDroppedItemRenderDistanceBlocks > 64.0) {
            maxDroppedItemRenderDistanceBlocks = 64.0;
        }

        if (maxParticlesPerTextureSheet < 32) {
            maxParticlesPerTextureSheet = 32;
        } else if (maxParticlesPerTextureSheet > 2500) {
            maxParticlesPerTextureSheet = 2500;
        }

        if (lowFreeMemoryWarningMb < 512L) {
            lowFreeMemoryWarningMb = 512L;
        }

        if (warningCooldownMs < 3000L) {
            warningCooldownMs = 3000L;
        }
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException ignored) {
        }
    }
}
