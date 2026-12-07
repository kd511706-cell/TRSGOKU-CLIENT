package dlindustries.vigillant.system.module.modules.mace;

import dlindustries.vigillant.system.event.events.TickListener;
import dlindustries.vigillant.system.module.Category;
import dlindustries.vigillant.system.module.Module;
import dlindustries.vigillant.system.module.setting.KeybindSetting;
import dlindustries.vigillant.system.module.setting.NumberSetting;
import dlindustries.vigillant.system.module.setting.Setting;
import dlindustries.vigillant.system.utils.EncryptedString;
import dlindustries.vigillant.system.utils.KeyUtils;
import net.minecraft.util.Hand;

public class FireworkMacro extends Module implements TickListener {
   private final KeybindSetting activateKey = new KeybindSetting(EncryptedString.of("Activate Key"), 32, false);
   private final NumberSetting switchDelay = new NumberSetting(EncryptedString.of("Switch Delay"), 0.0, 20.0, 1.0, 1.0);
   private final NumberSetting fireworkSlot = new NumberSetting(EncryptedString.of("Firework Slot"), 1.0, 9.0, 3.0, 1.0)
      .setDescription(EncryptedString.of("Slot 1-9 for fireworks"));
   private final NumberSetting restoreSlot = new NumberSetting(EncryptedString.of("Restore Slot"), 1.0, 9.0, 1.0, 1.0)
      .setDescription(EncryptedString.of("Slot 1-9 to restore"));
   private boolean active;
   private boolean hasSwitched;
   private boolean hasUsed;
   private boolean hasSwitchedBack;
   private int switchClock;
   private int useClock;
   private int switchBackClock;
   private boolean wasKeyPressed;

   public FireworkMacro() {
      super(EncryptedString.of("Firework Macro"), EncryptedString.of("Press a key while flying to use fireworks"), -1, Category.mace);
      this.addSettings(new Setting[]{this.activateKey, this.switchDelay, this.fireworkSlot, this.restoreSlot});
   }

   @Override
   public void onEnable() {
      this.eventManager.add(TickListener.class, this);
      this.reset();
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.eventManager.remove(TickListener.class, this);
      this.reset();
      super.onDisable();
   }

   @Override
   public void onTick() {
      if (this.mc.currentScreen == null) {
         this.handleKeyDetection();
         this.handleFlightMonitoring();
         this.handleFireworkSequence();
      }
   }

   private void handleKeyDetection() {
      boolean keyPressed = KeyUtils.isKeyPressed(this.activateKey.getKey());
      if (keyPressed && !this.wasKeyPressed && this.mc.player != null && this.mc.player.isFallFlying() && !this.active) {
         this.active = true;
      }

      this.wasKeyPressed = keyPressed;
   }

   private void handleFlightMonitoring() {
      if (this.mc.player != null) {
         if (this.active && !this.mc.player.isFallFlying()) {
            this.reset();
         }
      }
   }

   private void handleFireworkSequence() {
      if (this.active && this.mc.player != null) {
         if (!this.hasSwitched) {
            if (this.switchClock < this.switchDelay.getValueInt()) {
               this.switchClock++;
               return;
            }

            this.mc.player.getInventory().selectedSlot = this.fireworkSlot.getValueInt() - 1;
            this.hasSwitched = true;
            this.switchClock = 0;
         } else if (!this.hasUsed) {
            if (this.useClock < 1) {
               this.useClock++;
               return;
            }

            this.mc.interactionManager.interactItem(this.mc.player, Hand.field_5808);
            this.hasUsed = true;
            this.useClock = 0;
         } else if (!this.hasSwitchedBack) {
            if (this.switchBackClock < this.switchDelay.getValueInt()) {
               this.switchBackClock++;
               return;
            }

            this.mc.player.getInventory().selectedSlot = this.restoreSlot.getValueInt() - 1;
            this.hasSwitchedBack = true;
            this.reset();
         }
      }
   }

   private void reset() {
      this.active = false;
      this.hasSwitched = false;
      this.hasUsed = false;
      this.hasSwitchedBack = false;
      this.switchClock = 0;
      this.useClock = 0;
      this.switchBackClock = 0;
   }
}
