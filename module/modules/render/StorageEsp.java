package dlindustries.vigillant.system.module.modules.render;

import com.mojang.blaze3d.systems.RenderSystem;
import dlindustries.vigillant.system.event.events.GameRenderListener;
import dlindustries.vigillant.system.event.events.PacketReceiveListener;
import dlindustries.vigillant.system.module.Category;
import dlindustries.vigillant.system.module.Module;
import dlindustries.vigillant.system.module.setting.BooleanSetting;
import dlindustries.vigillant.system.module.setting.NumberSetting;
import dlindustries.vigillant.system.module.setting.Setting;
import dlindustries.vigillant.system.utils.EncryptedString;
import dlindustries.vigillant.system.utils.RenderUtils;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnchantingTableBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;
import net.minecraft.block.entity.TrappedChestBlockEntity;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;

public final class StorageEsp extends Module implements GameRenderListener, PacketReceiveListener {
   private final BooleanSetting tracers = new BooleanSetting("Tracers", false).setDescription("Draws lines from player to storage blocks");
   private final BooleanSetting donutBypass = new BooleanSetting("Possible Bypass", false).setDescription("Prevents chunk updates from anti esp");
   private final NumberSetting transparency = new NumberSetting("Transparency", 1.0, 255.0, 80.0, 1.0).setDescription("Opacity of the ESP boxes");
   private final BooleanSetting renderOutline = new BooleanSetting("Outline Only", false).setDescription("Render outlined boxes instead of filled");
   private final StorageEsp.StorageEspGroup chests = new StorageEsp.StorageEspGroup("Chests", new Color(156, 91, 0));
   private final StorageEsp.StorageEspGroup trappedChests = new StorageEsp.StorageEspGroup("Trapped Chests", new Color(200, 91, 0));
   private final StorageEsp.StorageEspGroup enderChests = new StorageEsp.StorageEspGroup("Ender Chests", new Color(131, 44, 236));
   private final StorageEsp.StorageEspGroup shulkers = new StorageEsp.StorageEspGroup("Shulkers", new Color(0, 153, 158));
   private final StorageEsp.StorageEspGroup furnaces = new StorageEsp.StorageEspGroup("Furnaces", new Color(125, 125, 125));
   private final StorageEsp.StorageEspGroup barrels = new StorageEsp.StorageEspGroup("Barrels", new Color(255, 0, 0));
   private final StorageEsp.StorageEspGroup enchantTables = new StorageEsp.StorageEspGroup("Enchant Tables", new Color(80, 80, 255));
   private final StorageEsp.StorageEspGroup spawners = new StorageEsp.StorageEspGroup("Spawners", new Color(27, 207, 0));
   private final StorageEsp.StorageEspGroup anvils = new StorageEsp.StorageEspGroup("Anvils (LAGGY)", new Color(0, 0, 0));
   private final List<StorageEsp.StorageEspGroup> groups = List.of(
      this.chests, this.trappedChests, this.enderChests, this.shulkers, this.furnaces, this.barrels, this.enchantTables, this.spawners, this.anvils
   );
   private int tickCounter = 0;
   private static final int ANVIL_UPDATE_INTERVAL = 200;
   private final List<BlockPos> anvilCache = new ArrayList<>();

   public StorageEsp() {
      super(EncryptedString.of("Storage ESP"), EncryptedString.of("Renders Storage through walls"), -1, Category.RENDER);
      this.addSettings(new Setting[]{this.donutBypass, this.transparency, this.tracers, this.renderOutline});
      this.groups.forEach(group -> this.addSetting(group.enabled));
   }

   @Override
   public void onEnable() {
      this.eventManager.add(GameRenderListener.class, this);
      this.eventManager.add(PacketReceiveListener.class, this);
      this.anvilCache.clear();
      this.tickCounter = 0;
   }

   @Override
   public void onDisable() {
      this.eventManager.remove(GameRenderListener.class, this);
      this.eventManager.remove(PacketReceiveListener.class, this);
      this.anvilCache.clear();
   }

   @Override
   public void onGameRender(GameRenderListener.GameRenderEvent event) {
      if (this.mc.world != null && this.mc.player != null) {
         this.groups.forEach(StorageEsp.StorageEspGroup::clear);
         if (this.anvils.isEnabled()) {
            this.tickCounter++;
            if (this.tickCounter >= 200) {
               this.updateAnvilCache();
               this.tickCounter = 0;
            }

            this.anvils.positions.addAll(this.anvilCache);
         }

         int viewDist = this.mc.options.getClampedViewDistance();
         int playerChunkX = this.mc.player.getChunkPos().x;
         int playerChunkZ = this.mc.player.getChunkPos().z;

         for (int cx = playerChunkX - viewDist; cx <= playerChunkX + viewDist; cx++) {
            for (int cz = playerChunkZ - viewDist; cz <= playerChunkZ + viewDist; cz++) {
               WorldChunk chunk = this.mc.world.method_2935().getWorldChunk(cx, cz, false);
               if (chunk != null) {
                  this.processChunk(chunk);
               }
            }
         }

         this.renderStorages(event);
      }
   }

