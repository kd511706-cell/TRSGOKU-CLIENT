package dlindustries.vigillant.system.module.modules.sword;

import dlindustries.vigillant.system.event.events.AttackListener;
import dlindustries.vigillant.system.event.events.TickListener;
import dlindustries.vigillant.system.module.Category;
import dlindustries.vigillant.system.module.Module;
import dlindustries.vigillant.system.module.setting.BooleanSetting;
import dlindustries.vigillant.system.module.setting.NumberSetting;
import dlindustries.vigillant.system.module.setting.Setting;
import dlindustries.vigillant.system.utils.EncryptedString;
import dlindustries.vigillant.system.utils.InventoryUtils;
import dlindustries.vigillant.system.utils.MouseSimulation;
import dlindustries.vigillant.system.utils.WorldUtils;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Items;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;

public final class ShieldDisabler extends Module implements TickListener, AttackListener {
   private final NumberSetting hitDelay = new NumberSetting(EncryptedString.of("Hit Delay"), 0.0, 20.0, 0.0, 1.0);
   private final NumberSetting switchDelay = new NumberSetting(EncryptedString.of("Switch Delay"), 0.0, 20.0, 0.0, 1.0);
   private final BooleanSetting switchBack = new BooleanSetting(EncryptedString.of("Switch Back"), true);
   private final BooleanSetting stun = new BooleanSetting(EncryptedString.of("Stun"), false);
   private final BooleanSetting stunSlam = new BooleanSetting(EncryptedString.of("Stun Slam"), true)
      .setDescription(EncryptedString.of("Use mace for second hit instead of sword"));
   private final NumberSetting maceSlot = new NumberSetting(EncryptedString.of("Mace Slot"), 1.0, 9.0, 1.0, 1.0)
      .setDescription(EncryptedString.of("Slot 1-9 for mace (for Stun Slam)"));
   private final BooleanSetting clickSimulate = new BooleanSetting(EncryptedString.of("Click Simulation"), true);
   private final BooleanSetting requireHoldAxe = new BooleanSetting(EncryptedString.of("Hold Axe"), false);
   private final NumberSetting minShieldHold = new NumberSetting(EncryptedString.of("Min Shield Hold"), 50.0, 300.0, 100.0, 5.0)
      .setDescription(EncryptedString.of("Minimum time opponent must hold shield (ms)"));
   private int originalSlot = -1;
   private int hitClock;
   private int switchClock;
   private boolean inStunSequence;
   private int stunStep;
   private final Map<UUID, Long> shieldStartTimes = new HashMap<>();
   private PlayerEntity currentTarget;
   private boolean isBreaking;

   public ShieldDisabler() {
      super(EncryptedString.of("Shield Disabler"), EncryptedString.of("Disables shield upon looking"), -1, Category.sword);
      this.addSettings(
         new Setting[]{
            this.switchDelay,
            this.hitDelay,
            this.switchBack,
            this.stun,
            this.stunSlam,
            this.maceSlot,
            this.clickSimulate,
            this.requireHoldAxe,
            this.minShieldHold
         }
      );
   }

   @Override
   public void onEnable() {
      this.eventManager.add(TickListener.class, this);
      this.eventManager.add(AttackListener.class, this);
      this.resetState();
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.eventManager.remove(TickListener.class, this);
      this.eventManager.remove(AttackListener.class, this);
      this.restoreOriginalSlot();
      this.shieldStartTimes.clear();
      super.onDisable();
   }

   private void resetState() {
      this.hitClock = this.hitDelay.getValueInt();
      this.switchClock = this.switchDelay.getValueInt();
      this.originalSlot = -1;
      this.inStunSequence = false;
      this.stunStep = 0;
      this.currentTarget = null;
      this.isBreaking = false;
   }

   @Override
   public void onTick() {
      if (this.shouldSkipTick()) {
         if (this.isBreaking) {
            this.abortBreaking();
         }
      } else if (this.inStunSequence) {
         this.handleStunSequence();
      } else {
         EntityHitResult entityHit = this.getValidTarget();
         PlayerEntity newTarget = entityHit != null && entityHit.getEntity() instanceof PlayerEntity ? (PlayerEntity)entityHit.getEntity() : null;
         this.updateShieldTracking(newTarget);
         if (this.isBreaking && this.currentTarget != null) {
            this.handleBreakingSequence();
         } else {
            if (newTarget != null && this.shouldBreakShield(newTarget)) {
               this.startBreakingSequence(newTarget);
            }
         }
      }
   }

