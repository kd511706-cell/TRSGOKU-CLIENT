package dlindustries.vigillant.system.module.modules.crystal;

import dlindustries.vigillant.system.event.events.TickListener;
import dlindustries.vigillant.system.module.Category;
import dlindustries.vigillant.system.module.Module;
import dlindustries.vigillant.system.module.setting.BooleanSetting;
import dlindustries.vigillant.system.module.setting.NumberSetting;
import dlindustries.vigillant.system.module.setting.Setting;
import dlindustries.vigillant.system.utils.InventoryUtils;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;

public final class TotemOffhand extends Module implements TickListener {
   private final NumberSetting minSlotDelay = new NumberSetting("Min Slot Delay", 50.0, 200.0, 80.0, 1.0);
   private final NumberSetting maxSlotDelay = new NumberSetting("Max Slot Delay", 100.0, 300.0, 150.0, 1.0);
   private final NumberSetting offhandDelay = new NumberSetting("Offhand Delay", 20.0, 60.0, 35.0, 1.0);
   private final BooleanSetting dynamicJitter = new BooleanSetting("Dynamic Jitter", true);
   private final BooleanSetting switchBack = new BooleanSetting("Switch Back", true);
   private int ticksToNextAction;
   private int previousSlot = -1;
   private boolean sentSwapPacket = false;
   private boolean isActive = false;
   private long lastTotemTime = 0L;
   private final Deque<Long> recentDelays = new ArrayDeque<>();
   private double currentJitterFactor = 1.0;

   public TotemOffhand() {
      super("Auto offhand", "bannable", -1, Category.CRYSTAL);
      this.addSettings(new Setting[]{this.minSlotDelay, this.maxSlotDelay, this.offhandDelay, this.dynamicJitter, this.switchBack});
   }

   @Override
   public void onEnable() {
      this.eventManager.add(TickListener.class, this);
      this.reset();
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.eventManager.remove(TickListener.class, this);
      super.onDisable();
   }

   @Override
   public void onTick() {
      if (this.shouldPause()) {
         this.reset();
      } else {
         if (this.needsTotem()) {
            this.isActive = true;
            long currentTime = System.currentTimeMillis();
            if (currentTime - this.lastTotemTime < this.getPingAdjustedThreshold()) {
               return;
            }

            this.executeStealthProtocol();
         }
      }
   }

   private boolean shouldPause() {
      return this.mc.currentScreen != null || !this.mc.player.isAlive() || this.mc.player.getOffHandStack().getItem() == Items.field_8288;
   }

   private boolean needsTotem() {
      return this.mc.player.getOffHandStack().getItem() != Items.field_8288 && InventoryUtils.hasItem(Items.field_8288);
   }

   private int getPing() {
      if (this.mc.getNetworkHandler() == null) {
         return 0;
      } else {
         PlayerListEntry entry = this.mc.getNetworkHandler().getPlayerListEntry(this.mc.player.getUuid());
         return entry != null ? entry.getLatency() : 0;
      }
   }

   private void executeStealthProtocol() {
      if (this.ticksToNextAction > 0) {
         this.ticksToNextAction--;
      } else if (this.sentSwapPacket && this.switchBack.getValue()) {
         if (this.previousSlot != -1) {
            this.mc.player.getInventory().selectedSlot = this.previousSlot;
         }

         this.reset();
      } else if (this.previousSlot == -1) {
         this.initializeSlotChange();
      } else if (!this.sentSwapPacket) {
         this.performDeceptiveSwap();
      } else {
         this.finalizeSwap();
      }
   }

   private void initializeSlotChange() {
      this.previousSlot = this.mc.player.getInventory().selectedSlot;
      int baseDelay = ThreadLocalRandom.current().nextInt(this.minSlotDelay.getValueInt(), this.maxSlotDelay.getValueInt() + 1);
      if (this.dynamicJitter.getValue()) {
         this.currentJitterFactor = 0.8 + ThreadLocalRandom.current().nextDouble() * 0.4;
         baseDelay = (int)(baseDelay * this.currentJitterFactor);
      }

      this.ticksToNextAction = this.msToTicks(baseDelay);
   }

   private void performDeceptiveSwap() {
      if (InventoryUtils.selectItemFromHotbar(Items.field_8288)) {
         double gaussian = ThreadLocalRandom.current().nextGaussian() * 5.0;
         int uniformJitter = ThreadLocalRandom.current().nextInt(-10, 10);
         int finalDelay = (int)(this.offhandDelay.getValueInt() + gaussian + uniformJitter);
         finalDelay = Math.max(25, Math.min(60, finalDelay));
         this.ticksToNextAction = this.msToTicks(finalDelay);
         this.sentSwapPacket = true;
      } else {
         this.reset();
      }
   }

   private void finalizeSwap() {
      if (this.mc.getNetworkHandler() != null) {
         this.mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(Action.field_12969, BlockPos.ORIGIN, Direction.field_11033));
         if (this.switchBack.getValue()) {
            this.ticksToNextAction = this.msToTicks(ThreadLocalRandom.current().nextInt(15, 25));
            this.sentSwapPacket = true;
         } else {
            this.reset();
         }

         this.lastTotemTime = System.currentTimeMillis();
      }
   }

   private int msToTicks(int milliseconds) {
      return (int)Math.ceil(milliseconds / 50.0);
   }

   private long getPingAdjustedThreshold() {
      return Math.max(50, this.getPing() + 20);
   }

   private void reset() {
      this.ticksToNextAction = 0;
      this.previousSlot = -1;
      this.sentSwapPacket = false;
      this.isActive = false;
   }
}
