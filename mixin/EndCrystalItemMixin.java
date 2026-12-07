package dlindustries.vigillant.system.mixin;

import dlindustries.vigillant.system.system;
import dlindustries.vigillant.system.module.modules.render.NoBounce;
import dlindustries.vigillant.system.utils.CrystalUtils;
import dlindustries.vigillant.system.utils.RenderUtils;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.EndCrystalItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({EndCrystalItem.class})
public class EndCrystalItemMixin {
   public EndCrystalItemMixin() {
   }

   @Unique
   private Vec3d getPlayerLookVec(PlayerEntity p) {
      return RenderUtils.getPlayerLookVec(p);
   }

   @Unique
   private Vec3d getClientLookVec() {
      assert system.mc.player != null;

      return this.getPlayerLookVec(system.mc.player);
   }

   @Unique
   private boolean isBlock(Block b, BlockPos p) {
      return this.getBlockState(p).getBlock() == b;
   }

   @Unique
   private BlockState getBlockState(BlockPos p) {
      return system.mc.world.getBlockState(p);
   }

   @Unique
   private boolean canPlaceCrystalServer(BlockPos blockPos) {
      BlockState blockState = system.mc.world.getBlockState(blockPos);
      return !blockState.isOf(Blocks.field_10540) && !blockState.isOf(Blocks.field_9987)
         ? false
         : CrystalUtils.canPlaceCrystalClientAssumeObsidian(blockPos);
   }

   @Inject(
      method = {"useOnBlock"},
      at = {@At("HEAD")}
   )
   private void onUse(ItemUsageContext context, CallbackInfoReturnable<ActionResult> cir) {
      NoBounce noBounce = system.INSTANCE.getModuleManager().getModule(NoBounce.class);
      if (noBounce.isEnabled() && system.INSTANCE != null && system.mc.player != null) {
         ItemStack mainHandStack = system.mc.player.getMainHandStack();
         if (mainHandStack.isOf(Items.field_8301)) {
            Vec3d e = system.mc.player.getEyePos();
            BlockHitResult blockHit = system.mc
               .world
               .raycast(
                  new RaycastContext(e, e.add(this.getClientLookVec().multiply(4.5)), ShapeType.field_17559, FluidHandling.field_1348, system.mc.player)
               );
            if ((this.isBlock(Blocks.field_10540, blockHit.getBlockPos()) || this.isBlock(Blocks.field_9987, blockHit.getBlockPos()))
               && system.mc.crosshairTarget instanceof BlockHitResult blockHit2) {
               BlockPos pos = blockHit2.getBlockPos();
               if (this.canPlaceCrystalServer(pos)) {
                  context.getStack().decrement(-1);
               }
            }
         }
      }
   }
}
