package com.epicfightxparaglider.compat.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yesman.epicfight.client.gui.BattleModeGui;

@Mixin(
   value = {BattleModeGui.class},
   remap = false
)
public abstract class BattleModeGuiMixin {
   public BattleModeGuiMixin() {
   }

   @Inject(
      method = {"renderStaminaBar"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private void compat$hideStaminaBar(ForgeGui gui, GuiGraphics guiGraphics, float partialTick, int screenWidth, int screenHeight, CallbackInfo ci) {
      ci.cancel();
   }
}
