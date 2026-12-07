package dlindustries.vigillant.system.module.modules.optimizer;

import dlindustries.vigillant.system.event.events.TickListener;
import dlindustries.vigillant.system.module.Category;
import dlindustries.vigillant.system.module.Module;
import dlindustries.vigillant.system.utils.EncryptedString;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.fluid.FluidState;
import org.lwjgl.glfw.GLFW;

public final class JumpOptimizer extends Module implements TickListener {
   private boolean wasJumping = false;

   public JumpOptimizer() {
      super(EncryptedString.of("No Jump Delay"), EncryptedString.of("Lets you jump faster."), -1, Category.optimizer);
   }

   @Override
   public void onEnable() {
      this.eventManager.add(TickListener.class, this);
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.eventManager.remove(TickListener.class, this);
      super.onDisable();
   }

   @Override
   public void onTick() {
      if (this.mc.currentScreen == null && this.mc.player != null) {
         FluidState fluidState = this.mc.player.getWorld().getFluidState(this.mc.player.getBlockPos());
         if (fluidState.isIn(FluidTags.field_15517) || fluidState.isIn(FluidTags.field_15518)) {
            this.wasJumping = false;
         } else if (!this.mc.player.isOnGround()) {
            this.wasJumping = false;
         } else {
            boolean jumping = GLFW.glfwGetKey(this.mc.getWindow().getHandle(), 32) == 1;
            if (jumping && !this.wasJumping) {
               this.mc.options.jumpKey.setPressed(false);
               this.mc.player.jump();
            }

            this.wasJumping = jumping;
         }
      }
   }
}
