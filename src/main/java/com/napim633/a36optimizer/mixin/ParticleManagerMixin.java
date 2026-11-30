package com.napim633.a36optimizer.mixin;

import com.napim633.a36optimizer.A36OptimizerMod;
import com.napim633.a36optimizer.config.ModConfig;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.particle.ParticleTextureSheet;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.Queue;

@Mixin(ParticleManager.class)
public class ParticleManagerMixin {

    @Shadow
    @Final
    private Map<ParticleTextureSheet, Queue<Particle>> particles;

    @Inject(
        method = "addParticle(Lnet/minecraft/client/particle/Particle;)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void a36optimizer$capParticles(Particle particle, CallbackInfo ci) {
        ModConfig config = A36OptimizerMod.getConfig();
        if (!config.enableParticleCap || particle == null) {
            return;
        }

        Queue<Particle> queue = this.particles.get(particle.getType());
        if (queue != null && queue.size() >= config.maxParticlesPerTextureSheet) {
            ci.cancel();
        }
    }
}
