package com.epicfightxparaglider.compat;

import com.google.common.collect.Maps;
import java.util.Locale;
import java.util.Map;
import net.minecraftforge.common.ForgeConfigSpec;
import yesman.epicfight.world.capabilities.item.CapabilityItem;
import yesman.epicfight.world.capabilities.item.WeaponCategory;
import yesman.epicfight.world.capabilities.item.CapabilityItem.WeaponCategories;

public final class CompatConfig {
   public static final ForgeConfigSpec SPEC;
   public static final ForgeConfigSpec.DoubleValue STAMINA_MULTIPLIER;
   public static final ForgeConfigSpec.BooleanValue WEAPON_INNATE_SKILL_CONSUMPTION;
   public static final ForgeConfigSpec.DoubleValue CHARGING_CONSUMPTION;
   public static final ForgeConfigSpec.DoubleValue AIMING_CONSUMPTION;
   public static final ForgeConfigSpec.DoubleValue SHIELD_BLOCK_CONSUMPTION;
   public static final ForgeConfigSpec.DoubleValue INNATE_SKILL_COST;
   public static final ForgeConfigSpec.DoubleValue SPRINT_CONSUMPTION;
   public static final ForgeConfigSpec.DoubleValue SWIM_CONSUMPTION;
   public static final ForgeConfigSpec.DoubleValue STAMINA_REGEN_MULTIPLIER;
   public static final ForgeConfigSpec.BooleanValue DEPLETED_ACTION_LOCK;
   public static final ForgeConfigSpec.BooleanValue DEPLETED_PARALYSIS;
   public static final ForgeConfigSpec.IntValue DEPLETED_PARALYSIS_COOLDOWN;
   public static final ForgeConfigSpec.BooleanValue DEPLETED_BLOCK_BREAKING;
   public static final ForgeConfigSpec.BooleanValue DEPLETED_BLOCK_INTERACTING;
   public static final ForgeConfigSpec.BooleanValue FULL_RECHARGE_REQUIRED;
   public static final ForgeConfigSpec.BooleanValue TIRED_EFFECT;
   public static final Map<WeaponCategory, ForgeConfigSpec.DoubleValue> WEAPON_CATEGORIES_COMMON_CONSUMPTION = Maps.newHashMap();
   private static final double DEFAULT_CATEGORY_CONSUMPTION = 2.0D;

   private CompatConfig() {
   }

   public static double staminaMultiplier() {
      return read(STAMINA_MULTIPLIER);
   }

   public static double chargingConsumption() {
      return read(CHARGING_CONSUMPTION);
   }

   public static double aimingConsumption() {
      return read(AIMING_CONSUMPTION);
   }

   public static double shieldBlockConsumption() {
      return read(SHIELD_BLOCK_CONSUMPTION);
   }

   /** Fixed stamina cost of a weapon innate skill, or -1 to keep the per-category value. */
   public static double innateSkillCost() {
      return read(INNATE_SKILL_COST);
   }

   public static double sprintConsumption() {
      return read(SPRINT_CONSUMPTION);
   }

   public static double swimConsumption() {
      return read(SWIM_CONSUMPTION);
   }

   public static double staminaRegenMultiplier() {
      return read(STAMINA_REGEN_MULTIPLIER);
   }

   public static boolean depletedActionLock() {
      return read(DEPLETED_ACTION_LOCK);
   }

   public static boolean depletedParalysis() {
      return read(DEPLETED_PARALYSIS);
   }

   public static int depletedParalysisCooldown() {
      return read(DEPLETED_PARALYSIS_COOLDOWN);
   }

   public static boolean depletedBlockBreaking() {
      return read(DEPLETED_BLOCK_BREAKING);
   }

   public static boolean depletedBlockInteracting() {
      return read(DEPLETED_BLOCK_INTERACTING);
   }

   public static boolean fullRechargeRequired() {
      return read(FULL_RECHARGE_REQUIRED);
   }

   public static boolean tiredEffect() {
      return read(TIRED_EFFECT);
   }

   public static boolean weaponInnateSkillConsumption() {
      return read(WEAPON_INNATE_SKILL_CONSUMPTION);
   }

   public static double categoryConsumption(WeaponCategory category) {
      ForgeConfigSpec.DoubleValue value = (ForgeConfigSpec.DoubleValue)WEAPON_CATEGORIES_COMMON_CONSUMPTION.get(category);
      return value == null ? 0.0D : read(value);
   }

   private static <T> T read(ForgeConfigSpec.ConfigValue<T> value) {
      return (T)(SPEC.isLoaded() ? value.get() : value.getDefault());
   }

