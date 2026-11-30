package com.napim633.a36optimizer.mixin;

import com.napim633.a36optimizer.A36OptimizerMod;
import com.napim633.a36optimizer.config.ModConfig;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {

    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private <E extends Entity> void a36optimizer$cullFarEntities(
            E entity,
            Frustum frustum,
            double x,
            double y,
            double z,
            CallbackInfoReturnable<Boolean> cir
    ) {
        ModConfig config = A36OptimizerMod.getConfig();
        if (!config.enableEntityDistanceCulling || entity == null || entity instanceof PlayerEntity) {
            return;
        }

        double maxDistance = config.maxEntityRenderDistanceBlocks;
        if (entity instanceof ItemEntity) {
            maxDistance = Math.min(maxDistance, config.maxDroppedItemRenderDistanceBlocks);
        }

        double distanceSq = entity.squaredDistanceTo(x, y, z);
        double maxDistanceSq = maxDistance * maxDistance;

        if (distanceSq > maxDistanceSq) {
            cir.setReturnValue(false);
        }
    }
}
