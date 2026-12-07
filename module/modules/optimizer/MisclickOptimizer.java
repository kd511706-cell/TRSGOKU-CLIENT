package dlindustries.vigillant.system.module.modules.optimizer;

import dlindustries.vigillant.system.event.events.AttackListener;
import dlindustries.vigillant.system.event.events.BlockBreakingListener;
import dlindustries.vigillant.system.event.events.ItemUseListener;
import dlindustries.vigillant.system.module.Category;
import dlindustries.vigillant.system.module.Module;
import dlindustries.vigillant.system.module.setting.BooleanSetting;
import dlindustries.vigillant.system.module.setting.Setting;
import dlindustries.vigillant.system.utils.BlockUtils;
import dlindustries.vigillant.system.utils.EncryptedString;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.block.Blocks;
import net.minecraft.util.hit.BlockHitResult;

public final class MisclickOptimizer extends Module implements ItemUseListener, AttackListener, BlockBreakingListener {
   private final BooleanSetting doubleGlowstone = new BooleanSetting(EncryptedString.of("Double Glowstone"), false)
      .setDescription(EncryptedString.of("Makes it so you can't charge the anchor again if it's already charged"));
   private final BooleanSetting glowstoneMisplace = new BooleanSetting(EncryptedString.of("Glowstone Misplace"), false)
      .setDescription(EncryptedString.of("Makes it so you can only right-click with glowstone only when aiming at an anchor"));
   private final BooleanSetting anchorOnAnchor = new BooleanSetting(EncryptedString.of("Anchor on Anchor"), false)
      .setDescription(EncryptedString.of("Makes it so you can't place an anchor on/next to another anchor unless charged"));
   private final BooleanSetting obiPunch = new BooleanSetting(EncryptedString.of("Auto-crystal bypass"), true)
      .setDescription(EncryptedString.of("Removes multiactions flags and packet order flags from Grim up to 80%"));
   private final BooleanSetting echestClick = new BooleanSetting(EncryptedString.of("E-chest click"), true)
      .setDescription(EncryptedString.of("Makes it so you can't click on e-chests with PvP items"));

   public MisclickOptimizer() {
      super(EncryptedString.of("Misclick Optimizer"), EncryptedString.of("Prevents you from certain actions in crystal pvp"), -1, Category.optimizer);
      this.addSettings(new Setting[]{this.doubleGlowstone, this.glowstoneMisplace, this.anchorOnAnchor, this.obiPunch, this.echestClick});
   }

   @Override
   public void onEnable() {
      this.eventManager.add(BlockBreakingListener.class, this);
      this.eventManager.add(AttackListener.class, this);
      this.eventManager.add(ItemUseListener.class, this);
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.eventManager.remove(BlockBreakingListener.class, this);
      this.eventManager.remove(AttackListener.class, this);
      this.eventManager.remove(ItemUseListener.class, this);
      super.onDisable();
   }

   @Override
   public void onAttack(AttackListener.AttackEvent event) {
      if (this.mc.crosshairTarget instanceof BlockHitResult hit && this.obiPunch.getValue() && this.mc.player.isHolding(Items.field_8301)) {
         event.cancel();
      }
   }

   @Override
   public void onBlockBreaking(BlockBreakingListener.BlockBreakingEvent event) {
      if (this.mc.crosshairTarget instanceof BlockHitResult hit && this.obiPunch.getValue() && this.mc.player.isHolding(Items.field_8301)) {
         event.cancel();
      }
   }

   @Override
   public void onItemUse(ItemUseListener.ItemUseEvent event) {
      if (this.mc.crosshairTarget instanceof BlockHitResult hit) {
         if (BlockUtils.isAnchorCharged(hit.getBlockPos()) && this.doubleGlowstone.getValue() && this.mc.player.isHolding(Items.GLOWSTONE)) {
            event.cancel();
         }

         if (!BlockUtils.isBlock(hit.getBlockPos(), Blocks.field_23152)
            && this.glowstoneMisplace.getValue()
            && this.mc.player.isHolding(Items.GLOWSTONE)) {
            event.cancel();
         }

         if (BlockUtils.isAnchorNotCharged(hit.getBlockPos()) && this.anchorOnAnchor.getValue() && this.mc.player.isHolding(Items.RESPAWN_ANCHOR)) {
            event.cancel();
         }

         if (BlockUtils.isBlock(hit.getBlockPos(), Blocks.field_10443)
            && this.echestClick.getValue()
            && (
               this.mc.player.getMainHandStack().getItem() instanceof SwordItem
                  || this.mc.player.getMainHandStack().getItem() == Items.field_8301
                  || this.mc.player.getMainHandStack().getItem() == Items.OBSIDIAN
                  || this.mc.player.getMainHandStack().getItem() == Items.RESPAWN_ANCHOR
                  || this.mc.player.getMainHandStack().getItem() == Items.GLOWSTONE
            )) {
            event.cancel();
         }
      }
   }
}
