package dlindustries.vigillant.system.module.modules.sword;

import dlindustries.vigillant.system.system;
import dlindustries.vigillant.system.event.events.AttackListener;
import dlindustries.vigillant.system.event.events.TickListener;
import dlindustries.vigillant.system.module.Category;
import dlindustries.vigillant.system.module.Module;
import dlindustries.vigillant.system.module.setting.BooleanSetting;
import dlindustries.vigillant.system.module.setting.MinMaxSetting;
import dlindustries.vigillant.system.module.setting.ModeSetting;
import dlindustries.vigillant.system.module.setting.NumberSetting;
import dlindustries.vigillant.system.module.setting.Setting;
import dlindustries.vigillant.system.utils.EncryptedString;
import dlindustries.vigillant.system.utils.MouseSimulation;
import dlindustries.vigillant.system.utils.TimerUtils;
import dlindustries.vigillant.system.utils.WorldUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.ShieldItem;
import net.minecraft.item.SwordItem;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.MaceItem;
import net.minecraft.util.hit.HitResult.Type;
import org.lwjgl.glfw.GLFW;

public final class TriggerBot extends Module implements TickListener, AttackListener {
   private final ModeSetting<TriggerBot.Mode> mode = new ModeSetting<>(EncryptedString.of("Mode"), TriggerBot.Mode.WEAPONS, TriggerBot.Mode.class);
   private final BooleanSetting inScreen = new BooleanSetting(EncryptedString.of("Work In Screen"), false)
      .setDescription(EncryptedString.of("Will trigger even if youre inside a screen"));
   private final BooleanSetting whileUse = new BooleanSetting(EncryptedString.of("While Use"), false)
      .setDescription(EncryptedString.of("Will hit the player no matter if you're eating or blocking with a shield"));
   private final BooleanSetting onLeftClick = new BooleanSetting(EncryptedString.of("On Left Click"), false)
      .setDescription(EncryptedString.of("Only gets triggered if holding down left click"));
   private final MinMaxSetting swordDelay = new MinMaxSetting(EncryptedString.of("Sword Delay"), 0.0, 1000.0, 1.0, 540.0, 550.0)
      .setDescription(EncryptedString.of("Delay for swords"));
   private final MinMaxSetting axeDelay = new MinMaxSetting(EncryptedString.of("Axe Delay"), 0.0, 1000.0, 1.0, 780.0, 800.0)
      .setDescription(EncryptedString.of("Delay for axes"));
   private final BooleanSetting checkShield = new BooleanSetting(EncryptedString.of("Check Shield"), false)
      .setDescription(EncryptedString.of("Checks if the player is blocking your hits with a shield (Recommended with Shield Disabler)"));
   private final BooleanSetting onlyCritSword = new BooleanSetting(EncryptedString.of("Only Crit Sword"), false)
      .setDescription(EncryptedString.of("Only does critical hits with a sword"));
   private final BooleanSetting onlyCritAxe = new BooleanSetting(EncryptedString.of("Only Crit Axe"), false)
      .setDescription(EncryptedString.of("Only does critical hits with an axe"));
   private final BooleanSetting swing = new BooleanSetting(EncryptedString.of("Swing Hand"), true)
      .setDescription(EncryptedString.of("Whether to swing the hand or not"));
   private final BooleanSetting whileAscend = new BooleanSetting(EncryptedString.of("While Ascending"), false)
      .setDescription(EncryptedString.of("Wont hit if you're ascending from a jump, only if on ground or falling"));
   private final BooleanSetting clickSimulation = new BooleanSetting(EncryptedString.of("Click Simulation"), true)
      .setDescription(EncryptedString.of("Makes the CPS hud think you're legit"));
   private final BooleanSetting strayBypass = new BooleanSetting(EncryptedString.of("bypass mode"), true)
      .setDescription(EncryptedString.of("Bypasses stray's Anti-TriggerBot and other strict anticheats"));
   private final BooleanSetting allEntities = new BooleanSetting(EncryptedString.of("All Entities"), false)
      .setDescription(EncryptedString.of("Will attack all entities"));
   private final BooleanSetting useShield = new BooleanSetting(EncryptedString.of("Use Shield"), false)
      .setDescription(EncryptedString.of("Uses shield if it's in your offhand"));
   private final NumberSetting shieldTime = new NumberSetting(EncryptedString.of("Shield Time"), 100.0, 1000.0, 350.0, 1.0);
   private final BooleanSetting sticky = new BooleanSetting(EncryptedString.of("Same Player"), false)
      .setDescription(EncryptedString.of("Hits the player that was recently attacked, good for FFA"));
   private final TimerUtils timer = new TimerUtils();
   private int currentSwordDelay;
   private int currentAxeDelay;
   private boolean isMaceAttack = false;

