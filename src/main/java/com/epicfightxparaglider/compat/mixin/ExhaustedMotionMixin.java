package com.epicfightxparaglider.compat.mixin;

import com.epicfightxparaglider.compat.ParagliderStamina;
import com.epicfightxparaglider.compat.animation.ExhaustedMotions;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import yesman.epicfight.api.animation.LivingMotion;
import yesman.epicfight.api.animation.LivingMotions;
import yesman.epicfight.client.world.capabilites.entitypatch.player.AbstractClientPlayerPatch;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.item.CapabilityItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Forces the exhausted living motion while the player is locked out of stamina.
 * <p>
 * This mirrors the 1.18.2 ParaglidersStaminaCompats implementation (MixinClientAnimator on
 * {@code poseTick}), but hooks {@code updateMotion} because Epic Fight 20.14 removed poseTick from
 * the client animator. {@code ClientAnimator.tick()} reads {@code entitypatch.currentLivingMotion}
 * on the next frame and plays the registered {@code exhausted_*} animation for it.
 */
@Mixin(value = AbstractClientPlayerPatch.class, remap = false)
public abstract class ExhaustedMotionMixin {
   @Inject(method = {"updateMotion"}, at = {@At("TAIL")}, remap = false)
   private void compat$applyExhaustedMotion(boolean considerInaction, CallbackInfo ci) {
      AbstractClientPlayerPatch<?> self = (AbstractClientPlayerPatch<?>)(Object)this;
      Player player = (Player)self.getOriginal();
      if (player == null || player.m_9236_().m_5776_()) {
         return;
      }
      // The tired idle/walk lasts as long as the action lock: from the moment the bar hits zero
      // until it is completely full again.
      if (!ParagliderStamina.isLocked(player)) {
         return;
      }
      // An action animation is playing, the base layer would ignore a living motion anyway.
      if (self.getEntityState() == null || self.getEntityState().inaction() || !self.getEntityState().updateLivingMotion()) {
         return;
      }

      LivingMotion current = self.currentLivingMotion;
      boolean walking = current == LivingMotions.WALK || current == LivingMotions.RUN;
      boolean idle = current == LivingMotions.IDLE;
      if (!walking && !idle) {
         return;
      }

      self.currentLivingMotion = this.compat$exhaustedMotion(self, player, walking);
   }

   private LivingMotion compat$exhaustedMotion(AbstractClientPlayerPatch<?> patch, Player player, boolean walking) {
      ItemStack stack = ((AbstractClientPlayer)patch.getOriginal()).m_21205_();
      CapabilityItem capability = EpicFightCapabilities.getItemStackCapability(stack);
      yesman.epicfight.world.capabilities.item.Style style = capability == null ? CapabilityItem.Styles.COMMON : capability.getStyle(patch);

      if (stack.m_41720_() instanceof net.minecraft.world.item.CrossbowItem) {
         return walking ? ExhaustedMotions.EXHAUSTED_WALK_CROSSBOW : ExhaustedMotions.EXHAUSTED_IDLE_CROSSBOW;
      }
      if (stack.m_41720_() instanceof yesman.epicfight.world.item.LongswordItem) {
         return style == CapabilityItem.Styles.OCHS
            ? (walking ? ExhaustedMotions.EXHAUSTED_WALK_OCHS : ExhaustedMotions.EXHAUSTED_IDLE_OCHS)
            : (walking ? ExhaustedMotions.EXHAUSTED_WALK_GREATSWORD : ExhaustedMotions.EXHAUSTED_IDLE_GREATSWORD);
      }
      if (stack.m_41720_() instanceof yesman.epicfight.world.item.GreatswordItem) {
         return walking ? ExhaustedMotions.EXHAUSTED_WALK_GREATSWORD : ExhaustedMotions.EXHAUSTED_IDLE_GREATSWORD;
      }
      if (stack.m_41720_() instanceof yesman.epicfight.world.item.TachiItem) {
         return walking ? ExhaustedMotions.EXHAUSTED_WALK_TACHI : ExhaustedMotions.EXHAUSTED_IDLE_TACHI;
      }
      if (stack.m_41720_() instanceof yesman.epicfight.world.item.SpearItem && style == CapabilityItem.Styles.TWO_HAND) {
         return walking ? ExhaustedMotions.EXHAUSTED_WALK_SPEAR : ExhaustedMotions.EXHAUSTED_IDLE_SPEAR;
      }
      if (stack.m_41720_() instanceof yesman.epicfight.world.item.UchigatanaItem) {
         return style == CapabilityItem.Styles.SHEATH
            ? (walking ? ExhaustedMotions.EXHAUSTED_WALK_SHEATH : ExhaustedMotions.EXHAUSTED_IDLE_SHEATH)
            : (walking ? ExhaustedMotions.EXHAUSTED_WALK_UCHIGATANA : ExhaustedMotions.EXHAUSTED_IDLE);
      }
      return walking ? ExhaustedMotions.EXHAUSTED_WALK : ExhaustedMotions.EXHAUSTED_IDLE;
   }
}
