package dlindustries.vigillant.system.module.modules.crystal;

import dlindustries.vigillant.system.event.events.TickListener;
import dlindustries.vigillant.system.module.Category;
import dlindustries.vigillant.system.module.Module;
import dlindustries.vigillant.system.utils.BlockUtils;
import dlindustries.vigillant.system.utils.EncryptedString;
import net.minecraft.util.Hand;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.hit.BlockHitResult;
import org.lwjgl.glfw.GLFW;

public final class DoubleAnchor extends Module implements TickListener {
   private BlockPos pos;
   private int count;

   public DoubleAnchor() {
      super(EncryptedString.of("Airplace Optimizer"), EncryptedString.of("Helps you do the air place/double anchor"), -1, Category.CRYSTAL);
   }

   @Override
   public void onEnable() {
      this.eventManager.add(TickListener.class, this);
      this.pos = null;
      this.count = 0;
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.eventManager.remove(TickListener.class, this);
      super.onDisable();
   }

   @Override
   public void onTick() {
      if (this.mc.currentScreen == null) {
         assert this.mc.player != null;

         if (this.mc.player.getMainHandStack().isOf(Items.RESPAWN_ANCHOR)) {
            assert this.mc.world != null;

            if (this.mc.crosshairTarget instanceof BlockHitResult h
               && BlockUtils.isAnchorCharged(h.getBlockPos())
               && GLFW.glfwGetMouseButton(this.mc.getWindow().getHandle(), 1) == 1) {
               if (h.getBlockPos().equals(this.pos)) {
                  if (this.count >= 1) {
                     return;
                  }
               } else {
                  this.pos = h.getBlockPos();
                  this.count = 0;
               }

               this.mc.getNetworkHandler().sendPacket(new PlayerInteractBlockC2SPacket(Hand.field_5808, h, 0));
               this.count++;
            }
         }
      }
   }
}
