package dlindustries.vigillant.system.module.modules.crystal;

import dlindustries.vigillant.system.system;
import dlindustries.vigillant.system.event.events.AttackListener;
import dlindustries.vigillant.system.event.events.ItemUseListener;
import dlindustries.vigillant.system.event.events.TickListener;
import dlindustries.vigillant.system.module.Category;
import dlindustries.vigillant.system.module.Module;
import dlindustries.vigillant.system.module.setting.BooleanSetting;
import dlindustries.vigillant.system.module.setting.KeybindSetting;
import dlindustries.vigillant.system.module.setting.NumberSetting;
import dlindustries.vigillant.system.module.setting.Setting;
import dlindustries.vigillant.system.utils.BlockUtils;
import dlindustries.vigillant.system.utils.EncryptedString;
import dlindustries.vigillant.system.utils.InventoryUtils;
import dlindustries.vigillant.system.utils.KeyUtils;
import dlindustries.vigillant.system.utils.MathUtils;
import dlindustries.vigillant.system.utils.MouseSimulation;
import dlindustries.vigillant.system.utils.WorldUtils;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import org.lwjgl.glfw.GLFW;

public final class dtapsetup extends Module implements TickListener, ItemUseListener, AttackListener {
   private final KeybindSetting activateKey = new KeybindSetting(EncryptedString.of("Activate Key"), 1, false)
      .setDescription(EncryptedString.of("bind to your crystal keybind - make sure you attempt to place obi to reduce flags"));
   private final BooleanSetting checkPlace = new BooleanSetting(EncryptedString.of("Check Place"), true)
      .setDescription(EncryptedString.of("Checks if you can place the obsidian on that block"));
   private final NumberSetting switchDelay = new NumberSetting(EncryptedString.of("Switch Delay"), 0.0, 20.0, 0.0, 1.0);
   private final NumberSetting switchChance = new NumberSetting(EncryptedString.of("Switch Chance"), 0.0, 100.0, 100.0, 1.0);
   private final NumberSetting placeDelay = new NumberSetting(EncryptedString.of("Place Delay"), 0.0, 20.0, 0.0, 1.0);
   private final NumberSetting placeChance = new NumberSetting(EncryptedString.of("Place Chance"), 0.0, 100.0, 100.0, 1.0)
      .setDescription(EncryptedString.of("Randomization"));
   private final BooleanSetting workWithTotem = new BooleanSetting(EncryptedString.of("Work With Totem"), false);
   private final BooleanSetting workWithCrystal = new BooleanSetting(EncryptedString.of("Work With Crystal"), true);
   private final BooleanSetting clickSimulation = new BooleanSetting(EncryptedString.of("Click Simulation"), true)
      .setDescription(EncryptedString.of("Makes the CPS hud think you're legit"));
   private final BooleanSetting swordSwap = new BooleanSetting(EncryptedString.of("Sword Swap"), false);
   private int placeClock = 0;
   private int switchClock = 0;
   private boolean active;
   private boolean crystalling;
   private boolean crystalSelected;

   public dtapsetup() {
      super(EncryptedString.of("D-tap optimizer"), EncryptedString.of("Optimizes placement of obsidian for easy hit crystal/dtaps"), -1, Category.CRYSTAL);
      this.addSettings(
         new Setting[]{
            this.activateKey,
            this.checkPlace,
            this.switchDelay,
            this.switchChance,
            this.placeDelay,
            this.placeChance,
            this.workWithTotem,
            this.workWithCrystal,
            this.clickSimulation,
            this.swordSwap
         }
      );
   }

   @Override
   public void onEnable() {
      this.eventManager.add(TickListener.class, this);
      this.eventManager.add(ItemUseListener.class, this);
      this.eventManager.add(AttackListener.class, this);
      this.reset();
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.eventManager.remove(TickListener.class, this);
      this.eventManager.remove(ItemUseListener.class, this);
      this.eventManager.remove(AttackListener.class, this);
      super.onDisable();
   }

