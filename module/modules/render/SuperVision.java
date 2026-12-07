package dlindustries.vigillant.system.module.modules.render;

import com.mojang.blaze3d.systems.RenderSystem;
import dlindustries.vigillant.system.event.events.GameRenderListener;
import dlindustries.vigillant.system.module.Category;
import dlindustries.vigillant.system.module.Module;
import dlindustries.vigillant.system.module.modules.client.ClickGUI;
import dlindustries.vigillant.system.module.setting.BooleanSetting;
import dlindustries.vigillant.system.module.setting.ModeSetting;
import dlindustries.vigillant.system.module.setting.NumberSetting;
import dlindustries.vigillant.system.module.setting.Setting;
import dlindustries.vigillant.system.utils.EncryptedString;
import dlindustries.vigillant.system.utils.RenderUtils;
import dlindustries.vigillant.system.utils.Utils;
import java.awt.Color;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.VertexFormat.DrawMode;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

public final class SuperVision extends Module implements GameRenderListener {
   public final ModeSetting<SuperVision.Mode> mode = new ModeSetting<>(EncryptedString.of("Mode"), SuperVision.Mode.ThreeD, SuperVision.Mode.class);
   private final NumberSetting alpha = new NumberSetting(EncryptedString.of("Alpha"), 0.0, 255.0, 100.0, 1.0);
   private final NumberSetting width = new NumberSetting(EncryptedString.of("Line width"), 1.0, 10.0, 1.0, 1.0);
   private final BooleanSetting tracers = new BooleanSetting(EncryptedString.of("Tracers"), false)
      .setDescription(EncryptedString.of("Draws a line from your player to the other"));

   public SuperVision() {
      super(EncryptedString.of("Player ESP"), EncryptedString.of("Renders players through walls"), -1, Category.RENDER);
      this.addSettings(new Setting[]{this.alpha, this.mode, this.width, this.tracers});
   }

   @Override
   public void onEnable() {
      this.eventManager.add(GameRenderListener.class, this);
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.eventManager.remove(GameRenderListener.class, this);
      super.onDisable();
   }

