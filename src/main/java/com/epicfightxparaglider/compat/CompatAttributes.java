package com.epicfightxparaglider.compat;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class CompatAttributes {
   public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(ForgeRegistries.ATTRIBUTES, "epicfightxparagliderstaminacompat");
   public static final RegistryObject<Attribute> WEAPON_STAMINA_CONSUMPTION = ATTRIBUTES.register("weapon_stamina_consumption", () -> (new RangedAttribute("weapon_stamina_consumption", 0.0D, 0.0D, 1000.0D)).m_22084_(true));

   private CompatAttributes() {
   }
}
