package dlindustries.vigillant.system.module.modules.optimizer;

import dlindustries.vigillant.system.event.events.PacketReceiveListener;
import dlindustries.vigillant.system.module.Category;
import dlindustries.vigillant.system.module.Module;
import dlindustries.vigillant.system.utils.EncryptedString;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.common.ResourcePackSendS2CPacket;
import net.minecraft.network.packet.c2s.common.ResourcePackStatusC2SPacket;
import net.minecraft.network.packet.c2s.common.ResourcePackStatusC2SPacket.Status;

public class PackSpoof extends Module implements PacketReceiveListener {
   public PackSpoof() {
      super(EncryptedString.of("QoL Optimizer"), EncryptedString.of("Ignores custom resource packs"), -1, Category.optimizer);
   }

   @Override
   public void onEnable() {
      this.eventManager.add(PacketReceiveListener.class, this);
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.eventManager.remove(PacketReceiveListener.class, this);
      super.onDisable();
   }

   @Override
   public void onPacketReceive(PacketReceiveListener.PacketReceiveEvent event) {
      if (this.mc.getNetworkHandler() != null) {
         Packet<?> packet = event.packet;
         if (packet instanceof ResourcePackSendS2CPacket) {
            event.cancel();
            this.mc.getNetworkHandler().sendPacket(new ResourcePackStatusC2SPacket(this.mc.player.getUuid(), Status.field_13016));
            this.mc.getNetworkHandler().sendPacket(new ResourcePackStatusC2SPacket(this.mc.player.getUuid(), Status.field_13017));
         }
      }
   }
}
