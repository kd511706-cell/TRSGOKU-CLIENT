package dlindustries.vigillant.system;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;

public final class Main implements ClientModInitializer {
   @Override
   public void onInitializeClient() {
      try {
         new system();
      } catch (Exception exception) {
         throw new RuntimeException("Failed to initialize TRSGOKI CLIENT", exception);
      }

      ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
         if (system.INSTANCE != null) {
            system.INSTANCE.initializeClient(client);
         }
      });
   }
}
