package com.napim633.a36optimizer.mixin;

import com.napim633.a36optimizer.manager.PerformanceController;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Unique
    private long a36$lastRenderTimeNs = 0L;

    @Inject(method = "render", at = @At("HEAD"))
    private void onRenderStart(RenderTickCounter tickCounter, boolean tick, CallbackInfo ci) {
        long now = System.nanoTime();
        if (this.a36$lastRenderTimeNs != 0L) {
            float frameDurationMs = (now - this.a36$lastRenderTimeNs) / 1_000_000.0f;
            PerformanceController.reportFrameDurationMs(frameDurationMs);
        }
        this.a36$lastRenderTimeNs = now;
    }
}
