package com.epicfightxparaglider.compat;

import java.util.UUID;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * The single "Tired" status effect.
 * <p>
 * It replaces the two vanilla effects (Weakness + Slowness) that used to be applied one by one when
 * the stamina bar ran dry. Both penalties are baked into this one effect as attribute modifiers, so
 * the HUD shows a single, translatable entry:
 *
 * <pre>effect.epicfightxparagliderstaminacompat.tired</pre>
 *
 * <p>The effect also doubles as the "no stamina, no action" lock flag: it is applied the moment the
 * bar hits zero and removed only once the bar is completely full again, which is exactly the rule
 * the pack asked for. Because the effect is synced by vanilla, the client always knows about the
 * lock without an extra packet.
 */
public final class ModEffects {
   public static final DeferredRegister<MobEffect> MOB_EFFECTS =
           DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, EpicFightXParagliderStaminaCompat.MOD_ID);

   /** UUIDs are only used internally by Minecraft to keep the modifiers apart. */
   private static final UUID ATTACK_UUID = UUID.fromString("6f0e1a52-3d7c-4a2e-9c5f-1b0d4f6a7c11");
   private static final UUID SPEED_UUID = UUID.fromString("6f0e1a52-3d7c-4a2e-9c5f-1b0d4f6a7c12");

   /**
    * Weakness I (-4 attack damage, same number as the vanilla effect) plus Slowness I (-15% walk
    * speed, also the vanilla value). Both scale with the amplifier like the vanilla effects do.
    */
   public static final RegistryObject<MobEffect> TIRED = MOB_EFFECTS.register("tired",
           () -> new MobEffect(MobEffectCategory.HARMFUL, 0x8C6B4F) {
           }
                   .m_19472_(Attributes.f_22281_, ATTACK_UUID.toString(), -4.0D,
                           AttributeModifier.Operation.ADDITION)
                   .m_19472_(Attributes.f_22279_, SPEED_UUID.toString(), -0.15D,
                           AttributeModifier.Operation.MULTIPLY_TOTAL));

   private ModEffects() {
   }

   public static MobEffect tired() {
      return TIRED.get();
   }
}
