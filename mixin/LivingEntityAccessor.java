package dlindustries.vigillant.system.mixin;

import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({LivingEntity.class})
public interface LivingEntityAccessor {
   @Accessor
   boolean getJumping();

   @Accessor("lastDamageSource")
   DamageSource getLastDamageSource();

   @Accessor("lastDamageSource")
   void setLastDamageSource(DamageSource var1);

   @Accessor("lastDamageTime")
   long getLastDamageTime();

   @Accessor("lastDamageTime")
   void setLastDamageTime(long var1);

   @Accessor("lastBlockPos")
   BlockPos getLastBlockPos();

   @Accessor("lastBlockPos")
   void setLastBlockPos(BlockPos var1);

   @Accessor("attacking")
   void setAttacking(LivingEntity var1);
}
