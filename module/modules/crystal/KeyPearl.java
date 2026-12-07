package dlindustries.vigillant.system.module.modules.crystal;

import dlindustries.vigillant.system.event.events.TickListener;
import dlindustries.vigillant.system.module.Category;
import dlindustries.vigillant.system.module.Module;
import dlindustries.vigillant.system.module.setting.BooleanSetting;
import dlindustries.vigillant.system.module.setting.KeybindSetting;
import dlindustries.vigillant.system.module.setting.NumberSetting;
import dlindustries.vigillant.system.module.setting.Setting;
import dlindustries.vigillant.system.utils.EncryptedString;
import dlindustries.vigillant.system.utils.InventoryUtils;
import dlindustries.vigillant.system.utils.KeyUtils;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.item.Items;

public final class KeyPearl extends Module implements TickListener {
   private final KeybindSetting activateKey = new KeybindSetting(EncryptedString.of("Activate Key"), -1, false);
   private final NumberSetting delay = new NumberSetting(EncryptedString.of("Delay"), 0.0, 20.0, 1.0, 1.0);
   private final BooleanSetting switchBack = new BooleanSetting(EncryptedString.of("Switch Back"), true);
   private final NumberSetting switchslot = new NumberSetting(EncryptedString.of("Switch Slot"), 1.0, 9.0, 1.0, 1.0)
      .setDescription(EncryptedString.of("The slot it returns to after pearling (e.g., your sword slot)"));
   private final NumberSetting switchDelay = new NumberSetting(EncryptedString.of("Switch Delay"), 1.0, 20.0, 1.0, 1.0)
      .setDescription(EncryptedString.of("Delay after throwing pearl before switching back"));
   private final NumberSetting boostMultiplier = new NumberSetting(EncryptedString.of("Pearl Boost Multiplier"), 1.0, 5.0, 1.5, 0.05)
      .setDescription(EncryptedString.of("How much faster pearls travel when thrown by this module (1.0 = normal)"));
   private final BooleanSetting boostFirstTickOnly = new BooleanSetting(EncryptedString.of("Only First Tick"), false)
      .setDescription(EncryptedString.of("Boost only applies on the first tick (recommended)"));
   private boolean active;
   private boolean hasActivated;
   private int clock;
   private int previousSlot;
   private int switchClock;

   public KeyPearl() {
      super(EncryptedString.of("Pearl Optimizer"), EncryptedString.of("Optimizes and throws pearl for you"), -1, Category.CRYSTAL);
      this.addSettings(
         new Setting[]{this.activateKey, this.delay, this.switchBack, this.switchslot, this.switchDelay, this.boostMultiplier, this.boostFirstTickOnly}
      );
   }

   @Override
   public void onEnable() {
      this.eventManager.add(TickListener.class, this);
      KeyPearl.PearlBoostAccessor.INSTANCE.reset();
      this.reset();
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.eventManager.remove(TickListener.class, this);
      KeyPearl.PearlBoostAccessor.INSTANCE.reset();
      super.onDisable();
   }

   @Override
   public void onTick() {
      if (this.mc.currentScreen == null) {
         if (KeyUtils.isKeyPressed(this.activateKey.getKey())) {
            this.active = true;
         }

         if (this.active) {
            if (this.previousSlot == -1) {
               this.previousSlot = this.mc.player.getInventory().selectedSlot;
            }

            this.applyBoost();
            InventoryUtils.selectItemFromHotbar(Items.field_8634);
            if (this.clock < this.delay.getValueInt()) {
               this.clock++;
            } else {
               if (!this.hasActivated) {
                  ActionResult result = this.mc.interactionManager.interactItem(this.mc.player, Hand.field_5808);
                  if (result.isAccepted() && result.shouldSwingHand()) {
                     this.mc.player.swingHand(Hand.field_5808);
                  }

                  this.hasActivated = true;
               }

               if (this.switchBack.getValue()) {
                  this.switchBack();
               } else {
                  this.reset();
               }
            }
         }
      }
   }

   private void applyBoost() {
      KeyPearl.PearlBoostAccessor accessor = KeyPearl.PearlBoostAccessor.INSTANCE;
      accessor.enabled = true;
      accessor.multiplier = this.boostMultiplier.getValue();
      accessor.firstTickOnly = this.boostFirstTickOnly.getValue();
   }

   private void switchBack() {
      if (this.switchClock < this.switchDelay.getValueInt()) {
         this.switchClock++;
      } else {
         int slot = Math.max(1, Math.min(9, this.switchslot.getValueInt())) - 1;
         InventoryUtils.setInvSlot(slot);
         this.reset();
      }
   }

   private void reset() {
      KeyPearl.PearlBoostAccessor.INSTANCE.reset();
      this.previousSlot = -1;
      this.clock = 0;
      this.switchClock = 0;
      this.active = false;
      this.hasActivated = false;
   }

   public static final class PearlBoostAccessor {
      public static final KeyPearl.PearlBoostAccessor INSTANCE = new KeyPearl.PearlBoostAccessor();
      public boolean enabled = false;
      public double multiplier = 1.0;
      public boolean firstTickOnly = true;

      private PearlBoostAccessor() {
      }

      public void reset() {
         this.enabled = false;
         this.multiplier = 1.0;
         this.firstTickOnly = true;
      }
   }
}
