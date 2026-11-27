package com.epicfightxparaglider.compat;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

public final class PlayerJoinHandler {
   public PlayerJoinHandler() {
   }

   @SubscribeEvent
   public void onEntityJoinLevel(EntityJoinLevelEvent event) {
      if (!event.getLevel().m_5776_()) {
         Entity entity = event.getEntity();
         if (entity instanceof Player) {
            Player player = (Player)entity;
            PlayerPatch<?> playerPatch = EpicFightCapabilities.getPlayerPatch(player);
            SkillCostHandler.attach(playerPatch);
         }
      }
   }
}
