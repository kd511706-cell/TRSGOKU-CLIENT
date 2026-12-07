package dlindustries.vigillant.system.module.modules.optimizer;

import dlindustries.vigillant.system.event.events.TickListener;
import dlindustries.vigillant.system.module.Category;
import dlindustries.vigillant.system.module.Module;
import dlindustries.vigillant.system.module.setting.BooleanSetting;
import dlindustries.vigillant.system.module.setting.Setting;
import dlindustries.vigillant.system.utils.EncryptedString;
import net.minecraft.item.Items;

public final class Sprint extends Module implements TickListener {
   private final BooleanSetting noSprintOnAnchor = new BooleanSetting(EncryptedString.of("No Sprint on Anchor"), false);
   private final BooleanSetting noSprintOnObsidian = new BooleanSetting(EncryptedString.of("No Sprint on Obsidian"), false);

   public Sprint() {
      super(
         EncryptedString.of("Sprint Optimizer"), EncryptedString.of("optimization for d-taps/sprinting ect - bypasses all anticheats."), -1, Category.optimizer
      );
      this.addSettings(new Setting[]{this.noSprintOnAnchor, this.noSprintOnObsidian});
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
      assert this.mc.player != null;

      boolean shouldSprint = true;
      if (this.noSprintOnObsidian.getValue() && this.mc.player.getMainHandStack().isOf(Items.OBSIDIAN)) {
         shouldSprint = false;
      }

      if (this.noSprintOnAnchor.getValue() && this.mc.player.getMainHandStack().isOf(Items.RESPAWN_ANCHOR)) {
         shouldSprint = false;
      }

      if (shouldSprint) {
         this.mc.player.setSprinting(this.mc.player.input.pressingForward);
      } else {
         this.mc.player.setSprinting(false);
      }
   }
}
