package dlindustries.vigillant.system.mixin;

import dlindustries.vigillant.system.system;
import dlindustries.vigillant.system.module.modules.render.NoBounce;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ItemStack.class})
public class ItemStackMixin {
   public ItemStackMixin() {
   }

   @Inject(
      method = {"getBobbingAnimationTime"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void removeBounceAnimation(CallbackInfoReturnable<Integer> cir) {
      if (system.mc.player != null) {
         NoBounce noBounce = system.INSTANCE.getModuleManager().getModule(NoBounce.class);
         if (system.INSTANCE != null && system.mc.player != null && noBounce.isEnabled()) {
            ItemStack mainHandStack = system.mc.player.getMainHandStack();
            if (mainHandStack.isOf(Items.field_8301)) {
               cir.setReturnValue(0);
            }
         }
      }
   }
}