   @Override
   public void onGameRender(GameRenderListener.GameRenderEvent event) {
      for (PlayerEntity player : this.mc.world.getPlayers()) {
         if (this.mode.isMode(SuperVision.Mode.ThreeD)) {
            if (player != this.mc.player) {
               Camera cam = this.mc.getBlockEntityRenderDispatcher().camera;
               if (cam != null) {
                  MatrixStack matrices = event.matrices;
                  matrices.push();
                  Vec3d vec = cam.getPos();
                  event.matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(cam.getPitch()));
                  event.matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(cam.getYaw() + 180.0F));
                  event.matrices.translate(-vec.x, -vec.y, -vec.z);
               }

               double xPos = MathHelper.lerp(RenderTickCounter.ONE.getTickDelta(true), player.prevX, player.getX());
               double yPos = MathHelper.lerp(RenderTickCounter.ONE.getTickDelta(true), player.prevY, player.getY());
               double zPos = MathHelper.lerp(RenderTickCounter.ONE.getTickDelta(true), player.prevZ, player.getZ());
               RenderUtils.renderFilledBox(
                  event.matrices,
                  (float)xPos - player.getWidth() / 2.0F,
                  (float)yPos,
                  (float)zPos - player.getWidth() / 2.0F,
                  (float)xPos + player.getWidth() / 2.0F,
                  (float)yPos + player.getHeight(),
                  (float)zPos + player.getWidth() / 2.0F,
                  Utils.getMainColor(this.alpha.getValueInt(), 1).brighter()
               );
               if (this.tracers.getValue()) {
                  RenderUtils.renderLine(
                     event.matrices,
                     Utils.getMainColor(255, 1),
                     this.mc.crosshairTarget.getPos(),
                     player.getLerpedPos(RenderTickCounter.ONE.getTickDelta(true))
                  );
               }

               event.matrices.pop();
            }
         } else if (this.mode.isMode(SuperVision.Mode.TwoD) && player != this.mc.player) {
            Camera camx = this.mc.getBlockEntityRenderDispatcher().camera;
            event.matrices.push();
            event.matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camx.getPitch()));
            event.matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(camx.getYaw() + 180.0F));
            this.renderOutline(player, this.getColor(this.alpha.getValueInt()), event.matrices);
            if (this.tracers.getValue()) {
               RenderUtils.renderLine(
                  event.matrices, Utils.getMainColor(255, 1), this.mc.crosshairTarget.getPos(), player.getLerpedPos(RenderTickCounter.ONE.getTickDelta(true))
               );
            }

            event.matrices.pop();
         }
      }
   }

   private void renderOutline(PlayerEntity e, Color color, MatrixStack stack) {
      float red = color.brighter().getRed() / 255.0F;
      float green = color.brighter().getGreen() / 255.0F;
      float blue = color.brighter().getBlue() / 255.0F;
      float alpha = color.brighter().getAlpha() / 255.0F;
      Camera c = this.mc.gameRenderer.getCamera();
      Vec3d camPos = c.getPos();
      Vec3d start = e.getLerpedPos(RenderTickCounter.ONE.getTickDelta(true)).subtract(camPos);
      float x = (float)start.x;
      float y = (float)start.y;
      float z = (float)start.z;
      double r = Math.toRadians(-c.getYaw() + 90.0F);
      float sin = (float)(Math.sin(r) * (e.getWidth() / 1.7));
      float cos = (float)(Math.cos(r) * (e.getWidth() / 1.7));
      stack.push();
      Matrix4f matrix = stack.peek().getPositionMatrix();
      RenderSystem.setShader(GameRenderer::getPositionColorProgram);
      if (ClickGUI.antiAliasing.getValue()) {
         GL11.glEnable(32925);
         GL11.glEnable(2848);
         GL11.glHint(3154, 4354);
      }

      GL11.glDepthFunc(519);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.defaultBlendFunc();
      RenderSystem.enableBlend();
      GL11.glLineWidth(this.width.getValueInt());
      BufferBuilder buffer = Tessellator.getInstance().begin(DrawMode.field_29344, VertexFormats.POSITION_COLOR);
      buffer.vertex(matrix, x + sin, y, z + cos).color(red, green, blue, alpha);
      buffer.vertex(matrix, x - sin, y, z - cos).color(red, green, blue, alpha);
      buffer.vertex(matrix, x - sin, y, z - cos).color(red, green, blue, alpha);
      buffer.vertex(matrix, x - sin, y + e.getHeight(), z - cos).color(red, green, blue, alpha);
      buffer.vertex(matrix, x - sin, y + e.getHeight(), z - cos).color(red, green, blue, alpha);
      buffer.vertex(matrix, x + sin, y + e.getHeight(), z + cos).color(red, green, blue, alpha);
      buffer.vertex(matrix, x + sin, y + e.getHeight(), z + cos).color(red, green, blue, alpha);
      buffer.vertex(matrix, x + sin, y, z + cos).color(red, green, blue, alpha);
      buffer.vertex(matrix, x + sin, y, z + cos).color(red, green, blue, alpha);
      BufferRenderer.drawWithGlobalProgram(buffer.end());
      GL11.glDepthFunc(515);
      GL11.glLineWidth(1.0F);
      RenderSystem.disableBlend();
      if (ClickGUI.antiAliasing.getValue()) {
         GL11.glDisable(2848);
         GL11.glDisable(32925);
      }

      stack.pop();
   }

   private Color getColor(int alpha) {
      int red = ClickGUI.red.getValueInt();
      int green = ClickGUI.green.getValueInt();
      int blue = ClickGUI.blue.getValueInt();
      return new Color(red, green, blue, alpha);
   }

   public static enum Mode {
      TwoD,
      ThreeD;

      private Mode() {
      }
   }
}
