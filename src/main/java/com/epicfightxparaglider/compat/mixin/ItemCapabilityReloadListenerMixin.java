package com.epicfightxparaglider.compat.mixin;

import com.epicfightxparaglider.compat.CompatAttributes;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yesman.epicfight.api.data.reloader.ItemCapabilityReloadListener;

@Mixin(
   value = {ItemCapabilityReloadListener.class},
   remap = false
)
public abstract class ItemCapabilityReloadListenerMixin {
   @Unique
   private static final UUID COMPAT_STAMINA_COST_UUID = UUID.fromString("517634d1-8807-4555-906d-2b846b1a73b1");

   public ItemCapabilityReloadListenerMixin() {
   }

   @Inject(
      method = {"deserializeAttributes"},
      at = {@At("RETURN")},
      remap = false
   )
   private static void compat$readStaminaCost(CompoundTag tag, CallbackInfoReturnable<Map<Attribute, AttributeModifier>> cir) {
      if (tag.m_128441_("stamina_cost")) {
         Map<Attribute, AttributeModifier> attributes = (Map)cir.getReturnValue();
         if (attributes != null) {
            attributes.put((Attribute)CompatAttributes.WEAPON_STAMINA_CONSUMPTION.get(), new AttributeModifier(COMPAT_STAMINA_COST_UUID, "epicfightxparagliderstaminacompat:stamina_cost", tag.m_128459_("stamina_cost"), Operation.ADDITION));
         }
      }
   }
}
