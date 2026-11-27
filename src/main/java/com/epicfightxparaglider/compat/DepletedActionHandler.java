package com.epicfightxparaglider.compat;

import com.epicfightxparaglider.compat.animation.ExhaustedAnimations;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

/**
 * Applies the "no stamina, no action" rule.
 * <p>
 * While the stamina bar is empty <b>and not refilled yet</b> only walking and jumping are allowed.
 * Any other action is refused and plays the exhausted stagger animation, so the player is visibly
 * paralysed instead of simply nothing happening.
 * <p>
 * The lock itself lives in {@link ParagliderStamina#isLocked(Player)} / the Tired effect, this class
 * only reacts to the individual action channels:
 * <ul>
 *    <li>Epic Fight skills (attacks, dodge, guard, weapon skills) -> {@code SkillGateMixin},</li>
 *    <li>vanilla paths -> the Forge events below (attack, item use, block/entity interaction,
 *        mining, shield block, sprinting).</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = EpicFightXParagliderStaminaCompat.MOD_ID)
public final class DepletedActionHandler {
   private static final String PARALYSIS_TICK = "efpsParalysisTick";
   private static final String PARALYSIS_END = "efpsParalysisEnd";
   /** Fallback length of the stagger animation (tired.json is ~5.67s), used if it is not loaded yet. */
   private static final int DEFAULT_PARALYSIS_TICKS = 120;
   /** Players whose first refused action has already been written to the log. */
   private static final java.util.Set<java.util.UUID> REPORTED = java.util.concurrent.ConcurrentHashMap.newKeySet();
   /** Wall clock time until which the client already shows the stagger. */
   private static long CLIENT_STAGGER_END;

   private DepletedActionHandler() {
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onAttack(AttackEntityEvent event) {
      if (refuse(event.getEntity())) {
         event.setCanceled(true);
      }
   }

   /**
    * Last line of defence for attacks: whatever code path produced the hit (vanilla melee, an Epic
    * Fight attack animation, a weapon script), the damage itself passes through here. While the
    * player is locked out of stamina the hit simply does nothing.
    */
   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onLivingHurt(LivingHurtEvent event) {
      if (!(event.getSource().m_7639_() instanceof Player attacker)) {
         return;
      }
      if (refuse(attacker, false)) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onUseItem(LivingEntityUseItemEvent.Start event) {
      if (event.getEntity() instanceof Player player && refuse(player)) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
      if (refuse(event.getEntity())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
      if (refuse(event.getEntity())) {
         event.setCanceled(true);
      }
   }

   /** Swinging at nothing is an action too, and the server never sees it - play it locally. */
   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onLeftClickEmpty(PlayerInteractEvent.LeftClickEmpty event) {
      Player player = event.getEntity();
      if (player != null && ParagliderStamina.isLocked(player)) {
         playStaggerClientSide(player);
      }
   }

   /** Mining is an action as well, so the swing (client) and the break (server) are refused. */
   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
      if (CompatConfig.depletedBlockBreaking() && refuse(event.getEntity())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onBlockBreak(BlockEvent.BreakEvent event) {
      if (CompatConfig.depletedBlockBreaking() && event.getPlayer() != null && refuse(event.getPlayer())) {
         event.setCanceled(true);
      }
   }

   /** Trading, mounting, feeding animals and every other right click on an entity. */
   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
      if (CompatConfig.depletedBlockInteracting() && refuse(event.getEntity())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onEntityInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
      if (CompatConfig.depletedBlockInteracting() && refuse(event.getEntity())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onShieldBlock(ShieldBlockEvent event) {
      if (event.getEntity() instanceof Player player && ParagliderStamina.isLocked(player)) {
         event.setCanceled(true);
         paralyse(player);
      }
   }

   /**
    * Runs the lock state machine (Tired effect on/off) and keeps the "walking only" part of the
    * rule: sprinting and item use are actions, plain walking and jumping are not.
    */
   @SubscribeEvent
   public static void onLivingTick(LivingEvent.LivingTickEvent event) {
      if (!(event.getEntity() instanceof Player player) || player.m_9236_().m_5776_()) {
         return;
      }
      ParagliderStamina.updateExhaustion(player);
      if (!ParagliderStamina.isLocked(player)) {
         return;
      }
      // While the stagger plays nothing regenerates either.
      if (player.m_9236_().m_46467_() < player.getPersistentData().m_128454_(PARALYSIS_END)) {
         ParagliderStamina.setRecoveryDelay(player, 40);
      }
      if (player.m_20142_()) {
         player.m_6858_(false);
      }
      if (player.m_6117_()) {
         player.m_21253_();
      }
   }

   /**
    * Called by {@code SkillGateMixin} when Epic Fight refuses a skill because the stamina bar is
    * empty. Public so the mixin package can share the exact same cooldown/stagger logic.
    */
   public static void refuseSkill(Player player) {
      if (player.m_9236_().m_5776_()) {
         // The client refuses the cast locally, so no packet reaches the server and only a local
         // play can show the stagger.
         playStaggerClientSide(player);
      } else {
         paralyse(player);
      }
   }

   /** Returns true when the action must be refused (and plays the stagger animation once). */
   private static boolean refuse(Player player) {
      return refuse(player, true);
   }

   private static boolean refuse(Player player, boolean playAnimation) {
      if (player == null || !ParagliderStamina.isLocked(player)) {
         return false;
      }
      if (!player.m_9236_().m_5776_()) {
         // Trying to act always pauses regeneration, even when the stagger is still on cooldown.
         ParagliderStamina.setRecoveryDelay(player, 40);
      }
      if (playAnimation) {
         // Also cancel on the client so no prediction (ghost block, swing, item use) happens;
         // paralyse() itself only runs on the server.
         paralyse(player);
      }
      report(player);
      return true;
   }

   /** One line per player and session so a tester can confirm the lock is actually armed. */
   private static void report(Player player) {
      if (player.m_9236_().m_5776_()) {
         return;
      }
      if (REPORTED.add(player.m_20148_())) {
         EpicFightXParagliderStaminaCompat.LOGGER.info(
                 "[epicfightxparaglider] stamina lock active for {} - actions are refused until stamina is full again",
                 player.m_5446_().getString());
      }
   }

   private static void paralyse(Player player) {
      if (!CompatConfig.depletedParalysis() || player.m_9236_().m_5776_()) {
         return;
      }
      long now = player.m_9236_().m_46467_();
      CompoundTag data = player.getPersistentData();
      // While the stagger animation is still running there is nothing to restart.
      if (now < data.m_128454_(PARALYSIS_END)) {
         return;
      }
      if (now - data.m_128454_(PARALYSIS_TICK) < CompatConfig.depletedParalysisCooldown()) {
         return;
      }
      data.m_128356_(PARALYSIS_TICK, now);
      data.m_128356_(PARALYSIS_END, now + paralysisTicks());
      // No stamina regeneration during the stagger.
      ParagliderStamina.setRecoveryDelay(player, 40);

      PlayerPatch<?> patch = EpicFightCapabilities.getPlayerPatch(player);
      if (patch != null && ExhaustedAnimations.EXHAUSTED_ACTION != null) {
         patch.playAnimationSynchronized(ExhaustedAnimations.EXHAUSTED_ACTION, 0.1F);
      }
   }

   /**
    * Client side counterpart of {@link #paralyse(Player)}.
    * <p>
    * The input handler cancels the mouse click before it is sent, so the server never sees that
    * action and cannot answer with the stagger. The acting client therefore plays the same
    * animation locally; the server stays authoritative for everything that actually changes state.
    */
   public static void playStaggerClientSide(Player player) {
      if (player == null || !player.m_9236_().m_5776_() || ExhaustedAnimations.EXHAUSTED_ACTION == null) {
         return;
      }
      long now = System.currentTimeMillis();
      if (now < CLIENT_STAGGER_END) {
         return;
      }
      CLIENT_STAGGER_END = now + (long)(paralysisTicks() * 50.0F);
      PlayerPatch<?> patch = EpicFightCapabilities.getPlayerPatch(player);
      if (patch != null) {
         patch.playAnimationInClientSide(ExhaustedAnimations.EXHAUSTED_ACTION, 0.1F);
      }
   }

   /** Length of the stagger animation in ticks, so a second press cannot cut it in half. */
   private static int paralysisTicks() {
      try {
         StaticAnimation animation = ExhaustedAnimations.EXHAUSTED_ACTION.get();
         return Math.max(20, (int)(animation.getTotalTime() * 20.0F));
      } catch (Throwable ignored) {
         return DEFAULT_PARALYSIS_TICKS;
      }
   }
}
