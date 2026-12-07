package dlindustries.vigillant.system.mixin;

import dlindustries.vigillant.system.system;
import dlindustries.vigillant.system.module.modules.crystal.DhandMod;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({MinecraftClient.class})
public class InventorySwitchMixin {
   public InventorySwitchMixin() {
   }

   @Inject(
      method = {"handleInputEvents"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onInventoryKeyPress(CallbackInfo ci) {
      MinecraftClient client = MinecraftClient.getInstance();
      KeyBinding inventoryKey = client.options.inventoryKey;
      if (inventoryKey.wasPressed() && client.currentScreen == null) {
         DhandMod module = system.INSTANCE.getModuleManager().getModule(DhandMod.class);
         if (module != null && module.isEnabled()) {
            DhandMod.handleInventoryKey();
            inventoryKey.setPressed(false);
            ci.cancel();
         } else {
            client.setScreen(new InventoryScreen(client.player));
         }
      }
   }
}
