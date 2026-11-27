package com.epicfightxparaglider.compat.animation;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import yesman.epicfight.api.animation.AnimationManager;
import yesman.epicfight.api.animation.types.ActionAnimation;
import yesman.epicfight.api.animation.types.MovementAnimation;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.gameasset.Armatures;

@EventBusSubscriber(
   modid = "epicfightxparagliderstaminacompat",
   bus = Bus.MOD
)
public final class ExhaustedAnimations {
   /** One-shot animation played when the player tries to act with an empty stamina bar. */
   public static AnimationManager.AnimationAccessor<ActionAnimation> EXHAUSTED_ACTION;
   public static AnimationManager.AnimationAccessor<StaticAnimation> EXHAUSTED_IDLE;
   public static AnimationManager.AnimationAccessor<StaticAnimation> EXHAUSTED_IDLE_CROSSBOW;
   public static AnimationManager.AnimationAccessor<StaticAnimation> EXHAUSTED_IDLE_GREATSWORD;
   public static AnimationManager.AnimationAccessor<StaticAnimation> EXHAUSTED_IDLE_OCHS;
   public static AnimationManager.AnimationAccessor<StaticAnimation> EXHAUSTED_IDLE_SHEATH;
   public static AnimationManager.AnimationAccessor<StaticAnimation> EXHAUSTED_IDLE_SPEAR;
   public static AnimationManager.AnimationAccessor<StaticAnimation> EXHAUSTED_IDLE_TACHI;
   public static AnimationManager.AnimationAccessor<StaticAnimation> EXHAUSTED_IDLE_UNSHEATH;
   public static AnimationManager.AnimationAccessor<MovementAnimation> EXHAUSTED_WALK;
   public static AnimationManager.AnimationAccessor<MovementAnimation> EXHAUSTED_WALK_CROSSBOW;
   public static AnimationManager.AnimationAccessor<MovementAnimation> EXHAUSTED_WALK_GREATSWORD;
   public static AnimationManager.AnimationAccessor<MovementAnimation> EXHAUSTED_WALK_OCHS;
   public static AnimationManager.AnimationAccessor<MovementAnimation> EXHAUSTED_WALK_SHEATH;
   public static AnimationManager.AnimationAccessor<MovementAnimation> EXHAUSTED_WALK_TACHI;
   public static AnimationManager.AnimationAccessor<MovementAnimation> EXHAUSTED_WALK_UCHIGATANA;
   public static AnimationManager.AnimationAccessor<MovementAnimation> EXHAUSTED_WALK_UNSHEATH;

   private ExhaustedAnimations() {
   }

   @SubscribeEvent
   public static void onAnimationRegistry(AnimationManager.AnimationRegistryEvent event) {
      event.newBuilder("epicfightxparagliderstaminacompat", ExhaustedAnimations::build);
   }

   private static void build(AnimationManager.AnimationBuilder builder) {
      // tired.json is a 5.67s one-shot stagger. It has to be an ActionAnimation, not a plain
      // StaticAnimation: only an action animation sets INACTION / UPDATE_LIVING_MOTION=false for its
      // whole duration, which is what stops the client animator from replacing it with the exhausted
      // idle one frame later (a plain StaticAnimation is invisible for that exact reason).
      EXHAUSTED_ACTION = builder.nextAccessor("biped/living/exhausted_action", (accessor) -> new ActionAnimation(0.15F, accessor, Armatures.BIPED));
      EXHAUSTED_IDLE = builder.nextAccessor("biped/living/exhausted_idle", (accessor) -> new StaticAnimation(true, accessor, Armatures.BIPED));
      EXHAUSTED_IDLE_CROSSBOW = builder.nextAccessor("biped/living/exhausted_idle_crossbow", (accessor) -> new StaticAnimation(true, accessor, Armatures.BIPED));
      EXHAUSTED_IDLE_GREATSWORD = builder.nextAccessor("biped/living/exhausted_idle_greatsword", (accessor) -> new StaticAnimation(true, accessor, Armatures.BIPED));
      EXHAUSTED_IDLE_OCHS = builder.nextAccessor("biped/living/exhausted_idle_ochs", (accessor) -> new StaticAnimation(true, accessor, Armatures.BIPED));
      EXHAUSTED_IDLE_SHEATH = builder.nextAccessor("biped/living/exhausted_idle_sheath", (accessor) -> new StaticAnimation(true, accessor, Armatures.BIPED));
      EXHAUSTED_IDLE_SPEAR = builder.nextAccessor("biped/living/exhausted_idle_spear", (accessor) -> new StaticAnimation(true, accessor, Armatures.BIPED));
      EXHAUSTED_IDLE_TACHI = builder.nextAccessor("biped/living/exhausted_idle_tachi", (accessor) -> new StaticAnimation(true, accessor, Armatures.BIPED));
      EXHAUSTED_IDLE_UNSHEATH = builder.nextAccessor("biped/living/exhausted_idle_unsheath", (accessor) -> new StaticAnimation(true, accessor, Armatures.BIPED));
      EXHAUSTED_WALK = builder.nextAccessor("biped/living/exhausted_walk", (accessor) -> new MovementAnimation(true, accessor, Armatures.BIPED));
      EXHAUSTED_WALK_CROSSBOW = builder.nextAccessor("biped/living/exhausted_walk_crossbow", (accessor) -> new MovementAnimation(true, accessor, Armatures.BIPED));
      EXHAUSTED_WALK_GREATSWORD = builder.nextAccessor("biped/living/exhausted_walk_greatsword", (accessor) -> new MovementAnimation(true, accessor, Armatures.BIPED));
      EXHAUSTED_WALK_OCHS = builder.nextAccessor("biped/living/exhausted_walk_ochs", (accessor) -> new MovementAnimation(true, accessor, Armatures.BIPED));
      EXHAUSTED_WALK_SHEATH = builder.nextAccessor("biped/living/exhausted_walk_sheath", (accessor) -> new MovementAnimation(true, accessor, Armatures.BIPED));
      EXHAUSTED_WALK_TACHI = builder.nextAccessor("biped/living/exhausted_walk_tachi", (accessor) -> new MovementAnimation(true, accessor, Armatures.BIPED));
      EXHAUSTED_WALK_UCHIGATANA = builder.nextAccessor("biped/living/exhausted_walk_uchigatana", (accessor) -> new MovementAnimation(true, accessor, Armatures.BIPED));
      EXHAUSTED_WALK_UNSHEATH = builder.nextAccessor("biped/living/exhausted_walk_unsheath", (accessor) -> new MovementAnimation(true, accessor, Armatures.BIPED));
   }
}
