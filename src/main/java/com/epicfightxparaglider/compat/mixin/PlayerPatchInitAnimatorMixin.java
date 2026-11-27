package com.epicfightxparaglider.compat.mixin;

import com.epicfightxparaglider.compat.animation.ExhaustedAnimations;
import com.epicfightxparaglider.compat.animation.ExhaustedMotions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yesman.epicfight.api.animation.Animator;
import yesman.epicfight.api.client.animation.ClientAnimator;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

/**
 * Registers the exhausted living animations on the player animator, exactly like the 1.18.2
 * ParaglidersStaminaCompats mod did in its {@code MixinPlayerPatch#initAnimator}.
 * <p>
 * Doing it here (instead of relying on {@code InitAnimatorEvent}) guarantees the animations exist
 * before {@link ExhaustedMotionMixin} switches the living motion to one of them.
 */
@Mixin(value = PlayerPatch.class, remap = false)
public abstract class PlayerPatchInitAnimatorMixin {
   @Inject(method = "initAnimator", at = @At("HEAD"), remap = false)
   private void compat$registerExhaustedAnimations(Animator animator, CallbackInfo ci) {
      if (!(animator instanceof ClientAnimator clientAnimator)) {
         return;
      }
      if (ExhaustedAnimations.EXHAUSTED_IDLE == null) {
         return;
      }
      clientAnimator.addLivingAnimation(ExhaustedMotions.EXHAUSTED_IDLE, ExhaustedAnimations.EXHAUSTED_IDLE);
      clientAnimator.addLivingAnimation(ExhaustedMotions.EXHAUSTED_IDLE_CROSSBOW, ExhaustedAnimations.EXHAUSTED_IDLE_CROSSBOW);
      clientAnimator.addLivingAnimation(ExhaustedMotions.EXHAUSTED_IDLE_GREATSWORD, ExhaustedAnimations.EXHAUSTED_IDLE_GREATSWORD);
      clientAnimator.addLivingAnimation(ExhaustedMotions.EXHAUSTED_IDLE_OCHS, ExhaustedAnimations.EXHAUSTED_IDLE_OCHS);
      clientAnimator.addLivingAnimation(ExhaustedMotions.EXHAUSTED_IDLE_SHEATH, ExhaustedAnimations.EXHAUSTED_IDLE_SHEATH);
      clientAnimator.addLivingAnimation(ExhaustedMotions.EXHAUSTED_IDLE_SPEAR, ExhaustedAnimations.EXHAUSTED_IDLE_SPEAR);
      clientAnimator.addLivingAnimation(ExhaustedMotions.EXHAUSTED_IDLE_TACHI, ExhaustedAnimations.EXHAUSTED_IDLE_TACHI);
      clientAnimator.addLivingAnimation(ExhaustedMotions.EXHAUSTED_IDLE_UNSHEATH, ExhaustedAnimations.EXHAUSTED_IDLE_UNSHEATH);
      clientAnimator.addLivingAnimation(ExhaustedMotions.EXHAUSTED_WALK, ExhaustedAnimations.EXHAUSTED_WALK);
      clientAnimator.addLivingAnimation(ExhaustedMotions.EXHAUSTED_WALK_CROSSBOW, ExhaustedAnimations.EXHAUSTED_WALK_CROSSBOW);
      clientAnimator.addLivingAnimation(ExhaustedMotions.EXHAUSTED_WALK_GREATSWORD, ExhaustedAnimations.EXHAUSTED_WALK_GREATSWORD);
      clientAnimator.addLivingAnimation(ExhaustedMotions.EXHAUSTED_WALK_OCHS, ExhaustedAnimations.EXHAUSTED_WALK_OCHS);
      clientAnimator.addLivingAnimation(ExhaustedMotions.EXHAUSTED_WALK_SHEATH, ExhaustedAnimations.EXHAUSTED_WALK_SHEATH);
      clientAnimator.addLivingAnimation(ExhaustedMotions.EXHAUSTED_WALK_TACHI, ExhaustedAnimations.EXHAUSTED_WALK_TACHI);
      clientAnimator.addLivingAnimation(ExhaustedMotions.EXHAUSTED_WALK_UCHIGATANA, ExhaustedAnimations.EXHAUSTED_WALK_UCHIGATANA);
      clientAnimator.addLivingAnimation(ExhaustedMotions.EXHAUSTED_WALK_UNSHEATH, ExhaustedAnimations.EXHAUSTED_WALK_UNSHEATH);
   }
}
