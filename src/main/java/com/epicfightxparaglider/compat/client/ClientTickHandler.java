package com.epicfightxparaglider.compat.client;

import com.epicfightxparaglider.compat.EpicFightXParagliderStaminaCompat;
import com.epicfightxparaglider.compat.ParagliderStamina;
import com.epicfightxparaglider.compat.animation.ExhaustedMotions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import yesman.epicfight.api.animation.LivingMotion;
import yesman.epicfight.api.animation.LivingMotions;
import yesman.epicfight.client.world.capabilites.entitypatch.player.AbstractClientPlayerPatch;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.item.CapabilityItem;
import yesman.epicfight.world.capabilities.item.Style;
import yesman.epicfight.world.item.GreatswordItem;
import yesman.epicfight.world.item.LongswordItem;
import yesman.epicfight.world.item.SpearItem;
import yesman.epicfight.world.item.TachiItem;
import yesman.epicfight.world.item.UchigatanaItem;

/**
 * Per-client-tick fallback that writes the exhausted living motion back to
 * {@code currentLivingMotion}, mirroring the 1.18.2 {@code MixinClientAnimator#poseTick} TAIL
 * injection.
 * <p>
 * The mixin on {@code updateMotion} only runs when Epic Fight's animation-player "finished" branch
 * fires, which is not every frame. Driving it from the Forge client tick guarantees the exhausted
 * animation is re-applied every frame so the state machine cannot override it back to idle.
 */
@Mod.EventBusSubscriber(modid = EpicFightXParagliderStaminaCompat.MOD_ID, value = Dist.CLIENT)
public final class ClientTickHandler {
   private ClientTickHandler() {
   }

   @SubscribeEvent
   public static void onClientTick(TickEvent.ClientTickEvent event) {
      if (event.phase != TickEvent.Phase.END) {
         return;
      }
      Minecraft minecraft = Minecraft.m_91087_();
      if (minecraft.f_91074_ == null || minecraft.f_91073_ == null) {
         return;
      }
      AbstractClientPlayerPatch<?> patch = EpicFightCapabilities.getEntityPatch(minecraft.f_91074_, AbstractClientPlayerPatch.class);
      if (patch == null) {
         return;
      }
      Player player = (Player)patch.getOriginal();
      if (player == null || player.m_9236_().m_5776_()) {
         return;
      }
      if (!ParagliderStamina.isExhausted(player)) {
         return;
      }
      if (patch.getEntityState() == null || patch.getEntityState().inaction() || !patch.getEntityState().updateLivingMotion()) {
         return;
      }
      LivingMotion current = patch.currentLivingMotion;
      boolean walking = current == LivingMotions.WALK || current == LivingMotions.RUN;
      if (current != LivingMotions.IDLE && !walking) {
         return;
      }
      LivingMotion next = exhaustedMotion(patch, player, walking);
      if (next != null && next != current) {
         patch.currentLivingMotion = next;
      }
   }

   private static LivingMotion exhaustedMotion(AbstractClientPlayerPatch<?> patch, Player player, boolean walking) {
      ItemStack stack = ((AbstractClientPlayer)player).m_21205_();
      CapabilityItem capability = EpicFightCapabilities.getItemStackCapability(stack);
      Style style = capability == null ? CapabilityItem.Styles.COMMON : capability.getStyle(patch);
      if (stack.m_41720_() instanceof CrossbowItem) {
         return walking ? ExhaustedMotions.EXHAUSTED_WALK_CROSSBOW : ExhaustedMotions.EXHAUSTED_IDLE_CROSSBOW;
      }
      if (stack.m_41720_() instanceof LongswordItem) {
         return style == CapabilityItem.Styles.OCHS
               ? (walking ? ExhaustedMotions.EXHAUSTED_WALK_OCHS : ExhaustedMotions.EXHAUSTED_IDLE_OCHS)
               : (walking ? ExhaustedMotions.EXHAUSTED_WALK_GREATSWORD : ExhaustedMotions.EXHAUSTED_IDLE_GREATSWORD);
      }
      if (stack.m_41720_() instanceof GreatswordItem) {
         return walking ? ExhaustedMotions.EXHAUSTED_WALK_GREATSWORD : ExhaustedMotions.EXHAUSTED_IDLE_GREATSWORD;
      }
      if (stack.m_41720_() instanceof TachiItem) {
         return walking ? ExhaustedMotions.EXHAUSTED_WALK_TACHI : ExhaustedMotions.EXHAUSTED_IDLE_TACHI;
      }
      if (stack.m_41720_() instanceof SpearItem && style == CapabilityItem.Styles.TWO_HAND) {
         return walking ? ExhaustedMotions.EXHAUSTED_WALK_SPEAR : ExhaustedMotions.EXHAUSTED_IDLE_SPEAR;
      }
      if (stack.m_41720_() instanceof UchigatanaItem) {
         return style == CapabilityItem.Styles.SHEATH
               ? (walking ? ExhaustedMotions.EXHAUSTED_WALK_SHEATH : ExhaustedMotions.EXHAUSTED_IDLE_SHEATH)
               : (walking ? ExhaustedMotions.EXHAUSTED_WALK_UCHIGATANA : ExhaustedMotions.EXHAUSTED_IDLE);
      }
      return walking ? ExhaustedMotions.EXHAUSTED_WALK : ExhaustedMotions.EXHAUSTED_IDLE;
   }
}