   private void updateAnvilCache() {
      this.anvilCache.clear();
      if (this.anvils.isEnabled()) {
         int viewDist = this.mc.options.getClampedViewDistance();
         int playerChunkX = this.mc.player.getChunkPos().x;
         int playerChunkZ = this.mc.player.getChunkPos().z;

         for (int cx = playerChunkX - viewDist; cx <= playerChunkX + viewDist; cx++) {
            for (int cz = playerChunkZ - viewDist; cz <= playerChunkZ + viewDist; cz++) {
               WorldChunk chunk = this.mc.world.method_2935().getWorldChunk(cx, cz, false);
               if (chunk != null) {
                  this.scanChunkForAnvils(chunk);
               }
            }
         }
      }
   }

   private void scanChunkForAnvils(WorldChunk chunk) {
      int startX = chunk.getPos().x * 16;
      int startZ = chunk.getPos().z * 16;
      int endX = startX + 15;
      int endZ = startZ + 15;

      for (int x = startX; x <= endX; x++) {
         for (int z = startZ; z <= endZ; z++) {
            for (int y = this.mc.world.getTopY(); y >= this.mc.world.getBottomY() + 10; y--) {
               BlockPos pos = new BlockPos(x, y, z);
               Block block = this.mc.world.getBlockState(pos).getBlock();
               if (block == Blocks.field_10535 || block == Blocks.field_10105 || block == Blocks.field_10414) {
                  this.anvilCache.add(pos);
                  break;
               }
            }
         }
      }
   }

   private void processChunk(WorldChunk chunk) {
      for (BlockPos pos : chunk.getBlockEntityPositions()) {
         BlockEntity blockEntity = this.mc.world.getBlockEntity(pos);
         if (blockEntity != null) {
            if (blockEntity instanceof TrappedChestBlockEntity && this.trappedChests.isEnabled()) {
               this.trappedChests.add(pos);
            } else if (blockEntity instanceof ChestBlockEntity && this.chests.isEnabled()) {
               this.chests.add(pos);
            } else if (blockEntity instanceof EnderChestBlockEntity && this.enderChests.isEnabled()) {
               this.enderChests.add(pos);
            } else if (blockEntity instanceof ShulkerBoxBlockEntity && this.shulkers.isEnabled()) {
               this.shulkers.add(pos);
            } else if (blockEntity instanceof FurnaceBlockEntity && this.furnaces.isEnabled()) {
               this.furnaces.add(pos);
            } else if (blockEntity instanceof BarrelBlockEntity && this.barrels.isEnabled()) {
               this.barrels.add(pos);
            } else if (blockEntity instanceof EnchantingTableBlockEntity && this.enchantTables.isEnabled()) {
               this.enchantTables.add(pos);
            } else if (blockEntity instanceof MobSpawnerBlockEntity && this.spawners.isEnabled()) {
               this.spawners.add(pos);
            }
         }
      }
   }

   private void renderStorages(GameRenderListener.GameRenderEvent event) {
      MatrixStack matrices = event.matrices;
      Camera camera = this.mc.gameRenderer.getCamera();
      Vec3d cameraPos = camera.getPos();
      RenderSystem.disableCull();
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.depthFunc(519);
      matrices.push();
      matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
      matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(camera.getYaw() + 180.0F));
      matrices.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

      for (StorageEsp.StorageEspGroup group : this.groups) {
         if (group.isEnabled()) {
            Color baseColor = group.color;
            Color boxColor = new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), this.transparency.getValueInt());

            for (BlockPos pos : group.positions) {
               Box box = new Box(pos);
               if (this.renderOutline.getValue()) {
                  RenderUtils.renderOutlinedBox(matrices, box, boxColor);
               } else {
                  RenderUtils.renderFilledBox(matrices, box, boxColor);
               }
            }

            if (this.tracers.getValue()) {
               Vec3d start = new Vec3d(0.0, 0.0, 0.0);

               for (BlockPos posx : group.positions) {
                  Vec3d end = Vec3d.ofCenter(posx).subtract(cameraPos);
                  RenderUtils.renderLine(matrices, start, end, baseColor);
               }
            }
         }
      }

      matrices.pop();
      RenderSystem.depthFunc(515);
      RenderSystem.enableCull();
      RenderSystem.disableBlend();
   }

   @Override
   public void onPacketReceive(PacketReceiveListener.PacketReceiveEvent event) {
      if (this.donutBypass.getValue() && event.packet instanceof ChunkDeltaUpdateS2CPacket) {
         event.cancel();
      }
   }

   private static class StorageEspGroup {
      private final BooleanSetting enabled;
      private final Color color;
      private final List<BlockPos> positions = new ArrayList<>();

      public StorageEspGroup(String name, Color defaultColor) {
         this.enabled = new BooleanSetting(name, true);
         this.color = defaultColor;
      }

      public void add(BlockPos pos) {
         this.positions.add(pos);
      }

      public void clear() {
         this.positions.clear();
      }

      public boolean isEnabled() {
         return this.enabled.getValue();
      }
   }
}
