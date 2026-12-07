package dlindustries.vigillant.system.mixin;

import dlindustries.vigillant.system.system;
import dlindustries.vigillant.system.module.modules.render.NameTags;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.EntityAttachmentType;
import net.minecraft.client.font.TextRenderer.TextLayerType;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({EntityRenderer.class})
public abstract class EntityRendererMixin<T extends Entity> {
   @Shadow
   @Final
   protected EntityRenderDispatcher dispatcher;

   public EntityRendererMixin() {
   }

   @Shadow
   public abstract TextRenderer getTextRenderer();

   @Inject(
      method = {"renderLabelIfPresent"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderLabel(T entity, Text text, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, float tickDelta, CallbackInfo ci) {
      this.renderCustomLabel(entity, text, matrices, vertexConsumers, light, tickDelta);
      ci.cancel();
   }

   private void renderCustomLabel(T entity, Text text, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, float tickDelta) {
      NameTags nameTags = system.INSTANCE.getModuleManager().getModule(NameTags.class);
      if (nameTags != null) {
         double distanceSq = this.dispatcher.getSquaredDistanceToCamera(entity);
         if (!(distanceSq > 4096.0) || nameTags.isUnlimitedRange()) {
            Vec3d attVec = entity.getAttachments().getPointNullable(EntityAttachmentType.field_47745, 0, entity.getYaw(tickDelta));
            if (attVec != null) {
               matrices.push();
               matrices.translate(attVec.x, attVec.y + 0.5, attVec.z);
               matrices.multiply(this.dispatcher.getRotation());
               float scale = 0.025F;
               if (nameTags.isEnabled()) {
                  scale *= nameTags.getScale();
                  double distance = Math.sqrt(distanceSq);
                  if (distance > 10.0) {
                     scale = (float)(scale * (distance / 10.0));
                  }
               }

               matrices.scale(scale, -scale, scale);
               Matrix4f matrix = matrices.peek().getPositionMatrix();
               float bgOpacity = 0.25F;
               int bgColor = (int)(bgOpacity * 255.0F) << 24;
               TextRenderer tr = this.getTextRenderer();
               float labelX = -tr.getWidth(text) / 2;
               int labelY = 0;
               TextLayerType layerType = nameTags.isEnabled() && nameTags.isSeeThrough() ? TextLayerType.field_33994 : TextLayerType.field_33993;
               tr.draw(text, labelX, labelY, 553648127, false, matrix, vertexConsumers, layerType, bgColor, light);
               if (!entity.isSneaky() || nameTags.isEnabled()) {
                  tr.draw(text, labelX, labelY, -1, false, matrix, vertexConsumers, layerType, 0, light);
               }

               matrices.pop();
            }
         }
      }
   }
}