   public TriggerBot() {
      super(EncryptedString.of("Trigger Bot"), EncryptedString.of("Automatically hits players for you"), -1, Category.sword);
      this.addSettings(
         new Setting[]{
            this.mode,
            this.inScreen,
            this.whileUse,
            this.onLeftClick,
            this.swordDelay,
            this.axeDelay,
            this.checkShield,
            this.whileAscend,
            this.sticky,
            this.onlyCritSword,
            this.onlyCritAxe,
            this.swing,
            this.clickSimulation,
            this.strayBypass,
            this.allEntities,
            this.useShield,
            this.shieldTime
         }
      );
   }

   @Override
   public void onEnable() {
      this.currentSwordDelay = this.swordDelay.getRandomValueInt();
      this.currentAxeDelay = this.axeDelay.getRandomValueInt();
      this.eventManager.add(TickListener.class, this);
      this.eventManager.add(AttackListener.class, this);
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.eventManager.remove(TickListener.class, this);
      this.eventManager.remove(AttackListener.class, this);
      super.onDisable();
   }

   @Override
   public void onTick() {
      try {
         if (!this.inScreen.getValue() && this.mc.currentScreen != null) {
            return;
         }

         Item item = this.mc.player.getMainHandStack().getItem();
         if (!this.isItemAllowed(item)) {
            return;
         }

         if (this.onLeftClick.getValue() && GLFW.glfwGetMouseButton(this.mc.getWindow().getHandle(), 0) != 1) {
            return;
         }

         if (!this.whileUse.getValue()
            && (
               this.mc.player.isUsingItem()
                  || (
                        this.mc.player.getOffHandStack().getItem().getComponents().contains(DataComponentTypes.field_50075)
                           || this.mc.player.getOffHandStack().getItem() instanceof ShieldItem
                     )
                     && GLFW.glfwGetMouseButton(this.mc.getWindow().getHandle(), 1) == 1
            )) {
            return;
         }

         if (!this.whileAscend.getValue()
            && (
               !this.mc.player.isOnGround() && this.mc.player.getVelocity().y > 0.0
                  || !this.mc.player.isOnGround() && this.mc.player.fallDistance <= 0.0F
            )) {
            return;
         }

         if (item instanceof MaceItem) {
            this.handleMaceMode();
         } else if (item instanceof SwordItem) {
            this.handleSwordMode();
         } else if (item instanceof AxeItem) {
            this.handleAxeMode();
         } else {
            this.handleAllItemsMode();
         }
      } catch (Exception var2) {
      }
   }

   private boolean isItemAllowed(Item item) {
      TriggerBot.Mode currentMode = this.mode.getMode();
      if (currentMode == TriggerBot.Mode.MACE) {
         return item instanceof MaceItem;
      } else if (currentMode == TriggerBot.Mode.WEAPONS) {
         return item instanceof SwordItem || item instanceof AxeItem;
      } else {
         return currentMode != TriggerBot.Mode.MACE_AND_WEAPONS ? true : item instanceof MaceItem || item instanceof SwordItem || item instanceof AxeItem;
      }
   }

   private void handleMaceMode() {
      if (this.mc.crosshairTarget instanceof EntityHitResult hit) {
         Entity entity = hit.getEntity();
         if (!this.isValidEntity(entity)) {
            return;
         }

         if (entity instanceof PlayerEntity player) {
            if (system.INSTANCE.getFriendManager().isFriend(player)) {
               return;
            }

            if (this.checkShield.getValue() && player.isBlocking() && !WorldUtils.isShieldFacingAway(player)) {
               return;
            }
         }

         if (this.onlyCritSword.getValue() && this.mc.player.fallDistance <= 0.0F) {
            return;
         }

         this.isMaceAttack = true;
         if (this.useShield.getValue() && this.mc.player.getOffHandStack().getItem() == Items.field_8255 && this.mc.player.isBlocking()) {
            MouseSimulation.mouseRelease(1);
         }

         WorldUtils.hitEntity(entity, this.swing.getValue());
         if (this.clickSimulation.getValue()) {
            MouseSimulation.mouseClick(0);
         }

         this.isMaceAttack = false;
      }
   }

