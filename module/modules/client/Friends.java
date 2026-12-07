package dlindustries.vigillant.system.module.modules.client;

import dlindustries.vigillant.system.system;
import dlindustries.vigillant.system.event.events.AttackListener;
import dlindustries.vigillant.system.event.events.ButtonListener;
import dlindustries.vigillant.system.event.events.HudListener;
import dlindustries.vigillant.system.managers.FriendManager;
import dlindustries.vigillant.system.module.Category;
import dlindustries.vigillant.system.module.Module;
import dlindustries.vigillant.system.module.setting.BooleanSetting;
import dlindustries.vigillant.system.module.setting.KeybindSetting;
import dlindustries.vigillant.system.module.setting.Setting;
import dlindustries.vigillant.system.utils.EncryptedString;
import dlindustries.vigillant.system.utils.RenderUtils;
import dlindustries.vigillant.system.utils.TextRenderer;
import dlindustries.vigillant.system.utils.WorldUtils;
import java.awt.Color;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.hit.EntityHitResult;

public final class Friends extends Module implements ButtonListener, AttackListener, HudListener {
   private final KeybindSetting addFriendKey = new KeybindSetting(EncryptedString.of("Friend Key"), 2, false)
      .setDescription(EncryptedString.of("Key to add/remove friends"));
   public final BooleanSetting antiAttack = new BooleanSetting(EncryptedString.of("Anti-Attack"), false)
      .setDescription(EncryptedString.of("Doesn't let you hit friends"));
   public final BooleanSetting disableTargetGuide = new BooleanSetting(EncryptedString.of("Anti-Aim"), false)
      .setDescription(EncryptedString.of("Disables aim assist for friends"));
   public final BooleanSetting friendStatus = new BooleanSetting(EncryptedString.of("Friend Status"), false)
      .setDescription(EncryptedString.of("Tells you if you're aiming at a friend or not"));
   private FriendManager manager;

   public Friends() {
      super(
         EncryptedString.of("Friends"),
         EncryptedString.of("This module makes it so you can't do certain stuff if you have a player friended!"),
         -1,
         Category.CLIENT
      );
      this.addSettings(new Setting[]{this.addFriendKey, this.antiAttack, this.disableTargetGuide, this.friendStatus});
      this.setKey(-1);
   }

   @Override
   public void onEnable() {
      this.manager = system.INSTANCE.getFriendManager();
      this.eventManager.add(ButtonListener.class, this);
      this.eventManager.add(AttackListener.class, this);
      this.eventManager.add(HudListener.class, this);
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.eventManager.remove(ButtonListener.class, this);
      this.eventManager.remove(AttackListener.class, this);
      this.eventManager.remove(HudListener.class, this);
      super.onDisable();
   }

   @Override
   public void onButtonPress(ButtonListener.ButtonEvent event) {
      if (this.mc.player != null) {
         if (this.mc.currentScreen == null) {
            if (this.mc.crosshairTarget instanceof EntityHitResult hitResult
               && hitResult.getEntity() instanceof PlayerEntity player
               && event.button == this.addFriendKey.getKey()
               && event.action == 1) {
               if (!this.manager.isFriend(player)) {
                  this.manager.addFriend(player);
               } else {
                  this.manager.removeFriend(player);
               }
            }
         }
      }
   }

   @Override
   public void onAttack(AttackListener.AttackEvent event) {
      if (this.antiAttack.getValue()) {
         if (this.manager.isAimingOverFriend()) {
            event.cancel();
         }
      }
   }

   @Override
   public void onRenderHud(HudListener.HudEvent event) {
      if (this.friendStatus.getValue()) {
         RenderUtils.unscaledProjection();
         if (WorldUtils.getHitResult(100.0) instanceof EntityHitResult hitResult) {
            Entity entity = hitResult.getEntity();
            DrawContext context = event.context;
            if (entity instanceof PlayerEntity player && this.manager.isFriend(player)) {
               TextRenderer.drawCenteredString(
                  EncryptedString.of("Player is friend"),
                  context,
                  this.mc.getWindow().getWidth() / 2,
                  this.mc.getWindow().getHeight() / 2 + 25,
                  Color.GREEN.getRGB()
               );
            }
         }

         RenderUtils.scaledProjection();
      }
   }
}
