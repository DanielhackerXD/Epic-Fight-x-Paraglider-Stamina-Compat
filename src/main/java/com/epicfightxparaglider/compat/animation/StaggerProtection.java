package com.epicfightxparaglider.compat.animation;

import net.minecraft.resources.ResourceLocation;
import yesman.epicfight.api.animation.AnimationPlayer;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

/**
 * Keeps the exhaustion stagger running until it is over.
 * <p>
 * Epic Fight replaces whatever the base layer is playing whenever something "more important" comes
 * in - the usual case being a hit from a mob, which plays {@code hit_long} on the player. The pack
 * wants the stagger to be uninterruptible: the damage may still land, but no other animation is
 * allowed to start while it runs.
 */
public final class StaggerProtection {
   private StaggerProtection() {
   }

   /**
    * @return true when {@code nextAnimation} must be dropped because the stagger is still playing.
    */
   public static boolean blocked(LivingEntityPatch<?> patch, AssetAccessor<?> nextAnimation) {
      if (patch == null || ExhaustedAnimations.EXHAUSTED_ACTION == null) {
         return false;
      }
      ResourceLocation stagger = ExhaustedAnimations.EXHAUSTED_ACTION.registryName();
      if (stagger == null) {
         return false;
      }
      AnimationPlayer player;
      try {
         player = patch.getAnimator().getPlayerFor(null);
      } catch (Throwable ignored) {
         return false;
      }
      if (player == null) {
         return false;
      }
      // getRealAnimation() already resolves the link animation that plays during the transition.
      AssetAccessor<? extends StaticAnimation> current = player.getRealAnimation();
      if (current == null || current.isEmpty() || !stagger.equals(current.registryName())) {
         return false;
      }
      // Finished: the animator may move on to the next animation.
      if (player.isEnd()) {
         return false;
      }
      if (nextAnimation != null) {
         ResourceLocation next = nextAnimation.registryName();
         // Replaying the same stagger is harmless.
         if (stagger.equals(next)) {
            return false;
         }
         // Death must always be allowed, otherwise the player would stand up while dead.
         if (next != null && next.m_135815_().contains("death")) {
            return false;
         }
      }
      return true;
   }
}
