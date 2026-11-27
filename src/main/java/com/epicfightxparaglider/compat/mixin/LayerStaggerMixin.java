package com.epicfightxparaglider.compat.mixin;

import com.epicfightxparaglider.compat.animation.StaggerProtection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import yesman.epicfight.api.animation.types.DynamicAnimation;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.client.animation.Layer;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

/**
 * Client side half of {@link StaggerProtection}: every animation that ends up on a layer (player
 * animations from the server, living motions, hit reactions) passes through here first.
 */
@Mixin(value = Layer.class, remap = false)
public abstract class LayerStaggerMixin {
   @Inject(method = "playAnimation", at = @At("HEAD"), cancellable = true, remap = false)
   private void compat$blockInterrupt(AssetAccessor<? extends StaticAnimation> nextAnimation,
                                      LivingEntityPatch<?> entitypatch, float transitionTimeModifier,
                                      CallbackInfo ci) {
      if (StaggerProtection.blocked(entitypatch, nextAnimation)) {
         ci.cancel();
      }
   }

   @Inject(method = "playAnimationInstantly", at = @At("HEAD"), cancellable = true, remap = false)
   private void compat$blockInstantInterrupt(AssetAccessor<? extends DynamicAnimation> nextAnimation,
                                             LivingEntityPatch<?> entitypatch, CallbackInfo ci) {
      if (StaggerProtection.blocked(entitypatch, nextAnimation)) {
         ci.cancel();
      }
   }
}
