package dlindustries.vigillant.system.module.modules.crystal;

import dlindustries.vigillant.system.event.events.ItemUseListener;
import dlindustries.vigillant.system.event.events.TickListener;
import dlindustries.vigillant.system.module.Category;
import dlindustries.vigillant.system.module.Module;
import dlindustries.vigillant.system.module.setting.BooleanSetting;
import dlindustries.vigillant.system.module.setting.NumberSetting;
import dlindustries.vigillant.system.module.setting.Setting;
import dlindustries.vigillant.system.utils.EncryptedString;
import dlindustries.vigillant.system.utils.MathUtils;
import dlindustries.vigillant.system.utils.MouseSimulation;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.item.Items;
import org.lwjgl.glfw.GLFW;

public final class AutoXP extends Module implements TickListener, ItemUseListener {
   private final NumberSetting delay = new NumberSetting(EncryptedString.of("Delay"), 0.0, 20.0, 1.0, 1.0);
   private final NumberSetting chance = new NumberSetting(EncryptedString.of("Chance"), 0.0, 100.0, 100.0, 1.0)
      .setDescription(EncryptedString.of("Randomization"));
   private final BooleanSetting clickSimulation = new BooleanSetting(EncryptedString.of("Click Simulation"), true)
      .setDescription(EncryptedString.of("Makes the CPS hud think you're legit"));
   int clock;

   public AutoXP() {
      super(EncryptedString.of("Faster XP"), EncryptedString.of("Automatically throws XP bottles for you"), -1, Category.CRYSTAL);
      this.addSettings(new Setting[]{this.delay, this.chance, this.clickSimulation});
   }

   @Override
   public void onEnable() {
      this.eventManager.add(TickListener.class, this);
      this.eventManager.add(ItemUseListener.class, this);
      this.clock = 0;
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.eventManager.remove(TickListener.class, this);
      this.eventManager.remove(ItemUseListener.class, this);
      super.onDisable();
   }

   @Override
   public void onTick() {
      if (this.mc.currentScreen == null) {
         boolean dontThrow = this.clock != 0;
         int randomInt = MathUtils.randomInt(1, 100);
         if (this.mc.player.getMainHandStack().getItem() == Items.field_8287) {
            if (GLFW.glfwGetMouseButton(this.mc.getWindow().getHandle(), 1) == 1) {
               if (dontThrow) {
                  this.clock--;
               }

               if (!dontThrow && randomInt <= this.chance.getValueInt()) {
                  if (this.clickSimulation.getValue()) {
                     MouseSimulation.mouseClick(1);
                  }

                  ActionResult result = this.mc.interactionManager.interactItem(this.mc.player, Hand.field_5808);
                  if (result.isAccepted() && result.shouldSwingHand()) {
                     this.mc.player.swingHand(Hand.field_5808);
                  }

                  this.clock = this.delay.getValueInt();
               }
            }
         }
      }
   }

   @Override
   public void onItemUse(ItemUseListener.ItemUseEvent event) {
      if (this.mc.player.getMainHandStack().getItem() == Items.field_8287) {
         event.cancel();
      }
   }
}
