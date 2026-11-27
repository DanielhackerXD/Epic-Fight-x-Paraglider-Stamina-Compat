package com.epicfightxparaglider.compat.mixin;

import com.epicfightxparaglider.compat.CompatConfig;
import com.epicfightxparaglider.compat.ParagliderStamina;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.UseAnim;
import net.minecraftforge.event.entity.living.LivingEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yesman.epicfight.api.animation.types.EntityState;
import yesman.epicfight.skill.modules.ChargeableSkill;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

@Mixin(
   value = {PlayerPatch.class},
   remap = false
)
public abstract class PlayerPatchTickMixin {
   @Unique
   private static final int COMPAT_RECOVERY_DELAY = 30;

   public PlayerPatchTickMixin() {
   }

   @Inject(
      method = {"tick"},
      at = {@At("HEAD")},
      remap = false
   )
   private void compat$chargeStamina(LivingEvent.LivingTickEvent event, CallbackInfo ci) {
      PlayerPatch<?> self = (PlayerPatch<?>)(Object)this;
      Player player = (Player)self.getOriginal();
      if (player != null && !player.m_9236_().m_5776_()) {
         if (!ParagliderStamina.drainsAllowed(player)) {
            return;
         }
         EntityState state = self.getEntityState();
         boolean holdingChargeable = self.isHoldingAny() && self.getHoldingSkill() instanceof ChargeableSkill;
         boolean inAction = state != null && (state.inaction() || !state.canBasicAttack()) || self.isHoldingAny();
         if (inAction) {
            ParagliderStamina.setRecoveryDelay(player, 30);
         }

         double cost = 0.0D;
         if (holdingChargeable) {
            cost += CompatConfig.chargingConsumption();
         }

         if (player.m_6117_()) {
            UseAnim useAnim = player.m_21211_().m_41780_();
            if (useAnim == UseAnim.BOW || useAnim == UseAnim.SPEAR || useAnim == UseAnim.CROSSBOW) {
               cost += CompatConfig.aimingConsumption();
            }
         }

         // Sprinting drains continuously, airborne included: a sprint-jump used to stop the drain
         // while the player was in the air, which made bunny-hopping free.
         if (!player.m_6067_() && player.m_20142_()) {
            cost += CompatConfig.sprintConsumption();
         }

         if (player.m_6067_() || player.m_20069_() && player.m_20142_()) {
            cost += CompatConfig.swimConsumption();
         }

         if (cost > 0.0D && ParagliderStamina.get(player) > 0) {
            ParagliderStamina.takeFractional(player, cost);
            ParagliderStamina.setRecoveryDelay(player, 30);
         }

      }
   }
}
