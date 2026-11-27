package com.epicfightxparaglider.compat.mixin;

import com.epicfightxparaglider.compat.DepletedActionHandler;
import com.epicfightxparaglider.compat.ParagliderStamina;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.entity.eventlistener.SkillCastEvent;

/**
 * Blocks <b>every</b> Epic Fight skill while the stamina bar is empty.
 * <p>
 * This is the gap the Forge events cannot cover: basic attacks, dodge rolls, guard, charged
 * attacks and weapon innate skills are all cast through {@code SkillContainer}, never through
 * {@code AttackEntityEvent} or {@code PlayerInteractEvent}. Gating {@code canUse} stops the cast
 * on the server; the client still sends the request so the server can answer with the stagger
 * animation and the regeneration pause.
 */
@Mixin(value = SkillContainer.class, remap = false)
public abstract class SkillGateMixin {
   @Inject(method = "canUse", at = @At("HEAD"), cancellable = true, remap = false)
   private void compat$gateDepletedSkills(PlayerPatch<?> executor, SkillCastEvent event, CallbackInfoReturnable<Boolean> cir) {
      if (executor == null) {
         return;
      }
      if (!(executor.getOriginal() instanceof Player)) {
         return;
      }
      Player player = (Player)executor.getOriginal();
      if (!ParagliderStamina.isLocked(player)) {
         return;
      }
      // Only the server refuses. If the client refused too it would swallow the cast request, the
      // server would never learn about the attempt and therefore could neither play the stagger for
      // the other players nor stop the stamina regeneration. Letting the request through costs one
      // small packet per attempt and keeps the server in charge of the whole reaction.
      if (executor.isLogicalClient()) {
         return;
      }
      cir.setReturnValue(false);
      DepletedActionHandler.refuseSkill(player);
   }
}
