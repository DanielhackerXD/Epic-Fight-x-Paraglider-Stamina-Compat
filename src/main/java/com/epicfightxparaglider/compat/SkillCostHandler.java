package com.epicfightxparaglider.compat;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import yesman.epicfight.skill.Skill.Resource;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.capabilities.item.CapabilityItem;
import yesman.epicfight.world.capabilities.item.WeaponCategory;
import yesman.epicfight.world.capabilities.item.CapabilityItem.Styles;
import yesman.epicfight.world.entity.eventlistener.SkillConsumeEvent;
import yesman.epicfight.world.entity.eventlistener.PlayerEventListener.EventType;

public final class SkillCostHandler {
   private static final UUID LISTENER_ID = UUID.fromString("b35ac1ea-8672-76a8-698e-78c41e8a6238");
   private static final int PRIORITY = 1000;
   private static final Set<PlayerPatch<?>> ATTACHED = Collections.newSetFromMap(Collections.synchronizedMap(new WeakHashMap()));

   private SkillCostHandler() {
   }

   public static void attach(PlayerPatch<?> playerPatch) {
      if (playerPatch != null && !ATTACHED.contains(playerPatch)) {
         ATTACHED.add(playerPatch);
         playerPatch.getEventListener().addEventListener(EventType.SKILL_CONSUME_EVENT, LISTENER_ID, SkillCostHandler::onSkillConsume, 1000);
      }
   }

   private static void onSkillConsume(SkillConsumeEvent event) {
      PlayerPatch<?> playerPatch = event.getPlayerPatch();
      Player player = (Player)playerPatch.getOriginal();
      // Creative mode, spectator and every kind of flight never pay stamina.
      if (!ParagliderStamina.drainsAllowed(player)) {
         return;
      }
      ItemStack stack = player.m_21205_();
      CapabilityItem itemCapability = EpicFightCapabilities.getItemStackCapability(stack);
      if (itemCapability == null) {
         return;
      }
      double cost = weaponCost(itemCapability);
      if (event.getResourceType() == Resource.WEAPON_CHARGE) {
         // Weapon innate skill ("talent"): a fixed config value wins over the category table.
         if (!CompatConfig.weaponInnateSkillConsumption()) {
            return;
         }
         double configured = CompatConfig.innateSkillCost();
         if (configured >= 0.0D) {
            cost = configured;
         }
         if (cost > 0.0D) {
            ParagliderStamina.take(player, cost);
         }
      } else if (event.getResourceType() == Resource.STAMINA && cost > 0.0D) {
         event.setAmount((float)((double)event.getAmount() + cost));
      }
   }

   private static double weaponCost(CapabilityItem itemCapability) {
      Attribute attribute = (Attribute)CompatAttributes.WEAPON_STAMINA_CONSUMPTION.get();
      Map<Attribute, AttributeModifier> attributes = itemCapability.getDamageAttributesInCondition(Styles.COMMON);
      if (attributes != null) {
         AttributeModifier modifier = (AttributeModifier)attributes.get(attribute);
         if (modifier != null) {
            return modifier.m_22218_();
         }
      }

      WeaponCategory category = itemCapability.getWeaponCategory();
      return category == null ? 0.0D : CompatConfig.categoryConsumption(category);
   }
}
