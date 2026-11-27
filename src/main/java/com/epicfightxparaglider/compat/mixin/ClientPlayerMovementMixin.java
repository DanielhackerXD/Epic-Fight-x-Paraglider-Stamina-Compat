package com.epicfightxparaglider.compat.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tictim.paraglider.api.movement.ParagliderPlayerStates.Flags;
import tictim.paraglider.impl.movement.ClientPlayerMovement;
import yesman.epicfight.client.world.capabilites.entitypatch.player.LocalPlayerPatch;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch.PlayerMode;

@Mixin(
   value = {ClientPlayerMovement.class},
   remap = false
)
public abstract class ClientPlayerMovementMixin {
   @Unique
   private boolean compat$wasEpicFight;

   public ClientPlayerMovementMixin() {
   }

   @Inject(
      method = {"update"},
      at = {@At("TAIL")},
      remap = false
   )
   private void compat$battleModeWhileParagliding(CallbackInfo ci) {
      ClientPlayerMovement self = (ClientPlayerMovement)(Object)this;
      LocalPlayer localPlayer = Minecraft.m_91087_().f_91074_;
      if (localPlayer != null) {
         LocalPlayerPatch playerPatch = EpicFightCapabilities.getLocalPlayerPatch(localPlayer);
         if (playerPatch != null) {
            boolean paragliding = self.state().has(Flags.FLAG_PARAGLIDING);
            if (paragliding) {
               if (playerPatch.getPlayerMode() == PlayerMode.EPICFIGHT) {
                  this.compat$wasEpicFight = true;
                  playerPatch.toMode(PlayerMode.VANILLA, true);
               }
            } else if (this.compat$wasEpicFight) {
               this.compat$wasEpicFight = false;
               playerPatch.toMode(PlayerMode.EPICFIGHT, true);
            }

         }
      }
   }
}
