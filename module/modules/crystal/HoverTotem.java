package dlindustries.vigillant.system.module.modules.crystal;

import dlindustries.vigillant.system.event.events.TickListener;
import dlindustries.vigillant.system.mixin.HandledScreenMixin;
import dlindustries.vigillant.system.module.Category;
import dlindustries.vigillant.system.module.Module;
import dlindustries.vigillant.system.module.setting.BooleanSetting;
import dlindustries.vigillant.system.module.setting.NumberSetting;
import dlindustries.vigillant.system.module.setting.Setting;
import dlindustries.vigillant.system.utils.EncryptedString;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.Items;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;

public final class HoverTotem extends Module implements TickListener {
   private final NumberSetting delay = new NumberSetting(EncryptedString.of("Delay"), 0.0, 20.0, 1.0, 1.0);
   private final BooleanSetting hotbar = new BooleanSetting(EncryptedString.of("Hotbar"), true)
      .setDescription(EncryptedString.of("Puts a totem in your hotbar as well"));
   private final NumberSetting slot = new NumberSetting(EncryptedString.of("Totem Slot"), 1.0, 9.0, 9.0, 1.0)
      .setDescription(EncryptedString.of("Your preferred hotbar slot for totems"));
   private final BooleanSetting dynamicDelay = new BooleanSetting(EncryptedString.of("Dynamic Delay"), true)
      .setDescription(EncryptedString.of("Adds further random timing variations to avoid detection"));
   private int clock;
   private boolean safeMode;

   public HoverTotem() {
      super(
         EncryptedString.of("Autototem - legit"),
         EncryptedString.of("Equips totems when hovered - optimized and perfected with DhandMod module and predict double hand"),
         -1,
         Category.CRYSTAL
      );
      this.addSettings(new Setting[]{this.delay, this.hotbar, this.slot, this.dynamicDelay});
   }

   @Override
   public void onEnable() {
      this.eventManager.add(TickListener.class, this);
      this.clock = 0;
      this.safeMode = false;
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.eventManager.remove(TickListener.class, this);
      super.onDisable();
   }

   @Override
   public void onTick() {
      if (!(this.mc.currentScreen instanceof InventoryScreen inv)) {
         this.clock = this.delay.getValueInt();
         this.safeMode = false;
      } else {
         boolean var6 = this.mc.player.getOffHandStack().isOf(Items.field_8288);
         int hotbarSlotIndex = this.slot.getValueInt() - 1;
         boolean hotbarTotem = this.mc.player.getInventory().getStack(hotbarSlotIndex).isOf(Items.field_8288);
         this.safeMode = var6 && hotbarTotem;
         Slot hoveredSlot = ((HandledScreenMixin)inv).getFocusedSlot();
         if (hoveredSlot != null && hoveredSlot.getIndex() <= 35) {
            if (hoveredSlot.getStack().getItem() == Items.field_8288) {
               if (this.clock > 0) {
                  this.clock--;
                  return;
               }

               this.executeTotemSwap(inv, hoveredSlot);
               this.clock = this.getDynamicDelay();
            }
         }
      }
   }

   private int getDynamicDelay() {
      int base = this.delay.getValueInt();
      if (this.safeMode) {
         base++;
      }

      return this.dynamicDelay.getValue() ? Math.max(0, base + ThreadLocalRandom.current().nextInt(-2, 3)) : Math.max(0, base);
   }

   private void performSwap(InventoryScreen inv, int from, int to) {
      this.mc.interactionManager.clickSlot(((PlayerScreenHandler)inv.getScreenHandler()).syncId, from, to, SlotActionType.SWAP, this.mc.player);
   }

   private void executeTotemSwap(InventoryScreen inv, Slot hoveredSlot) {
      int hotbarSlot = this.slot.getValueInt() - 1;
      if (!this.mc.player.getOffHandStack().isOf(Items.field_8288)) {
         this.performSwap(inv, hoveredSlot.getIndex(), 40);
      } else if (this.hotbar.getValue() && this.mc.player.getInventory().getStack(hotbarSlot).getItem() != Items.field_8288) {
         this.performSwap(inv, hoveredSlot.getIndex(), hotbarSlot);
      }
   }
}