   @Override
   public void onTick() {
      int randomNum = MathUtils.randomInt(1, 100);
      if (this.mc.currentScreen == null) {
         if (KeyUtils.isKeyPressed(this.activateKey.getKey())) {
            if (this.mc.crosshairTarget instanceof BlockHitResult hitResult
               && this.mc.crosshairTarget.getType() == Type.field_1332
               && !this.active
               && !BlockUtils.canPlaceBlockClient(hitResult.getBlockPos())
               && this.checkPlace.getValue()) {
               return;
            }

            ItemStack mainHandStack = this.mc.player.getMainHandStack();
            if (!(mainHandStack.getItem() instanceof SwordItem)
               && (!this.workWithTotem.getValue() || !mainHandStack.isOf(Items.field_8288))
               && (!this.workWithCrystal.getValue() || !mainHandStack.isOf(Items.field_8301))
               && !this.active) {
               return;
            }

            if (this.mc.crosshairTarget instanceof BlockHitResult hitResult
               && !this.active
               && this.swordSwap.getValue()
               && this.mc.crosshairTarget.getType() == Type.field_1332) {
               Block block = this.mc.world.getBlockState(hitResult.getBlockPos()).getBlock();
               this.crystalling = block == Blocks.field_10540 || block == Blocks.field_9987;
            }

            this.active = true;
            if (!this.crystalling && this.mc.crosshairTarget instanceof BlockHitResult hit) {
               if (hit.getType() == Type.field_1333) {
                  return;
               }

               if (!BlockUtils.isBlock(hit.getBlockPos(), Blocks.field_10540)) {
                  if (BlockUtils.isBlock(hit.getBlockPos(), Blocks.field_23152) && BlockUtils.isAnchorCharged(hit.getBlockPos())) {
                     return;
                  }

                  this.mc.options.useKey.setPressed(false);
                  if (!this.mc.player.isHolding(Items.OBSIDIAN)) {
                     if (this.switchClock > 0) {
                        this.switchClock--;
                        return;
                     }

                     if (randomNum <= this.switchChance.getValueInt()) {
                        this.switchClock = this.switchDelay.getValueInt();
                        InventoryUtils.selectItemFromHotbar(Items.OBSIDIAN);
                     }
                  }

                  if (this.mc.player.isHolding(Items.OBSIDIAN)) {
                     if (this.placeClock > 0) {
                        this.placeClock--;
                        return;
                     }

                     if (this.clickSimulation.getValue()) {
                        MouseSimulation.mouseClick(1);
                     }

                     randomNum = MathUtils.randomInt(1, 100);
                     if (randomNum <= this.placeChance.getValueInt()) {
                        WorldUtils.placeBlock(hit, true);
                        this.placeClock = this.placeDelay.getValueInt();
                        this.crystalling = true;
                     }
                  }
               }
            }

            if (this.crystalling) {
               if (!this.mc.player.isHolding(Items.field_8301) && !this.crystalSelected) {
                  if (this.switchClock > 0) {
                     this.switchClock--;
                     return;
                  }

                  randomNum = MathUtils.randomInt(1, 100);
                  if (randomNum <= this.switchChance.getValueInt()) {
                     this.crystalSelected = InventoryUtils.selectItemFromHotbar(Items.field_8301);
                     this.switchClock = this.switchDelay.getValueInt();
                  }
               }

               if (this.mc.player.isHolding(Items.field_8301)) {
                  AutoCrystal autoCrystal = system.INSTANCE.getModuleManager().getModule(AutoCrystal.class);
                  if (!autoCrystal.isEnabled()) {
                     autoCrystal.onTick();
                  }
               }
            }
         } else {
            this.reset();
         }
      }
   }

   @Override
   public void onItemUse(ItemUseListener.ItemUseEvent event) {
      ItemStack mainHandStack = this.mc.player.getMainHandStack();
      if ((mainHandStack.isOf(Items.field_8301) || mainHandStack.isOf(Items.OBSIDIAN))
         && GLFW.glfwGetMouseButton(this.mc.getWindow().getHandle(), 1) != 1) {
         event.cancel();
      }
   }

   public void reset() {
      this.placeClock = this.placeDelay.getValueInt();
      this.switchClock = this.switchDelay.getValueInt();
      this.active = false;
      this.crystalling = false;
      this.crystalSelected = false;
   }

   @Override
   public void onAttack(AttackListener.AttackEvent event) {
      if (this.mc.player.getMainHandStack().isOf(Items.field_8301) && GLFW.glfwGetMouseButton(this.mc.getWindow().getHandle(), 0) != 1) {
         event.cancel();
      }
   }
}
