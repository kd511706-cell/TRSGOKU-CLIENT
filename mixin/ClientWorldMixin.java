package dlindustries.vigillant.system.mixin;

import dlindustries.vigillant.system.system;
import dlindustries.vigillant.system.module.modules.render.RenderBarrier;
import net.minecraft.item.Items;
import net.minecraft.world.GameMode;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ClientWorld.class})
public class ClientWorldMixin {
   @Shadow
   @Final
   private MinecraftClient client;

   public ClientWorldMixin() {
   }

   @Inject(
      at = {@At("HEAD")},
      method = {"getBlockParticle()Lnet/minecraft/block/Block;"},
      cancellable = true
   )
   private void onGetBlockParticle(CallbackInfoReturnable<Block> cir) {
      if (system.INSTANCE.getModuleManager().getModule(RenderBarrier.class).isEnabled()) {
         if (this.client.interactionManager.getCurrentGameMode() != GameMode.field_9220
            || this.client.player.getMainHandStack().getItem() != Items.LIGHT) {
            cir.setReturnValue(Blocks.field_10499);
         }
      }
   }
}
