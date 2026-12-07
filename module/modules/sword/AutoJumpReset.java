package dlindustries.vigillant.system.module.modules.sword;

import dlindustries.vigillant.system.event.events.TickListener;
import dlindustries.vigillant.system.module.Category;
import dlindustries.vigillant.system.module.Module;
import dlindustries.vigillant.system.module.setting.BooleanSetting;
import dlindustries.vigillant.system.module.setting.NumberSetting;
import dlindustries.vigillant.system.module.setting.Setting;
import dlindustries.vigillant.system.utils.EncryptedString;
import dlindustries.vigillant.system.utils.MathUtils;

public final class AutoJumpReset extends Module implements TickListener {
   private final NumberSetting chance = new NumberSetting(EncryptedString.of("Chance"), 0.0, 100.0, 100.0, 1.0);
   private final BooleanSetting onHoldJump = new BooleanSetting(EncryptedString.of("On Hold Jump key only"), false);

   public AutoJumpReset() {
      super(
         EncryptedString.of("Jump Reset"), EncryptedString.of("Sword pvp technique to take less knockback - Do not enable for Crystal pvp"), -1, Category.sword
      );
      this.addSettings(new Setting[]{this.chance, this.onHoldJump});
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
      if (!this.onHoldJump.getValue() || this.mc.options.jumpKey.isPressed()) {
         if (MathUtils.randomInt(1, 100) <= this.chance.getValueInt()) {
            if (this.mc.currentScreen != null) {
               return;
            }

            if (this.mc.player.isUsingItem()) {
               return;
            }

            if (this.mc.player.hurtTime == 0) {
               return;
            }

            if (this.mc.player.hurtTime == this.mc.player.maxHurtTime) {
               return;
            }

            if (!this.mc.player.isOnGround()) {
               return;
            }

            if (this.mc.player.hurtTime == 9 && MathUtils.randomInt(1, 100) <= this.chance.getValueInt()) {
               this.mc.player.jump();
            }
         }
      }
   }
}
