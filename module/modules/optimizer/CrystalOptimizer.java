package dlindustries.vigillant.system.module.modules.optimizer;

import dlindustries.vigillant.system.event.events.PacketSendListener;
import dlindustries.vigillant.system.module.Category;
import dlindustries.vigillant.system.module.Module;
import dlindustries.vigillant.system.utils.EncryptedString;
import dlindustries.vigillant.system.utils.WorldUtils;
import net.minecraft.util.Hand;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.Handler;

public final class CrystalOptimizer extends Module implements PacketSendListener {
   public CrystalOptimizer() {
      super(EncryptedString.of("Crystal Optimizer"), EncryptedString.of("Marlowww based crystal optimizer - crystals faster"), -1, Category.optimizer);
   }

   @Override
   public void onEnable() {
      this.eventManager.add(PacketSendListener.class, this);
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.eventManager.remove(PacketSendListener.class, this);
      super.onDisable();
   }

   @Override
   public void onPacketSend(PacketSendListener.PacketSendEvent event) {
      if (event.packet instanceof PlayerInteractEntityC2SPacket interactPacket) {
         interactPacket.handle(
            new Handler() {
               public void interact(Hand hand) {
               }

               public void interactAt(Hand hand, Vec3d pos) {
               }

               public void attack() {
                  if (CrystalOptimizer.this.mc.crosshairTarget != null) {
                     if (CrystalOptimizer.this.mc.crosshairTarget.getType() == Type.field_1331
                        && CrystalOptimizer.this.mc.crosshairTarget instanceof EntityHitResult hit
                        && hit.getEntity() instanceof EndCrystalEntity) {
                        StatusEffectInstance weakness = CrystalOptimizer.this.mc.player.getStatusEffect(StatusEffects.field_5911);
                        StatusEffectInstance strength = CrystalOptimizer.this.mc.player.getStatusEffect(StatusEffects.field_5910);
                        if (weakness != null
                           && (strength == null || strength.getAmplifier() <= weakness.getAmplifier())
                           && !WorldUtils.isTool(CrystalOptimizer.this.mc.player.getMainHandStack())) {
                           return;
                        }

                        hit.getEntity().kill();
                        hit.getEntity().setRemoved(RemovalReason.KILLED);
                        hit.getEntity().onRemoved();
                     }
                  }
               }
            }
         );
      }
   }
}
