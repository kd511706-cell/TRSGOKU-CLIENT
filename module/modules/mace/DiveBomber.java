package dlindustries.vigillant.system.module.modules.mace;

import dlindustries.vigillant.system.event.events.AttackListener;
import dlindustries.vigillant.system.event.events.TickListener;
import dlindustries.vigillant.system.module.Category;
import dlindustries.vigillant.system.module.Module;
import dlindustries.vigillant.system.module.setting.NumberSetting;
import dlindustries.vigillant.system.module.setting.Setting;
import dlindustries.vigillant.system.utils.EncryptedString;
import net.minecraft.util.Hand;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class DiveBomber extends Module implements TickListener, AttackListener {
   private final NumberSetting switchDelay = new NumberSetting(EncryptedString.of("Switch Delay"), 0.0, 20.0, 1.0, 1.0);
   private final NumberSetting chestplateSlot = new NumberSetting(EncryptedString.of("Chestplate Slot"), 1.0, 9.0, 2.0, 1.0)
      .setDescription(EncryptedString.of("Slot 1-9 for chestplate"));
   private final NumberSetting maceSlot = new NumberSetting(EncryptedString.of("Mace Slot"), 1.0, 9.0, 1.0, 1.0)
      .setDescription(EncryptedString.of("Slot 1-9 for mace"));
   private DiveBomber.EquipState equipState = DiveBomber.EquipState.IDLE;
   private int equipTimer = 0;
   private boolean isElytraEquipped = false;
   private long groundTime = 0L;

   public DiveBomber() {
      super(
         EncryptedString.of("DiveBomber"),
         EncryptedString.of("Auto chestplate swap when you left click while flying to deal alot more damage with mace"),
         -1,
         Category.mace
      );
      this.addSettings(new Setting[]{this.switchDelay, this.chestplateSlot, this.maceSlot});
   }

   @Override
   public void onEnable() {
      this.eventManager.add(TickListener.class, this);
      this.eventManager.add(AttackListener.class, this);
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.eventManager.remove(TickListener.class, this);
      this.eventManager.remove(AttackListener.class, this);
      this.resetState();
      super.onDisable();
   }

   @Override
   public void onTick() {
      if (this.mc.currentScreen == null) {
         if (this.mc.player != null) {
            ItemStack chestItem = this.mc.player.getEquippedStack(EquipmentSlot.field_6174);
            this.isElytraEquipped = chestItem.getItem() == Items.field_8833;
            if (this.equipState != DiveBomber.EquipState.IDLE && ++this.equipTimer >= this.switchDelay.getValueInt()) {
               this.equipTimer = 0;
               this.processEquipState();
            }

            if (!this.mc.player.isOnGround() || this.mc.player.isFallFlying() || !this.isElytraEquipped) {
               this.groundTime = 0L;
            } else if (this.groundTime == 0L) {
               this.groundTime = System.currentTimeMillis();
            } else if (System.currentTimeMillis() - this.groundTime > 1000L) {
               this.startEquipProcess();
               this.groundTime = 0L;
            }
         }
      }
   }

   @Override
   public void onAttack(AttackListener.AttackEvent event) {
      if (this.mc.currentScreen == null) {
         if (this.mc.player != null && this.isElytraEquipped) {
            this.startEquipProcess();
         }
      }
   }

   private void startEquipProcess() {
      if (this.equipState == DiveBomber.EquipState.IDLE) {
         this.equipState = DiveBomber.EquipState.SWITCHING_TO_CHESTPLATE;
         this.processEquipState();
      }
   }

   private void processEquipState() {
      if (this.mc.currentScreen != null) {
         this.resetState();
      } else {
         PlayerEntity player = this.mc.player;
         if (player == null) {
            this.resetState();
         } else {
            switch (this.equipState) {
               case SWITCHING_TO_CHESTPLATE:
                  player.getInventory().selectedSlot = this.chestplateSlot.getValueInt() - 1;
                  this.equipState = DiveBomber.EquipState.EQUIPPING;
                  break;
               case EQUIPPING:
                  this.mc.interactionManager.interactItem(player, Hand.field_5808);
                  this.equipState = DiveBomber.EquipState.SWITCHING_BACK;
                  break;
               case SWITCHING_BACK:
                  player.getInventory().selectedSlot = this.maceSlot.getValueInt() - 1;
                  this.resetState();
            }
         }
      }
   }

   private void resetState() {
      this.equipState = DiveBomber.EquipState.IDLE;
      this.equipTimer = 0;
   }

   private static enum EquipState {
      IDLE,
      SWITCHING_TO_CHESTPLATE,
      EQUIPPING,
      SWITCHING_BACK;

      private EquipState() {
      }
   }
}
