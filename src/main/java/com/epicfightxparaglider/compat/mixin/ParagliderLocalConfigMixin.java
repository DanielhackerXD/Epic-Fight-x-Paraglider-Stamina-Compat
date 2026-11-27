package com.epicfightxparaglider.compat.mixin;

import com.epicfightxparaglider.compat.CompatConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tictim.paraglider.config.LocalConfig;

@Mixin(
   value = {LocalConfig.class},
   remap = false
)
public abstract class ParagliderLocalConfigMixin {
   public ParagliderLocalConfigMixin() {
   }

   @Inject(
      method = {"maxStamina"},
      at = {@At("RETURN")},
      cancellable = true,
      remap = false
   )
   private void compat$scaleMaxStamina(CallbackInfoReturnable<Integer> cir) {
      cir.setReturnValue(compat$scale(cir.getReturnValueI()));
   }

   @Inject(
      method = {"startingStamina"},
      at = {@At("RETURN")},
      cancellable = true,
      remap = false
   )
   private void compat$scaleStartingStamina(CallbackInfoReturnable<Integer> cir) {
      cir.setReturnValue(compat$scale(cir.getReturnValueI()));
   }

   private static int compat$scale(int value) {
      double multiplier = CompatConfig.staminaMultiplier();
      return multiplier != 1.0D && value > 0 ? (int)Math.round((double)value * multiplier) : value;
   }
}
