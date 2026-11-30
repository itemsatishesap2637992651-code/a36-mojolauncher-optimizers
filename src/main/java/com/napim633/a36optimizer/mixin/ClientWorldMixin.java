package com.napim633.a36optimizer.mixin;

import com.napim633.a36optimizer.manager.PerformanceController;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientWorld.class)
public class ClientWorldMixin {

    @Inject(method = "tick(Ljava/util/function/BooleanSupplier;)V", at = @At("HEAD"))
    private void a36optimizer$onWorldTickStart(CallbackInfo ci) {
        PerformanceController.allowChunkLoadStep();
    }

    @Inject(method = "tickEntities()V", at = @At("HEAD"), cancellable = true)
    private void a36optimizer$paceEntityTickUnderHeavyLoad(CallbackInfo ci) {
        if (!PerformanceController.allowChunkUpdateStep()) {
            ci.cancel();
        }
    }
}
