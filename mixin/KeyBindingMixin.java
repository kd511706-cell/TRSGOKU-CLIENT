package dlindustries.vigillant.system.mixin;

import dlindustries.vigillant.system.system;
import dlindustries.vigillant.system.imixin.IKeyBinding;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.InputUtil.Key;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({KeyBinding.class})
public abstract class KeyBindingMixin implements IKeyBinding {
   @Shadow
   private Key boundKey;

   public KeyBindingMixin() {
   }

   @Override
   public boolean isActuallyPressed() {
      long handle = system.mc.getWindow().getHandle();
      int code = this.boundKey.getCode();
      return InputUtil.isKeyPressed(handle, code);
   }

   @Override
   public void resetPressed() {
      this.setPressed(this.isActuallyPressed());
   }

   @Shadow
   public abstract void setPressed(boolean var1);
}
