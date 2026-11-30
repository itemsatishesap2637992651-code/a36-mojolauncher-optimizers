package com.napim633.a36optimizer.mixin;

import com.napim633.a36optimizer.manager.PerformanceController;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {

    @Inject(method = "render", at = @At("HEAD"))
    private void a36optimizer$measureFrameTime(RenderTickCounter tickCounter, boolean tick, CallbackInfo ci) {
        if (tickCounter != null) {
            PerformanceController.reportFrameDurationMs(tickCounter.getLastFrameDuration());
        }
    }
}
