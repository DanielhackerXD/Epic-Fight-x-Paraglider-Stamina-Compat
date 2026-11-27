package com.epicfightxparaglider.compat;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig.Type;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod("epicfightxparagliderstaminacompat")
public final class EpicFightXParagliderStaminaCompat {
   public static final String MOD_ID = "epicfightxparagliderstaminacompat";
   public static final Logger LOGGER = LogUtils.getLogger();

   public EpicFightXParagliderStaminaCompat() {
      CompatAttributes.ATTRIBUTES.register(FMLJavaModLoadingContext.get().getModEventBus());
      ModEffects.MOB_EFFECTS.register(FMLJavaModLoadingContext.get().getModEventBus());
      ModLoadingContext.get().registerConfig(Type.SERVER, CompatConfig.SPEC);
      MinecraftForge.EVENT_BUS.register(new ShieldBlockHandler());
      MinecraftForge.EVENT_BUS.register(new PlayerJoinHandler());
   }
}
