package dlindustries.vigillant.system.module.modules.pot;

import dlindustries.vigillant.system.event.events.ButtonListener;
import dlindustries.vigillant.system.event.events.TickListener;
import dlindustries.vigillant.system.module.Category;
import dlindustries.vigillant.system.module.Module;
import dlindustries.vigillant.system.module.setting.BooleanSetting;
import dlindustries.vigillant.system.module.setting.KeybindSetting;
import dlindustries.vigillant.system.module.setting.NumberSetting;
import dlindustries.vigillant.system.module.setting.Setting;
import dlindustries.vigillant.system.utils.EncryptedString;
import dlindustries.vigillant.system.utils.InventoryUtils;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Hand;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerInventory;

public final class AutoPot extends Module implements TickListener, ButtonListener {
   private final KeybindSetting activateKey = new KeybindSetting(EncryptedString.of("Activate Key"), 71, false)
      .setDescription(EncryptedString.of("Key to activate Auto Pot"));
   private final NumberSetting minHealth = new NumberSetting(EncryptedString.of("Min Health"), 0.0, 20.0, 4.0, 0.5)
      .setDescription(EncryptedString.of("Minimum health required to activate (in hearts)"));
   private final NumberSetting switchDelay = new NumberSetting(EncryptedString.of("Switch Delay"), 0.0, 10.0, 0.0, 0.1)
      .setDescription(EncryptedString.of("Delay in ticks between switching items"));
   private final NumberSetting throwDelay = new NumberSetting(EncryptedString.of("Throw Delay"), 0.0, 10.0, 0.0, 0.1)
      .setDescription(EncryptedString.of("Delay in ticks between throwing potions"));
   private final BooleanSetting lookDown = new BooleanSetting(EncryptedString.of("Look Down"), false)
      .setDescription(EncryptedString.of("Look directly down before throwing potions"));
   private final BooleanSetting switchBack = new BooleanSetting(EncryptedString.of("Switch Back"), false)
      .setDescription(EncryptedString.of("Switch back to original hotbar slot after throwing"));
   private boolean isActivated = false;
   private int potionsThrown = 0;
   private int requiredPotions = 2;
   private int currentSlot = -1;
   private int targetSlot = -1;
   private int originalSlot = -1;
   private boolean shouldLookDown = false;
   private float originalPitch = 0.0F;
   private int switchDelayCounter = 0;
   private int throwDelayCounter = 0;

   public AutoPot() {
      super(
         EncryptedString.of("Auto Pot"),
         EncryptedString.of("Automatically throws instant health II potions when activated and health is low"),
         -1,
         Category.pot
      );
      this.addSettings(new Setting[]{this.activateKey, this.minHealth, this.switchDelay, this.throwDelay, this.lookDown, this.switchBack});
   }

   @Override
   public void onEnable() {
      this.eventManager.add(TickListener.class, this);
      this.eventManager.add(ButtonListener.class, this);
      this.switchDelayCounter = 0;
      this.throwDelayCounter = 0;
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.eventManager.remove(TickListener.class, this);
      this.eventManager.remove(ButtonListener.class, this);
      this.isActivated = false;
      this.potionsThrown = 0;
      this.requiredPotions = 2;
      this.currentSlot = -1;
      this.targetSlot = -1;
      this.originalSlot = -1;
      this.shouldLookDown = false;
      this.switchDelayCounter = 0;
      this.throwDelayCounter = 0;
      super.onDisable();
   }

   @Override
   public void onTick() {
      if (this.mc.player != null && this.mc.world != null) {
         double currentHealth = this.mc.player.getHealth();
         double minHealthValue = this.minHealth.getValue();
         if (this.isActivated && currentHealth > minHealthValue) {
            this.resetState();
         } else if (this.isActivated) {
            List<Integer> healthPotSlots = this.findInstantHealthIISlots();
            if (healthPotSlots.size() < this.requiredPotions) {
               this.resetState();
            } else {
               if (this.targetSlot == -1 && !healthPotSlots.isEmpty()) {
                  this.targetSlot = healthPotSlots.get(0);
               }

               if (this.lookDown.getValue() && this.shouldLookDown) {
                  this.originalPitch = this.mc.player.getPitch();
                  this.mc.player.setPitch(90.0F);
                  this.shouldLookDown = false;
               }

               if (this.currentSlot != this.targetSlot) {
                  if (this.switchDelayCounter < this.switchDelay.getValue()) {
                     this.switchDelayCounter++;
                  } else {
                     this.mc.player.getInventory().selectedSlot = this.targetSlot;
                     this.currentSlot = this.targetSlot;
                     this.switchDelayCounter = 0;
                  }
               } else {
                  if (this.currentSlot == this.targetSlot && this.potionsThrown < this.requiredPotions) {
                     if (this.throwDelayCounter < this.throwDelay.getValue()) {
                        this.throwDelayCounter++;
                        return;
                     }

                     this.mc.interactionManager.interactItem(this.mc.player, Hand.field_5808);
                     this.potionsThrown++;
                     this.throwDelayCounter = 0;
                     if (this.potionsThrown < this.requiredPotions && this.potionsThrown < healthPotSlots.size()) {
                        this.targetSlot = healthPotSlots.get(this.potionsThrown);
                        this.currentSlot = -1;
                     } else if (this.potionsThrown >= this.requiredPotions) {
                        if (this.switchBack.getValue() && this.originalSlot != -1) {
                           this.mc.player.getInventory().selectedSlot = this.originalSlot;
                        }

                        this.resetState();
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void onButtonPress(ButtonListener.ButtonEvent event) {
      if (event.button == this.activateKey.getKey() && event.action == 1) {
         if (this.mc.player == null || this.mc.world == null) {
            return;
         }

         double currentHealth = this.mc.player.getHealth();
         if (currentHealth > this.minHealth.getValue()) {
            return;
         }

         List<Integer> healthPotSlots = this.findInstantHealthIISlots();
         if (!healthPotSlots.isEmpty()) {
            this.requiredPotions = healthPotSlots.size() == 1 ? 1 : 2;
            this.isActivated = true;
            this.potionsThrown = 0;
            this.currentSlot = this.originalSlot = this.mc.player.getInventory().selectedSlot;
            this.targetSlot = -1;
            this.shouldLookDown = true;
            this.switchDelayCounter = 0;
            this.throwDelayCounter = 0;
         }
      }
   }

   private void resetState() {
      this.isActivated = false;
      this.potionsThrown = 0;
      this.requiredPotions = 2;
      this.currentSlot = -1;
      this.targetSlot = -1;
      this.switchDelayCounter = 0;
      this.throwDelayCounter = 0;
      if (this.lookDown.getValue() && this.originalPitch != 0.0F) {
         this.mc.player.setPitch(this.originalPitch);
         this.originalPitch = 0.0F;
      }
   }

   private List<Integer> findInstantHealthIISlots() {
      ArrayList<Integer> slots = new ArrayList<>();
      PlayerInventory inventory = this.mc.player.getInventory();

      for (int i = 0; i < 9; i++) {
         if (InventoryUtils.isThatSplash((StatusEffect)StatusEffects.field_5915.comp_349(), 1, 1, inventory.getStack(i))) {
            slots.add(i);
         }
      }

      return slots;
   }
}
