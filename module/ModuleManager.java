package dlindustries.vigillant.system.module;

import dlindustries.vigillant.system.system;
import dlindustries.vigillant.system.event.events.ButtonListener;
import dlindustries.vigillant.system.module.modules.client.ClickGUI;
import dlindustries.vigillant.system.module.modules.client.Friends;
import dlindustries.vigillant.system.module.modules.client.NameProtect;
import dlindustries.vigillant.system.module.modules.client.NineElevenPrevent;
import dlindustries.vigillant.system.module.modules.crystal.AnchorMacro;
import dlindustries.vigillant.system.module.modules.crystal.AutoCrystal;
import dlindustries.vigillant.system.module.modules.crystal.AutoDoubleHand;
import dlindustries.vigillant.system.module.modules.crystal.AutoInventoryTotem;
import dlindustries.vigillant.system.module.modules.crystal.AutoXP;
import dlindustries.vigillant.system.module.modules.crystal.DhandMod;
import dlindustries.vigillant.system.module.modules.crystal.DoubleAnchor;
import dlindustries.vigillant.system.module.modules.crystal.HoverTotem;
import dlindustries.vigillant.system.module.modules.crystal.KeyPearl;
import dlindustries.vigillant.system.module.modules.crystal.TotemOffhand;
import dlindustries.vigillant.system.module.modules.crystal.dtapsetup;
import dlindustries.vigillant.system.module.modules.mace.BreachSwap;
import dlindustries.vigillant.system.module.modules.mace.DiveBomber;
import dlindustries.vigillant.system.module.modules.mace.FireworkMacro;
import dlindustries.vigillant.system.module.modules.mace.KeyWindCharge;
import dlindustries.vigillant.system.module.modules.optimizer.CameraOptimizer;
import dlindustries.vigillant.system.module.modules.optimizer.CrystalOptimizer;
import dlindustries.vigillant.system.module.modules.optimizer.HitOptimizer;
import dlindustries.vigillant.system.module.modules.optimizer.JumpOptimizer;
import dlindustries.vigillant.system.module.modules.optimizer.MisclickOptimizer;
import dlindustries.vigillant.system.module.modules.optimizer.NoBreakDelay;
import dlindustries.vigillant.system.module.modules.optimizer.NoMissDelay;
import dlindustries.vigillant.system.module.modules.optimizer.PackSpoof;
import dlindustries.vigillant.system.module.modules.optimizer.PlacementOptimizer;
import dlindustries.vigillant.system.module.modules.optimizer.ShieldOptimizer;
import dlindustries.vigillant.system.module.modules.optimizer.Sprint;
import dlindustries.vigillant.system.module.modules.pot.AutoPot;
import dlindustries.vigillant.system.module.modules.pot.AutoPotRefill;
import dlindustries.vigillant.system.module.modules.render.HUD;
import dlindustries.vigillant.system.module.modules.render.NameTags;
import dlindustries.vigillant.system.module.modules.render.NoBounce;
import dlindustries.vigillant.system.module.modules.render.RenderBarrier;
import dlindustries.vigillant.system.module.modules.render.StorageEsp;
import dlindustries.vigillant.system.module.modules.render.SuperVision;
import dlindustries.vigillant.system.module.modules.render.TargetHud;
import dlindustries.vigillant.system.module.modules.sword.AimAssist;
import dlindustries.vigillant.system.module.modules.sword.AutoJumpReset;
import dlindustries.vigillant.system.module.modules.sword.AutoWTap;
import dlindustries.vigillant.system.module.modules.sword.ShieldDisabler;
import dlindustries.vigillant.system.module.modules.sword.TriggerBot;
import dlindustries.vigillant.system.module.setting.KeybindSetting;
import dlindustries.vigillant.system.utils.EncryptedString;
import java.util.ArrayList;
import java.util.List;

public final class ModuleManager implements ButtonListener {
   private final List<Module> modules = new ArrayList<>();

   public ModuleManager() {
      this.addModules();
      this.addKeybinds();
   }

   public void addModules() {
      this.add(new AimAssist());
      this.add(new TriggerBot());
      this.add(new AutoPot());
      this.add(new AutoPotRefill());
      this.add(new AutoWTap());
      this.add(new ShieldDisabler());
      this.add(new AutoJumpReset());
      this.add(new DoubleAnchor());
      this.add(new HoverTotem());
      this.add(new AnchorMacro());
      this.add(new AutoCrystal());
      this.add(new AutoDoubleHand());
      this.add(new dtapsetup());
      this.add(new AutoInventoryTotem());
      this.add(new TotemOffhand());
      this.add(new KeyPearl());
      this.add(new DhandMod());
      this.add(new BreachSwap());
      this.add(new DiveBomber());
      this.add(new FireworkMacro());
      this.add(new KeyWindCharge());
      this.add(new MisclickOptimizer());
      this.add(new AutoXP());
      this.add(new JumpOptimizer());
      this.add(new CrystalOptimizer());
      this.add(new NoMissDelay());
      this.add(new NoBreakDelay());
      this.add(new PackSpoof());
      this.add(new Sprint());
      this.add(new CameraOptimizer());
      this.add(new PlacementOptimizer());
      this.add(new HitOptimizer());
      this.add(new ShieldOptimizer());
      this.add(new HUD());
      this.add(new NoBounce());
      this.add(new TargetHud());
      this.add(new NameTags());
      this.add(new RenderBarrier());
      this.add(new SuperVision());
      this.add(new StorageEsp());
      this.add(new ClickGUI());
      this.add(new NameProtect());
      this.add(new NineElevenPrevent());
      this.add(new Friends());
   }

   public List<Module> getEnabledModules() {
      return this.modules.stream().filter(Module::isEnabled).toList();
   }

   public List<Module> getModules() {
      return this.modules;
   }

   public void addKeybinds() {
      system.INSTANCE.getEventManager().add(ButtonListener.class, this);

      for (Module module : this.modules) {
         module.addSetting(
            new KeybindSetting(EncryptedString.of("Keybind"), module.getKey(), true).setDescription(EncryptedString.of("Key to enabled the module"))
         );
      }
   }

   public List<Module> getModulesInCategory(Category category) {
      return this.modules.stream().filter(module -> module.getCategory() == category).toList();
   }

   public <T extends Module> T getModule(Class<T> moduleClass) {
      return (T)this.modules.stream().filter(moduleClass::isInstance).findFirst().orElse(null);
   }

   public void add(Module module) {
      this.modules.add(module);
   }

   @Override
   public void onButtonPress(ButtonListener.ButtonEvent event) {
      if ((event.button < 179 || event.button > 183) && event.button != -1 && !NineElevenPrevent.teabag) {
         this.modules.forEach(module -> {
            if (module.getKey() == event.button && event.action == 1) {
               module.toggle();
            }
         });
      }
   }
}