   static {
      ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
      builder.push("paraglider");
      STAMINA_MULTIPLIER = builder.comment(new String[]{"Multiplier applied to Paraglider's maximum and starting stamina.", "2.0 reproduces the 'Paraglider with double stamina' fork this mod is built from.", "Set to 1.0 for vanilla Paraglider numbers.", "Requires a game restart (it is read while the stamina wheel is built)."}).defineInRange("staminaMultiplier", 2.0D, 0.1D, 16.0D);
      builder.pop();
      builder.push("EpicFight");
      builder.push("Stamina consumption");
      WEAPON_INNATE_SKILL_CONSUMPTION = builder.comment("Whether weapon innate skills consume the amount defined by the weapon category.").define("weapon_innate_skill_consumption", true);
      CHARGING_CONSUMPTION = builder.comment("Stamina consumed every tick while charging a skill (20 ticks = 1 second).").defineInRange("charging", 1.0D, 0.0D, 1000.0D);
      AIMING_CONSUMPTION = builder.comment("Stamina consumed every tick while aiming a bow/crossbow/spear (20 ticks = 1 second).").defineInRange("aiming", 1.0D, 0.0D, 1000.0D);
      SHIELD_BLOCK_CONSUMPTION = builder.comment("Stamina consumed when blocking a hit with a shield.").defineInRange("shield_blocking", 1.0D, 0.0D, 1000.0D);
      INNATE_SKILL_COST = builder.comment(new String[]{"Fixed stamina cost of a WEAPON INNATE SKILL (the weapon's own skill, 'talent').", "-1 = keep the automatic value: the weapon category entry below, or the weapon's stamina_cost attribute.", ">= 0 = every innate skill costs exactly this much, ignoring the category table."}).defineInRange("innate_skill_cost", -1.0D, -1.0D, 1000.0D);
      SPRINT_CONSUMPTION = builder.comment(new String[]{"Stamina consumed every tick while sprinting on the ground.", "Fractional values are accumulated, so 0.15 means roughly 3 stamina per second."}).defineInRange("sprinting", 0.15D, 0.0D, 1000.0D);
      SWIM_CONSUMPTION = builder.comment("Stamina consumed every tick while swimming (includes sprint-swimming).").defineInRange("swimming", 0.2D, 0.0D, 1000.0D);
      builder.push("Weapon categories");
      builder.comment(new String[]{"Extra stamina consumed per weapon category. Added on top of the skill's own cost.", "A weapon capability JSON 'stamina_cost' value overrides this entry."}).push("Common");

      for(CapabilityItem.WeaponCategories category : WeaponCategories.values()) {
         WEAPON_CATEGORIES_COMMON_CONSUMPTION.put(category, builder.defineInRange(category.name().toLowerCase(Locale.ROOT), 2.0D, 0.0D, 1000.0D));
      }

      builder.pop();
      builder.pop();
      builder.pop();
      builder.pop();
      builder.push("Exhaustion");
      STAMINA_REGEN_MULTIPLIER = builder.comment(new String[]{"Multiplier applied to Paraglider's stamina regeneration rate.", "1.0 keeps the original speed, 2.0 regenerates twice as fast, 0.5 halves it.", "0.0 disables natural regeneration completely."}).defineInRange("staminaRegenMultiplier", 1.0D, 0.0D, 10.0D);
      DEPLETED_ACTION_LOCK = builder.comment(new String[]{"When stamina is completely drained the player can only walk and jump.", "Attacks, skills, item use, shield blocking and sprinting are refused."}).define("depletedActionLock", true);
      DEPLETED_PARALYSIS = builder.comment("Play the exhausted stagger animation when the player tries to act without stamina.").define("depletedParalysisAnimation", true);
      DEPLETED_PARALYSIS_COOLDOWN = builder.comment("Minimum ticks between two paralysis animations.").defineInRange("depletedParalysisCooldown", 30, 5, 200);
      DEPLETED_BLOCK_BREAKING = builder.comment("Refuse block breaking (left click) while the stamina bar is empty.").define("depletedBlockBreaking", true);
      DEPLETED_BLOCK_INTERACTING = builder.comment("Refuse right-clicking entities (trading, mounting, feeding...) while the stamina bar is empty.").define("depletedBlockInteracting", true);
      FULL_RECHARGE_REQUIRED = builder.comment(new String[]{"The bar must be refilled completely before any action is allowed again.", "true  = after the stamina bar hits zero every action is refused until stamina is full (default).", "false = the lock ends as soon as any stamina has regenerated."}).define("fullRechargeRequired", true);
      TIRED_EFFECT = builder.comment(new String[]{"Apply the single 'Tired' status effect (Weakness + Slowness combined) when the stamina bar runs dry.", "The effect is also the action-lock flag and is removed once stamina is full again.", "false = use the two vanilla effects (Weakness + Slowness) instead."}).define("tiredEffect", true);
      builder.pop();
      SPEC = builder.build();
   }
}
