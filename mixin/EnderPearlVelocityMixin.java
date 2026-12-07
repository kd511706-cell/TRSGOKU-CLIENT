package dlindustries.vigillant.system.mixin;

import dlindustries.vigillant.system.module.modules.crystal.KeyPearl;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({EnderPearlEntity.class})
public class EnderPearlVelocityMixin {
   public EnderPearlVelocityMixin() {
   }

   @Inject(
      method = {"tick"},
      at = {@At("HEAD")}
   )
   private void onTickBoost(CallbackInfo ci) {
      EnderPearlEntity pearl = (EnderPearlEntity)this;
      KeyPearl.PearlBoostAccessor boost = KeyPearl.PearlBoostAccessor.INSTANCE;
      if (boost.enabled) {
         if (!boost.firstTickOnly || pearl.age <= 1) {
            double multiplier = boost.multiplier;
            if (!(multiplier <= 1.0)) {
               Vec3d vel = pearl.getVelocity();
               if (vel != null) {
                  pearl.setVelocity(vel.multiply(multiplier));
               }
            }
         }
      }
   }
}
