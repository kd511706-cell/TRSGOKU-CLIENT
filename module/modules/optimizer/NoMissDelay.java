package dlindustries.vigillant.system.module.modules.optimizer;

import dlindustries.vigillant.system.event.events.AttackListener;
import dlindustries.vigillant.system.event.events.BlockBreakingListener;
import dlindustries.vigillant.system.module.Category;
import dlindustries.vigillant.system.module.Module;
import dlindustries.vigillant.system.module.setting.BooleanSetting;
import dlindustries.vigillant.system.module.setting.ModeSetting;
import dlindustries.vigillant.system.module.setting.Setting;
import dlindustries.vigillant.system.utils.EncryptedString;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.SwordItem;
import net.minecraft.item.MaceItem;
import net.minecraft.util.hit.HitResult.Type;

public final class NoMissDelay extends Module implements AttackListener, BlockBreakingListener {
   private final ModeSetting<NoMissDelay.Mode> mode = new ModeSetting<>(EncryptedString.of("Mode"), NoMissDelay.Mode.MACE, NoMissDelay.Mode.class);
   private final BooleanSetting air = new BooleanSetting(EncryptedString.of("Air"), true)
      .setDescription(EncryptedString.of("Whether to stop hits directed to the air"));
   private final BooleanSetting blocks = new BooleanSetting(EncryptedString.of("Blocks"), false)
      .setDescription(EncryptedString.of("Whether to stop hits directed to blocks"));

   public NoMissDelay() {
      super(EncryptedString.of("Triggerbot Optimizer"), EncryptedString.of("Only allows you to do more actions with triggerbot"), -1, Category.optimizer);
      this.addSettings(new Setting[]{this.mode, this.air, this.blocks});
   }

   @Override
   public void onEnable() {
      this.eventManager.add(AttackListener.class, this);
      this.eventManager.add(BlockBreakingListener.class, this);
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.eventManager.remove(AttackListener.class, this);
      this.eventManager.remove(BlockBreakingListener.class, this);
      super.onDisable();
   }

   @Override
   public void onAttack(AttackListener.AttackEvent event) {
      Item heldItem = this.mc.player.getMainHandStack().getItem();
      if (!this.shouldSkipAttack(heldItem)) {
         switch (this.mc.crosshairTarget.getType()) {
            case field_1333:
               if (this.air.getValue()) {
                  event.cancel();
               }
               break;
            case field_1332:
               if (this.blocks.getValue()) {
                  event.cancel();
               }
         }
      }
   }

   private boolean shouldSkipAttack(Item item) {
      if (this.mode.isMode(NoMissDelay.Mode.MACE)) {
         return !(item instanceof MaceItem);
      } else if (this.mode.isMode(NoMissDelay.Mode.ONLY_WEAPONS)) {
         return !(item instanceof SwordItem) && !(item instanceof AxeItem) && !(item instanceof MaceItem);
      } else {
         return !this.mode.isMode(NoMissDelay.Mode.MACE_AND_WEAPONS)
            ? false
            : !(item instanceof MaceItem) && !(item instanceof SwordItem) && !(item instanceof AxeItem);
      }
   }

   @Override
   public void onBlockBreaking(BlockBreakingListener.BlockBreakingEvent event) {
      Item heldItem = this.mc.player.getMainHandStack().getItem();
      if (!this.mode.isMode(NoMissDelay.Mode.MACE) || heldItem instanceof MaceItem) {
         if (!this.mode.isMode(NoMissDelay.Mode.ONLY_WEAPONS)
            || heldItem instanceof SwordItem
            || heldItem instanceof AxeItem
            || heldItem instanceof MaceItem) {
            if (!this.mode.isMode(NoMissDelay.Mode.MACE_AND_WEAPONS)
               || heldItem instanceof MaceItem
               || heldItem instanceof SwordItem
               || heldItem instanceof AxeItem) {
               if (this.mc.crosshairTarget.getType() == Type.field_1332 && this.blocks.getValue()) {
                  event.cancel();
               }
            }
         }
      }
   }

   public static enum Mode {
      MACE("Mace"),
      ONLY_WEAPONS("Only Weapons"),
      ALL_ITEMS("All Items"),
      MACE_AND_WEAPONS("Mace and Weapons");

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
