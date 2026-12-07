package dlindustries.vigillant.system.module.modules.client;

import dlindustries.vigillant.system.module.Category;
import dlindustries.vigillant.system.module.Module;
import dlindustries.vigillant.system.module.setting.ModeSetting;
import dlindustries.vigillant.system.module.setting.Setting;
import dlindustries.vigillant.system.module.setting.StringSetting;
import dlindustries.vigillant.system.utils.EncryptedString;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;

public final class NameProtect extends Module {
   private final ModeSetting<NameProtect.Mode> mode = new ModeSetting<>(EncryptedString.of("Mode"), NameProtect.Mode.SELF, NameProtect.Mode.class);
   private final StringSetting selfName = new StringSetting(EncryptedString.of("Your Name"), "You");
   private final StringSetting othersName = new StringSetting(EncryptedString.of("Others Name"), "Player");

   public NameProtect() {
      super(EncryptedString.of("NameProtect"), EncryptedString.of("Hides player names in chat and nametags"), -1, Category.CLIENT);
      this.addSettings(new Setting[]{this.mode, this.selfName, this.othersName});
   }

   public String replaceName(String string) {
      if (string != null && this.isEnabled() && this.mode.getMode() != NameProtect.Mode.OFF) {
         MinecraftClient client = MinecraftClient.getInstance();
         String localName = client.getSession().getUsername();
         switch ((NameProtect.Mode)this.mode.getMode()) {
            case SELF:
               return this.replaceNames(string, localName, this.selfName.getValue());
            case EVERYONE:
               if (client.world == null) {
                  return string;
               }

               List<String> names = new ArrayList<>();

               for (AbstractClientPlayerEntity player : client.world.getPlayers()) {
                  names.add(player.getName().getString());
               }

               names.sort(Comparator.comparingInt(String::length).reversed());
               Map<String, String> replacements = new HashMap<>();

               for (String name : names) {
                  if (name.equals(localName)) {
                     replacements.put(name, this.selfName.getValue());
                  } else {
                     replacements.put(name, this.othersName.getValue());
                  }
               }

               for (String namex : names) {
                  string = this.replaceNames(string, namex, replacements.get(namex));
               }

               return string;
            default:
               return string;
         }
      } else {
         return string;
      }
   }

   private String replaceNames(String input, String original, String replacement) {
      return input.replaceAll("\\b" + Pattern.quote(original) + "\\b", replacement);
   }

   public static enum Mode {
      OFF,
      SELF,
      EVERYONE;

      private Mode() {
      }
   }
}