   private void handleSwordMode() {
      if (this.mc.crosshairTarget instanceof EntityHitResult hit) {
         Entity entity = hit.getEntity();

         assert this.mc.player.getAttacking() != null;

         if (this.sticky.getValue() && entity != this.mc.player.getAttacking()) {
            return;
         }

         if (entity instanceof PlayerEntity || this.strayBypass.getValue() && entity instanceof ZombieEntity || this.allEntities.getValue() && entity != null) {
            if (entity instanceof PlayerEntity player) {
               if (system.INSTANCE.getFriendManager().isFriend(player)) {
                  return;
               }

               if (this.checkShield.getValue() && player.isBlocking() && !WorldUtils.isShieldFacingAway(player)) {
                  return;
               }
            }

            if (this.onlyCritSword.getValue() && this.mc.player.fallDistance <= 0.0F) {
               return;
            }

            if (this.timer.delay(this.currentSwordDelay)) {
               if (this.useShield.getValue() && this.mc.player.getOffHandStack().getItem() == Items.field_8255 && this.mc.player.isBlocking()) {
                  MouseSimulation.mouseRelease(1);
               }

               WorldUtils.hitEntity(entity, this.swing.getValue());
               if (this.clickSimulation.getValue()) {
                  MouseSimulation.mouseClick(0);
               }

               this.currentSwordDelay = this.swordDelay.getRandomValueInt();
               this.timer.reset();
            } else if (this.useShield.getValue() && this.mc.player.getOffHandStack().getItem() == Items.field_8255) {
               int useFor = this.shieldTime.getValueInt();
               MouseSimulation.mouseClick(1, useFor);
            }
         }
      }
   }

   private void handleAxeMode() {
      if (this.mc.crosshairTarget instanceof EntityHitResult hit) {
         Entity entity = hit.getEntity();
         if (entity instanceof PlayerEntity || this.strayBypass.getValue() && entity instanceof ZombieEntity || this.allEntities.getValue() && entity != null) {
            if (entity instanceof PlayerEntity player) {
               if (system.INSTANCE.getFriendManager().isFriend(player)) {
                  return;
               }

               if (this.checkShield.getValue() && player.isBlocking() && !WorldUtils.isShieldFacingAway(player)) {
                  return;
               }
            }

            if (this.onlyCritAxe.getValue() && this.mc.player.fallDistance <= 0.0F) {
               return;
            }

            if (this.timer.delay(this.currentAxeDelay)) {
               WorldUtils.hitEntity(entity, this.swing.getValue());
               if (this.clickSimulation.getValue()) {
                  MouseSimulation.mouseClick(0);
               }

               this.currentAxeDelay = this.axeDelay.getRandomValueInt();
               this.timer.reset();
            } else if (this.useShield.getValue() && this.mc.player.getOffHandStack().getItem() == Items.field_8255) {
               int useFor = this.shieldTime.getValueInt();
               MouseSimulation.mouseClick(1, useFor);
            }
         }
      }
   }

   private void handleAllItemsMode() {
      if (this.mc.crosshairTarget instanceof EntityHitResult entityHit && this.mc.crosshairTarget.getType() == Type.field_1331) {
         Entity entity = entityHit.getEntity();

         assert this.mc.player.getAttacking() != null;

         if (this.sticky.getValue() && entity != this.mc.player.getAttacking()) {
            return;
         }

         if (entity instanceof PlayerEntity || this.strayBypass.getValue() && entity instanceof ZombieEntity || this.allEntities.getValue() && entity != null) {
            if (entity instanceof PlayerEntity player) {
               if (system.INSTANCE.getFriendManager().isFriend(player)) {
                  return;
               }

               if (this.checkShield.getValue() && player.isBlocking() && !WorldUtils.isShieldFacingAway(player)) {
                  return;
               }
            }

            if (this.onlyCritSword.getValue() && this.mc.player.fallDistance <= 0.0F) {
               return;
            }

            if (this.timer.delay(this.currentSwordDelay)) {
               WorldUtils.hitEntity(entity, this.swing.getValue());
               if (this.clickSimulation.getValue()) {
                  MouseSimulation.mouseClick(0);
               }

               this.currentSwordDelay = this.swordDelay.getRandomValueInt();
               this.timer.reset();
            } else if (this.useShield.getValue() && this.mc.player.getOffHandStack().getItem() == Items.field_8255) {
               int useFor = this.shieldTime.getValueInt();
               MouseSimulation.mouseClick(1, useFor);
            }
         }
      }
   }

   private boolean isValidEntity(Entity entity) {
      return entity instanceof PlayerEntity || this.strayBypass.getValue() && entity instanceof ZombieEntity || this.allEntities.getValue() && entity != null;
   }

   @Override
   public void onAttack(AttackListener.AttackEvent event) {
      if (GLFW.glfwGetMouseButton(this.mc.getWindow().getHandle(), 0) != 1) {
         event.cancel();
      }
   }

   public boolean isMaceAttackActive() {
      return this.isMaceAttack;
   }

   public static enum Mode {
      MACE("Mace"),
      WEAPONS("Weapons"),
      MACE_AND_WEAPONS("Mace and Weapons"),
      ALL_ITEMS("All Items");

      private final String name;

      private Mode(String name) {
         this.name = name;
      }

      @Override
      public String toString() {
         return this.name;
      }
   }
}
