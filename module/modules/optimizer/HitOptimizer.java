package dlindustries.vigillant.system.module.modules.optimizer;

import dlindustries.vigillant.system.event.events.AttackListener;
import dlindustries.vigillant.system.event.events.TickListener;
import dlindustries.vigillant.system.module.Category;
import dlindustries.vigillant.system.module.Module;
import dlindustries.vigillant.system.module.setting.BooleanSetting;
import dlindustries.vigillant.system.module.setting.NumberSetting;
import dlindustries.vigillant.system.module.setting.Setting;
import dlindustries.vigillant.system.utils.EncryptedString;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ElytraItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.item.MaceItem;
import net.minecraft.util.hit.HitResult.Type;

public final class HitOptimizer extends Module implements AttackListener, TickListener {
   private final BooleanSetting requireSword = new BooleanSetting(EncryptedString.of("Require Sword"), true)
      .setDescription(EncryptedString.of("Only switch if sword is available"));
   private final BooleanSetting switchBack = new BooleanSetting(EncryptedString.of("Switch Back"), true)
      .setDescription(EncryptedString.of("Switch back to original slot after attack"));
   private final NumberSetting switchDelay = new NumberSetting(EncryptedString.of("Switch Delay"), 0.0, 5.0, 1.0, 1.0)
      .setDescription(EncryptedString.of("Delay after attacking before switching back"));
   private boolean shouldSwitchBack;
   private int originalSlot = -1;
   private int switchTimer;

   public HitOptimizer() {
      super(
         EncryptedString.of("Hit Optimizer"),
         EncryptedString.of("Automatically switches to sword for attacks / make sure they take KB"),
         -1,
         Category.optimizer
      );
      this.addSettings(new Setting[]{this.requireSword, this.switchBack, this.switchDelay});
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
            Item currentItem = currentStack.getItem();
            if (!this.isWeapon(currentItem)) {
               if (this.shouldSwitchBack) {
                  this.switchTimer = 0;
               } else {
                  if (this.requireSword.getValue()) {
                     int swordSlot = this.findSwordSlot();
                     if (swordSlot == -1) {
                        return;
                     }

                     if (this.switchBack.getValue() && this.originalSlot == -1) {
                        this.originalSlot = this.mc.player.getInventory().selectedSlot;
                     }

                     this.mc.player.getInventory().selectedSlot = swordSlot;
                     if (this.switchBack.getValue()) {
                        this.shouldSwitchBack = true;
                        this.switchTimer = 0;
                     }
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

   private boolean isWeapon(Item item) {
      return item instanceof SwordItem
         || item instanceof AxeItem
         || item instanceof MaceItem
         || item instanceof ElytraItem
         || item instanceof ArmorItem && ((ArmorItem)item).getSlotType() == EquipmentSlot.field_6174;
   }

   private int findSwordSlot() {
      for (int slot = 0; slot < 9; slot++) {
         ItemStack stack = this.mc.player.getInventory().getStack(slot);
         if (stack.getItem() instanceof SwordItem) {
            return slot;
         }
      }

      return -1;
   }
}
