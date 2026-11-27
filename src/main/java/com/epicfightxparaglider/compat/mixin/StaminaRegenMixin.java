package com.epicfightxparaglider.compat.mixin;

import com.epicfightxparaglider.compat.CompatConfig;
import java.util.Map;
import java.util.WeakHashMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import tictim.paraglider.api.movement.Movement;
import tictim.paraglider.impl.stamina.BotWStamina;

/**
 * Scales Paraglider's natural stamina regeneration.
 * <p>
 * {@code BotWStamina.update} uses {@code movement.getActualStaminaDelta()} as the amount of stamina
 * given back each tick. Multiplying the positive part of that delta changes the regeneration speed
 * without touching consumption. Regeneration is integer based, so a fractional remainder is carried
 * over between ticks (a 0.5 multiplier gives one point every two ticks instead of none).
 */
@Mixin(value = BotWStamina.class, remap = false)
public abstract class StaminaRegenMixin {
   @Unique
   private static final Map<Movement, double[]> COMPAT_REGEN_CARRY = new WeakHashMap<>();

   @Redirect(
      method = {"update"},
      at = @At(
         value = "INVOKE",
         target = "Ltictim/paraglider/api/movement/Movement;getActualStaminaDelta()I"
      ),
      remap = false
   )
   private int compat$scaleRegen(Movement movement) {
      int delta = movement.getActualStaminaDelta();
      if (delta <= 0) {
         return delta;
      }
      double multiplier = CompatConfig.staminaRegenMultiplier();
      if (multiplier == 1.0D) {
         return delta;
      }
      double[] carry = COMPAT_REGEN_CARRY.computeIfAbsent(movement, ignored -> new double[1]);
      double scaled = delta * multiplier + carry[0];
      int whole = (int)Math.floor(scaled);
      carry[0] = scaled - whole;
      return whole;
   }
}
