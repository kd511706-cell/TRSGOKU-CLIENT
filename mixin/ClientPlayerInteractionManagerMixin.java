package dlindustries.vigillant.system.mixin;

import dlindustries.vigillant.system.system;
import dlindustries.vigillant.system.module.modules.optimizer.NoBreakDelay;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({ClientPlayerInteractionManager.class})
public class ClientPlayerInteractionManagerMixin {
   @Shadow
   private int blockBreakingCooldown;

   public ClientPlayerInteractionManagerMixin() {
   }

   @Redirect(
      method = {"updateBlockBreakingProgress"},
      at = @At(
         value = "FIELD",
         target = "Lnet/minecraft/client/network/ClientPlayerInteractionManager;blockBreakingCooldown:I",
         opcode = 180,
         ordinal = 0
      )
   )
   public int updateBlockBreakingProgress(ClientPlayerInteractionManager clientPlayerInteractionManager) {
      int cooldown = this.blockBreakingCooldown;
      return system.INSTANCE.getModuleManager().getModule(NoBreakDelay.class).isEnabled() ? 0 : cooldown;
   }
}
