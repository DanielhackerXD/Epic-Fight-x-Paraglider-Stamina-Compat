package com.epicfightxparaglider.compat;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import tictim.paraglider.api.movement.Movement;
import tictim.paraglider.api.stamina.Stamina;
import tictim.paraglider.impl.movement.ServerPlayerMovement;

/**
 * Everything the compat needs to know about a player's Paraglider stamina.
 * <p>
 * Two thresholds matter and they are <b>not</b> the same thing:
 * <ul>
 *    <li><b>exhausted</b> - the bar is completely empty (that is the moment the animation and the
 *        Tired effect start),</li>
 *    <li><b>locked</b> - the player may no longer act. It starts at the same moment and, by default,
 *        only ends when the bar is 100% full again ({@code fullRechargeRequired}).</li>
 * </ul>
 */
public final class ParagliderStamina {
   /** Fractional cost that has not been converted into one stamina point yet. Server side only. */
   private static final Map<UUID, Double> PENDING_COST = new HashMap<>();
   /**
    * Vanilla's "infinite" duration value. The Tired effect stays until the compat removes it, so the
    * HUD shows the infinity symbol instead of a countdown that keeps restarting.
    */
   public static final int TIRED_INFINITE = -1;

   private ParagliderStamina() {
   }

   public static int get(Player player) {
      try {
         return Stamina.get(player).stamina();
      } catch (RuntimeException var2) {
         return 0;
      }
   }

   public static int max(Player player) {
      try {
         return Stamina.get(player).maxStamina();
      } catch (RuntimeException var2) {
         return 0;
      }
   }

   public static boolean isDepleted(Player player) {
      try {
         return Stamina.get(player).isDepleted();
      } catch (RuntimeException var2) {
         return false;
      }
   }

   public static void set(Player player, float value) {
      try {
         Stamina stamina = Stamina.get(player);
         stamina.setStamina(Mth.m_14045_(Math.round(value), 0, stamina.maxStamina()));
         markDirty(player);
      } catch (RuntimeException var3) {
      }

   }

   public static boolean take(Player player, double amount) {
      int cost = (int)Math.max(0L, Math.round(amount));
      if (cost <= 0) {
         return true;
      } else {
         try {
            Stamina stamina = Stamina.get(player);
            int taken = stamina.takeStamina(cost, false, false);
            markDirty(player);
            return taken >= cost;
         } catch (RuntimeException var6) {
            return false;
         }
      }
   }

   public static void setRecoveryDelay(Player player, int ticks) {
      try {
         Movement.get(player).setRecoveryDelay(ticks);
         markDirty(player);
      } catch (RuntimeException var3) {
      }

   }

   /**
    * Takes a possibly fractional amount of stamina, carrying the remainder over to the next call.
    * Paraglider only works with whole stamina points, so per-tick sprint/swim costs need this.
    */
   public static void takeFractional(Player player, double amount) {
      if (amount <= 0.0D) {
         return;
      }
      UUID id = player.m_20148_();
      double pending = PENDING_COST.getOrDefault(id, 0.0D) + amount;
      int whole = (int)Math.floor(pending);
      if (whole <= 0) {
         PENDING_COST.put(id, pending);
         return;
      }
      PENDING_COST.put(id, pending - whole);
      take(player, whole);
   }

   /**
    * False for players that must not spend stamina at all: creative mode, spectator and anything
    * that is currently flying (creative flight and modded flight both set {@code Abilities.flying}).
    * Elytra flight needs no check, it never sprint-drains or aims.
    */
   public static boolean drainsAllowed(Player player) {
      if (player == null) {
         return false;
      }
      if (player.m_5833_() || player.m_7500_()) {
         return false;
      }
      return !player.m_150110_().f_35935_;
   }

   /** True when the bar holds nothing at all. This is the moment the animation triggers. */
   public static boolean isExhausted(Player player) {
      try {
         Stamina stamina = Stamina.get(player);
         if (stamina.maxStamina() <= 0) {
            return false;
         }
         // Paraglider (ServerBotWStamina) raises "depleted" the moment the bar reaches zero and
         // clears it only when the bar is completely full again, which is exactly the window the
         // pack asked for.
         return stamina.isDepleted() || stamina.stamina() <= 0;
      } catch (RuntimeException ignored) {
         return false;
      }
   }

