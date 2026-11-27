package com.epicfightxparaglider.compat;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class ShieldBlockHandler {
   private static final int RECOVERY_DELAY = 30;

   public ShieldBlockHandler() {
   }

   @SubscribeEvent
   public void onShieldBlock(ShieldBlockEvent event) {
      LivingEntity blocker = event.getEntity();
      if (blocker instanceof Player player) {
         if (!player.m_9236_().m_5776_()) {
            double cost = CompatConfig.shieldBlockConsumption();
            if (cost > 0.0D) {
               ParagliderStamina.take(player, cost);
            }

            ParagliderStamina.setRecoveryDelay(player, 30);
         }
      }
   }
}
