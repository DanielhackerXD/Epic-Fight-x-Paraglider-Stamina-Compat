package com.epicfightxparaglider.compat.mixin;

import com.epicfightxparaglider.compat.ParagliderStamina;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

@Mixin(
   value = {PlayerPatch.class},
   remap = false
)
public abstract class PlayerPatchStaminaMixin {
   public PlayerPatchStaminaMixin() {
   }

   @Unique
   private PlayerPatch<?> compat$self() {
      return (PlayerPatch<?>)(Object)this;
   }

   @Inject(
      method = {"getMaxStamina"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private void compat$getMaxStamina(CallbackInfoReturnable<Float> cir) {
      Player player = (Player)this.compat$self().getOriginal();
      if (player != null) {
         cir.setReturnValue((float)ParagliderStamina.max(player));
      }
   }

   @Inject(
      method = {"getStamina"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private void compat$getStamina(CallbackInfoReturnable<Float> cir) {
      Player player = (Player)this.compat$self().getOriginal();
      if (player != null) {
         cir.setReturnValue((float)ParagliderStamina.get(player));
      }
   }

   @Inject(
      method = {"setStamina"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private void compat$setStamina(float value, CallbackInfo ci) {
      Player player = (Player)this.compat$self().getOriginal();
      if (player != null) {
         ParagliderStamina.set(player, value);
         ci.cancel();
      }
   }

   @Inject(
      method = {"hasStamina"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private void compat$hasStamina(float amount, CallbackInfoReturnable<Boolean> cir) {
      Player player = (Player)this.compat$self().getOriginal();
      if (player != null) {
         // Pure comparison: the "depleted" flag belongs to Paraglider and is raised by
         // ServerBotWStamina exactly when the bar reaches zero (and cleared only when it is full
         // again). Forcing it here made the flag fire at a few remaining points, which is what
         // broke the "empty bar" trigger before.
         cir.setReturnValue((float)ParagliderStamina.get(player) >= amount);
      }
   }

   @ModifyConstant(
      method = {"serverTick"},
      constant = {@Constant(
   floatValue = 0.01F
)},
      remap = false
   )
   private float compat$disableEpicFightStaminaRegen(float original) {
      return 0.0F;
   }
}
