package dlindustries.vigillant.system.module.modules.client;

import dlindustries.vigillant.system.system;
import dlindustries.vigillant.system.event.events.PacketReceiveListener;
import dlindustries.vigillant.system.gui.ClickGui;
import dlindustries.vigillant.system.module.Category;
import dlindustries.vigillant.system.module.Module;
import dlindustries.vigillant.system.module.setting.BooleanSetting;
import dlindustries.vigillant.system.module.setting.ModeSetting;
import dlindustries.vigillant.system.module.setting.NumberSetting;
import dlindustries.vigillant.system.module.setting.Setting;
import dlindustries.vigillant.system.utils.EncryptedString;
import net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;

public final class ClickGUI extends Module implements PacketReceiveListener {
   public static final NumberSetting red = new NumberSetting(EncryptedString.of("Red"), 0.0, 255.0, 10.0, 1.0);
   public static final NumberSetting green = new NumberSetting(EncryptedString.of("Green"), 0.0, 255.0, 10.0, 1.0);
   public static final NumberSetting blue = new NumberSetting(EncryptedString.of("Blue"), 0.0, 255.0, 50.0, 1.0);
   public static final ModeSetting<ClickGUI.Theme> theme = new ModeSetting<>(EncryptedString.of("Theme"), ClickGUI.Theme.DEFAULT, ClickGUI.Theme.class)
      .setDescription(EncryptedString.of("Color theme for the GUI"));
   public static final NumberSetting alphaWindow = new NumberSetting(EncryptedString.of("Window Alpha"), 0.0, 255.0, 180.0, 1.0);
   public static final BooleanSetting breathing = new BooleanSetting(EncryptedString.of("Breathing"), true)
      .setDescription(EncryptedString.of("System breathing theme"));
   public static final BooleanSetting background = new BooleanSetting(EncryptedString.of("Background"), true)
      .setDescription(EncryptedString.of("Renders the background of the Click Gui"));
   public static final BooleanSetting backgroundImage = new BooleanSetting(EncryptedString.of("Background Image"), false)
      .setDescription(EncryptedString.of("Show the background image in ClickGUI"));
   public static final BooleanSetting customFont = new BooleanSetting(EncryptedString.of("Custom Font"), false);
   private final BooleanSetting preventClose = new BooleanSetting(EncryptedString.of("Prevent Close"), true)
      .setDescription(EncryptedString.of("For servers with freeze plugins"));
   public static final NumberSetting roundQuads = new NumberSetting(EncryptedString.of("Roundness"), 1.0, 10.0, 5.0, 1.0);
   public static final ModeSetting<ClickGUI.AnimationMode> animationMode = new ModeSetting<>(
      EncryptedString.of("Animations"), ClickGUI.AnimationMode.Normal, ClickGUI.AnimationMode.class
   );
   public static final BooleanSetting antiAliasing = new BooleanSetting(EncryptedString.of("MSAA"), true)
      .setDescription(EncryptedString.of("Anti Aliasing | Smoother UI edges |"));

   public ClickGUI() {
      super(
         EncryptedString.of("TRSGOKI CLIENT"),
         EncryptedString.of("Improved fork from Argon Client, dedicated for Vanilla Pvp while bypassing all modern anticheat solutions"),
         344,
         Category.CLIENT
      );
      red.setValue(10.0);
      green.setValue(10.0);
      blue.setValue(50.0);
      this.addSettings(
         new Setting[]{alphaWindow, breathing, background, backgroundImage, theme, this.preventClose, roundQuads, animationMode, antiAliasing, customFont}
      );
   }

   @Override
   public void onEnable() {
      this.eventManager.add(PacketReceiveListener.class, this);
      system.INSTANCE.previousScreen = this.mc.currentScreen;
      if (system.INSTANCE.clickGui != null) {
         this.mc.setScreenAndRender(system.INSTANCE.clickGui);
      } else if (this.mc.currentScreen instanceof InventoryScreen) {
         system.INSTANCE.guiInitialized = true;
      }

      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.eventManager.remove(PacketReceiveListener.class, this);
      if (this.mc.currentScreen instanceof ClickGui) {
         system.INSTANCE.clickGui.close();
         this.mc.setScreenAndRender(system.INSTANCE.previousScreen);
         system.INSTANCE.clickGui.onGuiClose();
      } else if (this.mc.currentScreen instanceof InventoryScreen) {
         system.INSTANCE.guiInitialized = false;
      }

      super.onDisable();
   }

   @Override
   public void onPacketReceive(PacketReceiveListener.PacketReceiveEvent event) {
      if (system.INSTANCE.guiInitialized && event.packet instanceof OpenScreenS2CPacket && this.preventClose.getValue()) {
         event.cancel();
      }
   }

   private static int interpolateColor(int start, int end, float progress) {
      return (int)(start + (end - start) * progress);
   }

   public static enum AnimationMode {
      Normal,
      Positive,
      Off;

      private AnimationMode() {
      }
   }

   public static enum Theme {
      DEFAULT("Default"),
      CRIMSON("Crimson"),
      CUTE("Cute"),
      SNOW("Snow"),
      GRASS("Grass");

      private final String name;

      private Theme(String name) {
         this.name = name;
      }

      @Override
      public String toString() {
         return this.name;
      }
   }
}