   private boolean shouldSkipTick() {
      return this.mc.currentScreen != null
         || this.mc.player == null
         || this.requireHoldAxe.getValue() && !(this.mc.player.getMainHandStack().getItem() instanceof AxeItem)
         || this.mc.player.isUsingItem();
   }

   private EntityHitResult getValidTarget() {
      if (!(this.mc.crosshairTarget instanceof EntityHitResult entityHit)) {
         return null;
      } else {
         Entity entity = entityHit.getEntity();
         return entity instanceof PlayerEntity player && entity != this.mc.player && player.isAlive() && !WorldUtils.isShieldFacingAway(player)
            ? entityHit
            : null;
      }
   }

   private void updateShieldTracking(PlayerEntity target) {
      this.currentTarget = target;

      for (PlayerEntity player : this.mc.world.getPlayers()) {
         if (player != this.mc.player) {
            UUID uuid = player.getUuid();
            boolean isBlocking = player.isHolding(Items.field_8255) && player.isBlocking();
            if (isBlocking) {
               if (!this.shieldStartTimes.containsKey(uuid)) {
                  this.shieldStartTimes.put(uuid, System.currentTimeMillis());
               }
            } else {
               this.shieldStartTimes.remove(uuid);
            }
         }
      }
   }

   private boolean shouldBreakShield(PlayerEntity target) {
      if (target == null) {
         return false;
      } else {
         UUID uuid = target.getUuid();
         if (!this.shieldStartTimes.containsKey(uuid)) {
            return false;
         } else {
            long holdTime = System.currentTimeMillis() - this.shieldStartTimes.get(uuid);
            return holdTime >= this.minShieldHold.getValue();
         }
      }
   }

   private void startBreakingSequence(PlayerEntity target) {
      this.isBreaking = true;
      this.currentTarget = target;
      if (this.originalSlot == -1) {
         this.originalSlot = this.mc.player.getInventory().selectedSlot;
      }

      this.switchClock = this.switchDelay.getValueInt();
   }

   private void handleBreakingSequence() {
      if (this.currentTarget == null || !this.shouldBreakShield(this.currentTarget)) {
         this.abortBreaking();
      } else if (this.switchClock > 0) {
         this.switchClock--;
      } else if (!InventoryUtils.selectAxe()) {
         this.abortBreaking();
      } else if (this.hitClock > 0) {
         this.hitClock--;
      } else {
         if (this.clickSimulate.getValue()) {
            MouseSimulation.mouseClick(0);
         }

         WorldUtils.hitEntity(this.currentTarget, true);
         this.shieldStartTimes.remove(this.currentTarget.getUuid());
         if (this.stun.getValue()) {
            this.inStunSequence = true;
            this.stunStep = 1;
            this.isBreaking = false;
         } else {
            this.restoreOriginalSlot();
            this.resetState();
         }
      }
   }

   private void abortBreaking() {
      this.restoreOriginalSlot();
      this.resetState();
   }

   private void handleStunSequence() {
      if (this.mc.player != null && this.currentTarget != null) {
         switch (this.stunStep) {
            case 1:
               if (this.stunSlam.getValue()) {
                  this.mc.player.getInventory().selectedSlot = this.maceSlot.getValueInt() - 1;
               }

               this.stunStep = 2;
               break;
            case 2:
               if (this.mc.crosshairTarget instanceof EntityHitResult entityHit) {
                  Entity entity = entityHit.getEntity();
                  if (entity != null) {
                     if (this.clickSimulate.getValue()) {
                        MouseSimulation.mouseClick(0);
                     }

                     WorldUtils.hitEntity(entity, true);
                  }
               }

               this.stunStep = 3;
               break;
            case 3:
               this.restoreOriginalSlot();
               this.resetStunSequence();
         }
      } else {
         this.resetStunSequence();
      }
   }

   private void resetStunSequence() {
      this.inStunSequence = false;
      this.stunStep = 0;
      this.resetState();
   }

   private void restoreOriginalSlot() {
      if (this.switchBack.getValue() && this.originalSlot != -1) {
         if (this.switchDelay.getValueInt() > 0) {
            if (this.switchClock > 0) {
               this.switchClock--;
            } else {
               this.mc.player.getInventory().selectedSlot = this.originalSlot;
               this.originalSlot = -1;
            }
         } else {
            this.mc.player.getInventory().selectedSlot = this.originalSlot;
            this.originalSlot = -1;
         }
      }
   }

   @Override
   public void onAttack(AttackListener.AttackEvent event) {
      if (GLFW.glfwGetMouseButton(this.mc.getWindow().getHandle(), 0) != 1) {
         event.cancel();
      }
   }
}