   /** True when the bar is completely full. Only then the action lock can end. */
   public static boolean isFull(Player player) {
      try {
         Stamina stamina = Stamina.get(player);
         return stamina.maxStamina() > 0 && !stamina.isDepleted() && stamina.stamina() >= stamina.maxStamina();
      } catch (RuntimeException ignored) {
         return false;
      }
   }

   public static boolean hasTired(Player player) {
      return ModEffects.TIRED.isPresent() && player.m_21023_(ModEffects.tired());
   }

   /**
    * The "no stamina, no action" flag.
    * <p>
    * With the Tired effect enabled the effect itself is the flag, so it survives a relog and is
    * synced to the client for free. Without it, the plain "bar is empty" check is used.
    */
   public static boolean isLocked(Player player) {
      if (!CompatConfig.depletedActionLock()) {
         return false;
      }
      if (player.m_7500_() || player.m_5833_()) {
         return false;
      }
      // Either signal is enough. The effect is the long-lived flag (it survives until the bar is
      // full again), the empty bar is the immediate trigger - so a missing/late effect sync can
      // never let a drained player act.
      if (CompatConfig.tiredEffect() && hasTired(player)) {
         return true;
      }
      return isExhausted(player);
   }

   /**
    * Server side state machine of the lock: applied when the bar empties, removed when it is full
    * again (or immediately when {@code fullRechargeRequired} is off).
    */
   public static void updateExhaustion(Player player) {
      if (player.m_9236_().m_5776_()) {
         return;
      }
      if (player.m_7500_() || player.m_5833_()) {
         clearTired(player);
         return;
      }
      boolean empty = isExhausted(player);
      boolean full = isFull(player);
      boolean releaseNow = !CompatConfig.fullRechargeRequired() && !empty;

      if (CompatConfig.tiredEffect()) {
         boolean has = hasTired(player);
         if (empty) {
            // Infinite until the compat removes it (bar full again). A finite instance left over
            // from an older build is upgraded in place, so it never turns into a countdown.
            MobEffectInstance instance = has ? player.m_21124_(ModEffects.tired()) : null;
            if (instance == null || instance.m_19557_() != TIRED_INFINITE) {
               player.m_7292_(new MobEffectInstance(ModEffects.tired(), TIRED_INFINITE, 0, false, false, true));
               EpicFightXParagliderStaminaCompat.LOGGER.info(
                       "[epicfightxparaglider] Tired applied to {} - stamina {}/{}, infinite until refilled",
                       player.m_5446_().getString(), get(player), max(player));
            }
         } else if (has && (full || releaseNow)) {
            player.m_21195_(ModEffects.tired());
            EpicFightXParagliderStaminaCompat.LOGGER.info(
                    "[epicfightxparaglider] Tired cleared from {} - stamina {}/{}, actions unlocked",
                    player.m_5446_().getString(), get(player), max(player));
         }
      } else if (empty && !player.m_21023_(MobEffects.f_19613_)) {
         // Legacy behaviour: the two vanilla effects, still tied to the same lock window.
         player.m_7292_(new MobEffectInstance(MobEffects.f_19613_, 40, 0, false, false, true));
         player.m_7292_(new MobEffectInstance(MobEffects.f_19597_, 40, 0, false, false, true));
      }
   }

   public static void clearTired(Player player) {
      if (hasTired(player)) {
         player.m_21195_(ModEffects.tired());
      }
   }

   public static void clearPending(Player player) {
      PENDING_COST.remove(player.m_20148_());
   }

   public static void markDirty(Player player) {
      try {
         Movement movement = Movement.get(player);
         if (movement instanceof ServerPlayerMovement serverMovement) {
            serverMovement.markMovementChanged();
         }
      } catch (RuntimeException var3) {
      }

   }
}
