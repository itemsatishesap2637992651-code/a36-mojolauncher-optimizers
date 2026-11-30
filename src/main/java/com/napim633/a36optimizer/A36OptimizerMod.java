package com.napim633.a36optimizer;

import com.napim633.a36optimizer.config.ModConfig;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class A36OptimizerMod implements ClientModInitializer {
    public static final String MOD_ID = "a36optimizer";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static ModConfig config = new ModConfig();

    public static ModConfig getConfig() {
        return config;
    }

    @Override
    public void onInitializeClient() {
        LOGGER.info("Initializing A36 MojaLauncher Optimizer");
    }
}
