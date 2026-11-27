package com.epicfightxparaglider.compat.mixin;

import com.epicfightxparaglider.compat.animation.StaggerProtection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import yesman.epicfight.api.animation.ServerAnimator;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.api.asset.AssetAccessor;

/**
 * Server side half of {@link StaggerProtection}: keeps the server's entity state in "inaction" so a
 * hit cannot end the stagger early (the damage itself is not touched).
 */
@Mixin(value = ServerAnimator.class, remap = false)
public abstract class ServerAnimatorStaggerMixin {
   @Inject(method = "playAnimation", at = @At("HEAD"), cancellable = true, remap = false)
   private void compat$blockInterrupt(AssetAccessor<? extends StaticAnimation> nextAnimation,
                                      float transitionTimeModifier, CallbackInfo ci) {
      ServerAnimator self = (ServerAnimator)(Object)this;
      if (StaggerProtection.blocked(self.getEntityPatch(), nextAnimation)) {
         ci.cancel();
      }
   }
}
