package dlindustries.vigillant.system.module.modules.mace;

import dlindustries.vigillant.system.event.events.AttackListener;
import dlindustries.vigillant.system.event.events.TickListener;
import dlindustries.vigillant.system.module.Category;
import dlindustries.vigillant.system.module.Module;
import dlindustries.vigillant.system.module.setting.BooleanSetting;
import dlindustries.vigillant.system.module.setting.NumberSetting;
import dlindustries.vigillant.system.module.setting.Setting;
import dlindustries.vigillant.system.utils.EncryptedString;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult.Type;

public final class BreachSwap extends Module implements AttackListener, TickListener {
   private final BooleanSetting switchBack = new BooleanSetting(EncryptedString.of("Switch Back"), true)
      .setDescription(EncryptedString.of("Switch back to sword after attack"));
   private final NumberSetting switchDelay = new NumberSetting(EncryptedString.of("Switch Delay"), 0.0, 5.0, 1.0, 1.0)
      .setDescription(EncryptedString.of("Delay after attacking before switching back"));
   private final NumberSetting breachSlot = new NumberSetting(EncryptedString.of("Breach Slot"), 1.0, 9.0, 8.0, 1.0)
      .setDescription(EncryptedString.of("Slot 1-9 for where you put your breach mace"));
   private boolean shouldSwitchBack;
   private int originalSlot = -1;
   private int switchTimer;

   public BreachSwap() {
      super(EncryptedString.of("Breach Swap"), EncryptedString.of("Swaps to selected breach mace slot when attacking with sword"), -1, Category.mace);
      this.addSettings(new Setting[]{this.switchBack, this.switchDelay, this.breachSlot});
   }

   @Override
   public void onEnable() {
      this.eventManager.add(AttackListener.class, this);
      this.eventManager.add(TickListener.class, this);
      this.resetState();
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.eventManager.remove(AttackListener.class, this);
      this.eventManager.remove(TickListener.class, this);
      if (this.shouldSwitchBack && this.originalSlot != -1) {
         this.mc.player.getInventory().selectedSlot = this.originalSlot;
      }

      super.onDisable();
   }

   @Override
   public void onAttack(AttackListener.AttackEvent event) {
      if (this.mc.crosshairTarget != null && this.mc.crosshairTarget.getType() == Type.field_1331) {
         Entity target = ((EntityHitResult)this.mc.crosshairTarget).getEntity();
         if (target != null) {
            ItemStack currentStack = this.mc.player.getMainHandStack();
            if (currentStack.getItem() instanceof SwordItem) {
               if (this.shouldSwitchBack) {
                  this.switchTimer = 0;
               } else {
                  int slotIndex = this.breachSlot.getValueInt() - 1;
                  if (this.switchBack.getValue() && this.originalSlot == -1) {
                     this.originalSlot = this.mc.player.getInventory().selectedSlot;
                  }

                  this.mc.player.getInventory().selectedSlot = slotIndex;
                  if (this.switchBack.getValue()) {
                     this.shouldSwitchBack = true;
                     this.switchTimer = 0;
                  }
               }
            }
         }
      }
   }

   @Override
   public void onTick() {
      if (this.shouldSwitchBack && this.originalSlot != -1) {
         if (this.switchTimer < this.switchDelay.getValueInt()) {
            this.switchTimer++;
         } else {
            this.mc.player.getInventory().selectedSlot = this.originalSlot;
            this.resetState();
         }
      }
   }

   private void resetState() {
      this.shouldSwitchBack = false;
      this.originalSlot = -1;
      this.switchTimer = 0;
   }
}
