package dlindustries.vigillant.system.module.modules.crystal;

import dlindustries.vigillant.system.event.events.TickListener;
import dlindustries.vigillant.system.module.Category;
import dlindustries.vigillant.system.module.Module;
import dlindustries.vigillant.system.module.setting.BooleanSetting;
import dlindustries.vigillant.system.module.setting.ModeSetting;
import dlindustries.vigillant.system.module.setting.NumberSetting;
import dlindustries.vigillant.system.module.setting.Setting;
import dlindustries.vigillant.system.utils.EncryptedString;
import dlindustries.vigillant.system.utils.FakeInvScreen;
import dlindustries.vigillant.system.utils.InventoryUtils;
import dlindustries.vigillant.system.utils.TimerUtils;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;

public final class AutoInventoryTotem extends Module implements TickListener {
   private final ModeSetting<AutoInventoryTotem.Mode> mode = new ModeSetting<>(
         EncryptedString.of("Mode"), AutoInventoryTotem.Mode.Blatant, AutoInventoryTotem.Mode.class
      )
      .setDescription(EncryptedString.of("Whether to randomize the toteming pattern or no"));
   private final NumberSetting delay = new NumberSetting(EncryptedString.of("Delay"), 0.0, 20.0, 1.0, 1.0);
   private final BooleanSetting hotbar = new BooleanSetting(EncryptedString.of("Hotbar"), true)
      .setDescription(EncryptedString.of("Puts a totem in your hotbar as well, if enabled (Setting below will work if this is enabled)"));
   private final NumberSetting totemSlot = new NumberSetting(EncryptedString.of("Totem Slot"), 1.0, 9.0, 9.0, 1.0)
      .setDescription(EncryptedString.of("Your preferred totem slot"));
   private final BooleanSetting autoSwitch = new BooleanSetting(EncryptedString.of("Auto Switch"), false)
      .setDescription(EncryptedString.of("Switches to totem slot when going inside the inventory"));
   private final BooleanSetting forceTotem = new BooleanSetting(EncryptedString.of("Force Totem"), false)
      .setDescription(EncryptedString.of("Puts the totem in the slot, regardless if its space is taken up by something else"));
   private final BooleanSetting autoOpen = new BooleanSetting(EncryptedString.of("Auto Open"), false)
      .setDescription(EncryptedString.of("Automatically opens and closes the inventory for you"));
   private final NumberSetting stayOpenFor = new NumberSetting(EncryptedString.of("Stay Open For"), 0.0, 20.0, 0.0, 1.0);
   int clock = -1;
   int closeClock = -1;
   TimerUtils openTimer = new TimerUtils();
   TimerUtils closeTimer = new TimerUtils();

   public AutoInventoryTotem() {
      super(EncryptedString.of("Autototem-bannable"), EncryptedString.of("Autototem fully automated - easily detected by totemguard"), -1, Category.CRYSTAL);
      this.addSettings(new Setting[]{this.mode, this.delay, this.hotbar, this.totemSlot, this.autoSwitch, this.forceTotem, this.autoOpen, this.stayOpenFor});
   }

   @Override
   public void onEnable() {
      this.eventManager.add(TickListener.class, this);
      this.clock = -1;
      this.closeClock = -1;
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.eventManager.remove(TickListener.class, this);
      super.onDisable();
   }

   @Override
   public void onTick() {
      if (this.shouldOpenScreen() && this.autoOpen.getValue()) {
         this.mc.setScreen(new FakeInvScreen(this.mc.player));
      }

      if (!(this.mc.currentScreen instanceof InventoryScreen) && !(this.mc.currentScreen instanceof FakeInvScreen)) {
         this.clock = -1;
         this.closeClock = -1;
      } else {
         if (this.clock == -1) {
            this.clock = this.delay.getValueInt();
         }

         if (this.closeClock == -1) {
            this.closeClock = this.stayOpenFor.getValueInt();
         }

         if (this.clock > 0) {
            this.clock--;
         }

         PlayerInventory inventory = this.mc.player.getInventory();
         if (this.autoSwitch.getValue()) {
            inventory.selectedSlot = this.totemSlot.getValueInt() - 1;
         }

         if (this.clock <= 0) {
            if (((ItemStack)inventory.offHand.get(0)).getItem() != Items.field_8288) {
               int slot = this.mode.isMode(AutoInventoryTotem.Mode.Blatant) ? InventoryUtils.findTotemSlot() : InventoryUtils.findRandomTotemSlot();
               if (slot != -1) {
                  this.mc
                     .interactionManager
                     .clickSlot(((PlayerScreenHandler)((InventoryScreen)this.mc.currentScreen).getScreenHandler()).syncId, slot, 40, SlotActionType.SWAP, this.mc.player);
                  return;
               }
            }

            if (this.hotbar.getValue()) {
               ItemStack mainHand = this.mc.player.getMainHandStack();
               if (mainHand.isEmpty() || this.forceTotem.getValue() && mainHand.getItem() != Items.field_8288) {
                  int slot = this.mode.isMode(AutoInventoryTotem.Mode.Blatant) ? InventoryUtils.findTotemSlot() : InventoryUtils.findRandomTotemSlot();
                  if (slot != -1) {
                     this.mc
                        .interactionManager
                        .clickSlot(
                           ((PlayerScreenHandler)((InventoryScreen)this.mc.currentScreen).getScreenHandler()).syncId,
                           slot,
                           inventory.selectedSlot,
                           SlotActionType.SWAP,
                           this.mc.player
                        );
                     return;
                  }
               }
            }

            if (this.shouldCloseScreen() && this.autoOpen.getValue()) {
               if (this.closeClock != 0) {
                  this.closeClock--;
                  return;
               }

               this.mc.currentScreen.close();
               this.closeClock = this.stayOpenFor.getValueInt();
            }
         }
      }
   }

   public boolean shouldCloseScreen() {
      return this.hotbar.getValue()
         ? this.mc.player.getInventory().getStack(this.totemSlot.getValueInt() - 1).getItem() == Items.field_8288
            && this.mc.player.getOffHandStack().getItem() == Items.field_8288
            && this.mc.currentScreen instanceof FakeInvScreen
         : this.mc.player.getOffHandStack().getItem() == Items.field_8288 && this.mc.currentScreen instanceof FakeInvScreen;
   }

   public boolean shouldOpenScreen() {
      return this.hotbar.getValue()
         ? (
               this.mc.player.getOffHandStack().getItem() != Items.field_8288
                  || this.mc.player.getInventory().getStack(this.totemSlot.getValueInt() - 1).getItem() != Items.field_8288
            )
            && !(this.mc.currentScreen instanceof FakeInvScreen)
            && InventoryUtils.countItemExceptHotbar(item -> item == Items.field_8288) != 0
         : this.mc.player.getOffHandStack().getItem() != Items.field_8288
            && !(this.mc.currentScreen instanceof FakeInvScreen)
            && InventoryUtils.countItemExceptHotbar(item -> item == Items.field_8288) != 0;
   }

   public static enum Mode {
      Blatant,
      Random;

      private Mode() {
      }
   }
}
