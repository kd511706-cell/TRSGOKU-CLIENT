package dlindustries.vigillant.system.managers;

import dlindustries.vigillant.system.system;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;

public final class FriendManager {
   private final Set<String> friends = new HashSet<>();

   public FriendManager() {
   }

   public void addFriend(PlayerEntity player) {
      this.friends.add(player.getName().getString());
   }

   public void removeFriend(PlayerEntity player) {
      this.friends.remove(player.getName().getString());
   }

   public boolean isFriend(PlayerEntity player) {
      return this.friends.contains(player.getName().getString());
   }

   public boolean isAimingOverFriend() {
      return system.mc.crosshairTarget instanceof EntityHitResult hitResult && hitResult.getEntity() instanceof PlayerEntity player ? this.isFriend(player) : false;
   }
}
