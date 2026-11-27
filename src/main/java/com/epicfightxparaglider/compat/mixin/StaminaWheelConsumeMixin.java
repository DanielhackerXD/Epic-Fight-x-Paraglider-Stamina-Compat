package com.epicfightxparaglider.compat.mixin;

import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tictim.paraglider.api.stamina.Stamina;
import tictim.paraglider.client.render.InGameStaminaWheelRenderer;
import tictim.paraglider.client.render.StaminaWheelConstants;
import tictim.paraglider.client.render.StaminaWheelRenderer;

/**
 * Shows an Epic Fight stamina cost on the wheel, inside the arc that has just been emptied.
 * <p>
 * The consumed strip - between the new head and the old head, i.e. exactly where the stamina used
 * to be - is painted with Paraglider's own red/orange blink colour and is wiped from its upper edge
 * down while it fades out over ~0.3 s. Nothing else is touched:
 * <ul>
 *    <li>no temporary green is drawn, the green bar simply has the new value,</li>
 *    <li>the remaining stamina never changes colour,</li>
 *    <li>an empty bar is left completely alone, so it keeps Paraglider's red/orange pulsing ring
 *        until stamina is full again.</li>
 * </ul>
 */
@Mixin(value = InGameStaminaWheelRenderer.class, remap = false)
public abstract class StaminaWheelConsumeMixin {
   /** Time the emptied arc keeps blinking before it is gone completely. */
   @Unique
   private static final long COMPAT_VANISH_MS = 300L;

   @Unique
   private static int compat$lastStamina = -1;
   @Unique
   private static int compat$lastMaxStamina = -1;
   /** Stamina value before the last cost, and after it. */
   @Unique
   private static int compat$animFrom = -1;
   @Unique
   private static int compat$animTo = -1;
   @Unique
   private static long compat$animStart;

   /** Measures the cost before the wheel is built. */
   @Inject(method = "makeWheel", at = @At("HEAD"), remap = false)
   private void compat$measure(Player player, StaminaWheelRenderer.Wheel wheel, CallbackInfo ci) {
      Stamina stamina = Stamina.get(player);
      int max = stamina.maxStamina();
      int current = Math.min(max, stamina.stamina());

      if (compat$lastStamina < 0 || max != compat$lastMaxStamina) {
         compat$lastMaxStamina = max;
         compat$lastStamina = current;
         compat$animFrom = -1;
         compat$animTo = -1;
         return;
      }

      int drop = compat$lastStamina - current;
      if (drop > 0) {
         compat$animFrom = compat$lastStamina;
         compat$animTo = current;
         compat$animStart = System.currentTimeMillis();
      }
      compat$lastStamina = current;
   }

   /** Draws the blinking emptied arc. */
   @Inject(method = "makeWheel", at = @At("RETURN"), remap = false)
   private void compat$playCostAnimation(Player player, StaminaWheelRenderer.Wheel wheel, CallbackInfo ci) {
      Stamina stamina = Stamina.get(player);
      if (stamina.isDepleted()) {
         // Empty bar: Paraglider's own red pulsing ring must stay untouched.
         return;
      }
      if (compat$animFrom <= 0 || compat$animTo < 0 || compat$animFrom <= compat$animTo) {
         return;
      }

      long now = System.currentTimeMillis();
      long elapsed = now - compat$animStart;
      if (elapsed < 0L || elapsed >= COMPAT_VANISH_MS) {
         return;
      }

      int current = Math.min(stamina.maxStamina(), stamina.stamina());
      int lower = Math.max(current, compat$animTo);
      int upper = compat$animFrom;
      if (upper <= lower) {
         return;
      }

      // The emptied strip blinks in Paraglider's own red/orange, right where the stamina used to
      // be, and is wiped from its upper edge down while it fades out.
      float progress = (float)elapsed / (float)COMPAT_VANISH_MS;
      int to = upper - Math.round((float)(upper - lower) * progress);
      if (to <= lower) {
         return;
      }
      float fade = Math.max(0.0F, (progress - 0.35F) / 0.65F);
      int alpha = Math.max(0, Math.min(255, Math.round(255.0F * (1.0F - fade))));
      int blink = StaminaWheelConstants.getBlinkColor(now, false);
      wheel.fill(lower, to, (blink & 0x00FFFFFF) | (alpha << 24));
   }
}
