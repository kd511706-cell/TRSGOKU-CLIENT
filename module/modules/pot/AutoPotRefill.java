package dlindustries.vigillant.system.module.modules.pot;

import dlindustries.vigillant.system.event.events.TickListener;
import dlindustries.vigillant.system.mixin.HandledScreenMixin;
import dlindustries.vigillant.system.module.Category;
import dlindustries.vigillant.system.module.Module;
import dlindustries.vigillant.system.module.setting.MinMaxSetting;
import dlindustries.vigillant.system.module.setting.ModeSetting;
import dlindustries.vigillant.system.module.setting.NumberSetting;
import dlindustries.vigillant.system.module.setting.Setting;
import dlindustries.vigillant.system.utils.EncryptedString;
import dlindustries.vigillant.system.utils.InventoryUtils;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;

public final class AutoPotRefill extends Module implements TickListener {
   private final ModeSetting<AutoPotRefill.Mode> mode = new ModeSetting<>(EncryptedString.of("Mode"), AutoPotRefill.Mode.Auto, AutoPotRefill.Mode.class);
   private final NumberSetting delay = new NumberSetting(EncryptedString.of("Delay"), 0.0, 10.0, 0.0, 1.0);
   private final MinMaxSetting potSlots = new MinMaxSetting(EncryptedString.of("Pot Slots"), 1.0, 9.0, 1.0, 1.0, 9.0);
   private int clock;

   public AutoPotRefill() {
      super(EncryptedString.of("Auto Pot Refill"), EncryptedString.of("Refills your hotbar with potions"), -1, Category.pot);
      this.addSettings(new Setting[]{this.mode, this.delay, this.potSlots});
   }

   @Override
   public void onEnable() {
      this.eventManager.add(TickListener.class, this);
      this.clock = 0;
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.eventManager.remove(TickListener.class, this);
      super.onDisable();
   }

   @Override
   public void onTick() {
      if (this.mc.currentScreen instanceof InventoryScreen inventoryScreen) {
         if (this.mode.isMode(AutoPotRefill.Mode.Hover)) {
            Slot focusedSlot = ((HandledScreenMixin)inventoryScreen).getFocusedSlot();
            if (focusedSlot == null) {
               return;
            }

            if (InventoryUtils.isThatSplash((StatusEffect)StatusEffects.field_5915.comp_349(), 1, 1, focusedSlot.getStack())) {
               if (this.clock < this.delay.getValueInt()) {
                  this.clock++;
                  return;
               }

               int minSlot = this.potSlots.getMinInt() - 1;
               int maxSlot = this.potSlots.getMaxInt() - 1;

               for (int i = minSlot; i <= maxSlot; i++) {
                  PlayerInventory inventory = this.mc.player.getInventory();
                  if (inventory.getStack(i).isEmpty()) {
                     this.mc
                        .interactionManager
                        .clickSlot(
                           ((PlayerScreenHandler)inventoryScreen.getScreenHandler()).syncId, focusedSlot.getIndex(), i, SlotActionType.SWAP, this.mc.player
                        );
                     break;
                  }
               }

               this.clock = 0;
            }
         }

         if (this.mode.isMode(AutoPotRefill.Mode.Auto)) {
            int slot = InventoryUtils.findPot((StatusEffect)StatusEffects.field_5915.comp_349(), 1, 1);
            if (slot != -1) {
               if (this.clock < this.delay.getValueInt()) {
                  this.clock++;
                  return;
               }

               int minSlot = this.potSlots.getMinInt() - 1;
               int maxSlot = this.potSlots.getMaxInt() - 1;

               for (int ix = minSlot; ix <= maxSlot; ix++) {
                  PlayerInventory inventory = this.mc.player.getInventory();
                  if (inventory.getStack(ix).isEmpty()) {
                     this.mc
                        .interactionManager
                        .clickSlot(((PlayerScreenHandler)inventoryScreen.getScreenHandler()).syncId, slot, ix, SlotActionType.SWAP, this.mc.player);
                     break;
                  }
               }

               this.clock = 0;
            }
         }
      }
   }

   public static enum Mode {
      Auto,
      Hover;

      private Mode() {
      }
   }
}
