package dlindustries.vigillant.system.module.modules.sword;

import dlindustries.vigillant.system.event.events.HudListener;
import dlindustries.vigillant.system.event.events.PacketSendListener;
import dlindustries.vigillant.system.module.Category;
import dlindustries.vigillant.system.module.Module;
import dlindustries.vigillant.system.module.setting.BooleanSetting;
import dlindustries.vigillant.system.module.setting.MinMaxSetting;
import dlindustries.vigillant.system.module.setting.Setting;
import dlindustries.vigillant.system.utils.EncryptedString;
import dlindustries.vigillant.system.utils.TimerUtils;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.Handler;
import org.lwjgl.glfw.GLFW;

public final class AutoWTap extends Module implements PacketSendListener, HudListener {
   private final MinMaxSetting delay = new MinMaxSetting(EncryptedString.of("Delay"), 0.0, 1000.0, 1.0, 230.0, 270.0);
   private final BooleanSetting inAir = new BooleanSetting(EncryptedString.of("In Air"), false)
      .setDescription(EncryptedString.of("Whether it should W tap in air"));
   private final TimerUtils sprintTimer = new TimerUtils();
   private final TimerUtils tapTimer = new TimerUtils();
   private boolean holdingForward;
   private boolean sprinting;
   private int currentDelay;
   private boolean jumpedWhileHitting;

   public AutoWTap() {
      super(EncryptedString.of("Auto WTap"), EncryptedString.of("Automatically W Taps for you so the opponent takes more knockback"), -1, Category.sword);
      this.addSettings(new Setting[]{this.delay, this.inAir});
   }

   @Override
   public void onEnable() {
      this.eventManager.add(PacketSendListener.class, this);
      this.eventManager.add(HudListener.class, this);
      this.currentDelay = this.delay.getRandomValueInt();
      this.jumpedWhileHitting = false;
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.eventManager.remove(PacketSendListener.class, this);
      this.eventManager.remove(HudListener.class, this);
      super.onDisable();
   }

   @Override
   public void onRenderHud(HudListener.HudEvent event) {
      if (GLFW.glfwGetKey(this.mc.getWindow().getHandle(), 87) != 1) {
         this.sprinting = false;
         this.holdingForward = false;
      } else if (this.inAir.getValue() || this.mc.player.isOnGround()) {
         if (this.mc.player.isOnGround()) {
            this.jumpedWhileHitting = false;
         }

         if (GLFW.glfwGetKey(this.mc.getWindow().getHandle(), 32) != 1 || this.inAir.getValue() || !this.holdingForward && !this.sprinting) {
            if (this.holdingForward && this.tapTimer.delay(1.0F)) {
               this.mc.options.forwardKey.setPressed(false);
               this.sprintTimer.reset();
               this.sprinting = true;
               this.holdingForward = false;
            }

            if (this.sprinting && this.sprintTimer.delay(this.currentDelay)) {
               this.mc.options.forwardKey.setPressed(true);
               this.sprinting = false;
               this.currentDelay = this.delay.getRandomValueInt();
            }
         } else {
            this.mc.options.forwardKey.setPressed(true);
            this.holdingForward = false;
            this.sprinting = false;
         }
      }
   }

   @Override
   public void onPacketSend(PacketSendListener.PacketSendEvent event) {
      if (event.packet instanceof PlayerInteractEntityC2SPacket packet) {
         packet.handle(new Handler() {
            public void interact(Hand hand) {
            }

            public void interactAt(Hand hand, Vec3d pos) {
            }

            public void attack() {
               if (GLFW.glfwGetKey(AutoWTap.this.mc.getWindow().getHandle(), 32) == 1 && !AutoWTap.this.inAir.getValue()) {
                  AutoWTap.this.jumpedWhileHitting = true;
               }

               if (AutoWTap.this.inAir.getValue() || AutoWTap.this.mc.player.isOnGround()) {
                  if (!AutoWTap.this.jumpedWhileHitting && AutoWTap.this.mc.options.forwardKey.isPressed() && AutoWTap.this.mc.player.isSprinting()) {
                     AutoWTap.this.sprintTimer.reset();
                     AutoWTap.this.holdingForward = true;
                  }
               }
            }
         });
      }
   }
}
