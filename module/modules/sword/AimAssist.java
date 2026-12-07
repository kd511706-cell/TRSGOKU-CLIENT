package dlindustries.vigillant.system.module.modules.sword;

import dlindustries.vigillant.system.system;
import dlindustries.vigillant.system.event.events.HudListener;
import dlindustries.vigillant.system.event.events.MouseMoveListener;
import dlindustries.vigillant.system.module.Category;
import dlindustries.vigillant.system.module.Module;
import dlindustries.vigillant.system.module.setting.BooleanSetting;
import dlindustries.vigillant.system.module.setting.MinMaxSetting;
import dlindustries.vigillant.system.module.setting.ModeSetting;
import dlindustries.vigillant.system.module.setting.NumberSetting;
import dlindustries.vigillant.system.module.setting.Setting;
import dlindustries.vigillant.system.utils.EncryptedString;
import dlindustries.vigillant.system.utils.MathUtils;
import dlindustries.vigillant.system.utils.RotationUtils;
import dlindustries.vigillant.system.utils.TimerUtils;
import dlindustries.vigillant.system.utils.WorldUtils;
import dlindustries.vigillant.system.utils.rotation.Rotation;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.SwordItem;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.item.MaceItem;
import net.minecraft.client.render.RenderTickCounter;
import org.lwjgl.glfw.GLFW;

public final class AimAssist extends Module implements HudListener, MouseMoveListener {
   private final BooleanSetting stickyAim = new BooleanSetting(EncryptedString.of("Sticky Aim"), false)
      .setDescription(EncryptedString.of("Aims at the last attacked player"));
   private final ModeSetting<AimAssist.WeaponMode> weaponMode = new ModeSetting<>(
         EncryptedString.of("Filter"), AimAssist.WeaponMode.WEAPONS_ONLY, AimAssist.WeaponMode.class
      )
      .setDescription(EncryptedString.of("Which items trigger aim assist"));
   private final BooleanSetting onLeftClick = new BooleanSetting(EncryptedString.of("On Left Click"), false)
      .setDescription(EncryptedString.of("Only gets triggered if holding down left click"));
   private final ModeSetting<AimAssist.AimMode> aimAt = new ModeSetting<>(EncryptedString.of("Aim At"), AimAssist.AimMode.Head, AimAssist.AimMode.class);
   private final BooleanSetting stopAtTargetVertical = new BooleanSetting(EncryptedString.of("Stop at Target Vert"), true)
      .setDescription(EncryptedString.of("Stops vertically assisting if already aiming at the entity, helps bypass anti-cheat"));
   private final BooleanSetting stopAtTargetHorizontal = new BooleanSetting(EncryptedString.of("Stop at Target Horiz"), false)
      .setDescription(EncryptedString.of("Stops horizontally assisting if already aiming at the entity, helps bypass anti-cheat"));
   private final NumberSetting radius = new NumberSetting(EncryptedString.of("Radius"), 0.1, 6.0, 5.0, 0.1);
   private final BooleanSetting seeOnly = new BooleanSetting(EncryptedString.of("See Only"), true);
   private final BooleanSetting lookAtNearest = new BooleanSetting(EncryptedString.of("Look at Nearest"), false);
   private final NumberSetting fov = new NumberSetting(EncryptedString.of("FOV"), 5.0, 360.0, 100.0, 1.0);
   private final MinMaxSetting pitchSpeed = new MinMaxSetting(EncryptedString.of("Vertical Speed"), 0.0, 10.0, 0.1, 2.0, 4.0);
   private final MinMaxSetting yawSpeed = new MinMaxSetting(EncryptedString.of("Horizontal Speed"), 0.0, 10.0, 0.1, 2.0, 4.0);
   private final NumberSetting speedChange = new NumberSetting(EncryptedString.of("Speed Delay"), 0.0, 1000.0, 250.0, 1.0)
      .setDescription(EncryptedString.of("Time in milliseconds to wait after resetting random speed"));
   private final NumberSetting randomization = new NumberSetting(EncryptedString.of("Chance"), 0.0, 100.0, 50.0, 1.0);
   private final BooleanSetting yawAssist = new BooleanSetting(EncryptedString.of("Horizontal"), true);
   private final BooleanSetting pitchAssist = new BooleanSetting(EncryptedString.of("Vertical"), true);
   private final NumberSetting waitFor = new NumberSetting(EncryptedString.of("Wait on Move"), 0.0, 1000.0, 0.0, 1.0)
      .setDescription(EncryptedString.of("After you move your mouse aim assist will stop working for the selected amount of time"));
   private final ModeSetting<AimAssist.LerpMode> lerp = new ModeSetting<>(EncryptedString.of("Lerp"), AimAssist.LerpMode.Normal, AimAssist.LerpMode.class)
      .setDescription(EncryptedString.of("Linear interpolation to use to rotate"));
   private final ModeSetting<AimAssist.PosMode> posMode = new ModeSetting<>(EncryptedString.of("Pos mode"), AimAssist.PosMode.Normal, AimAssist.PosMode.class)
      .setDescription(EncryptedString.of("Precision of the target position"));
   private final TimerUtils timer = new TimerUtils();
   private final TimerUtils resetSpeed = new TimerUtils();
   private boolean move;
   private float pitch;
   private float yaw;

   public AimAssist() {
      super(EncryptedString.of("Aim Assist"), EncryptedString.of("Automatically aims at players for you"), -1, Category.sword);
      this.addSettings(
         new Setting[]{
            this.stickyAim,
            this.weaponMode,
            this.onLeftClick,
            this.aimAt,
            this.stopAtTargetVertical,
            this.stopAtTargetHorizontal,
            this.radius,
            this.seeOnly,
            this.lookAtNearest,
            this.fov,
            this.pitchSpeed,
            this.yawSpeed,
            this.speedChange,
            this.randomization,
            this.yawAssist,
            this.pitchAssist,
            this.waitFor,
            this.lerp,
            this.posMode
         }
      );
   }

   @Override
   public void onEnable() {
      this.move = true;
      this.pitch = this.pitchSpeed.getRandomValueFloat();
      this.yaw = this.yawSpeed.getRandomValueFloat();
      this.eventManager.add(HudListener.class, this);
      this.eventManager.add(MouseMoveListener.class, this);
      this.timer.reset();
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.eventManager.remove(HudListener.class, this);
      this.eventManager.remove(MouseMoveListener.class, this);
      super.onDisable();
   }

   @Override
   public void onRenderHud(HudListener.HudEvent event) {
      if (this.timer.delay(this.waitFor.getValueFloat()) && !this.move) {
         this.move = true;
         this.timer.reset();
      }

      if (this.mc.player != null && this.mc.currentScreen == null) {
         Item heldItem = this.mc.player.getMainHandStack().getItem();
         switch ((AimAssist.WeaponMode)this.weaponMode.getMode()) {
            case MACE_ONLY:
               if (!(heldItem instanceof MaceItem)) {
                  return;
               }
               break;
            case WEAPONS_ONLY:
               if (!(heldItem instanceof SwordItem) && !(heldItem instanceof AxeItem)) {
                  return;
               }
               break;
            case MACE_AND_WEAPONS:
               if (!(heldItem instanceof SwordItem) && !(heldItem instanceof AxeItem) && !(heldItem instanceof MaceItem)) {
                  return;
               }
            case ALL:
         }

         if (!this.onLeftClick.getValue() || GLFW.glfwGetMouseButton(this.mc.getWindow().getHandle(), 0) == 1) {
            PlayerEntity target = WorldUtils.findNearestPlayer(this.mc.player, this.radius.getValueFloat(), this.seeOnly.getValue(), true);
            if (this.stickyAim.getValue()
               && this.mc.player.getAttacking() instanceof PlayerEntity player
               && player.distanceTo(this.mc.player) < this.radius.getValue()
               && !system.INSTANCE.getFriendManager().isFriend(player)) {
               target = player;
            }

            if (target != null) {
               if (this.resetSpeed.delay(this.speedChange.getValueFloat())) {
                  this.pitch = this.pitchSpeed.getRandomValueFloat();
                  this.yaw = this.yawSpeed.getRandomValueFloat();
                  this.resetSpeed.reset();
               }

               Vec3d targetPos = this.posMode.isMode(AimAssist.PosMode.Normal)
                  ? target.getPos()
                  : target.getLerpedPos(RenderTickCounter.ONE.getTickDelta(true));
               if (this.aimAt.isMode(AimAssist.AimMode.Chest)) {
                  targetPos = targetPos.add(0.0, -0.5, 0.0);
               } else if (this.aimAt.isMode(AimAssist.AimMode.Legs)) {
                  targetPos = targetPos.add(0.0, -1.2, 0.0);
               }

               if (this.lookAtNearest.getValue()) {
                  double offsetX = this.mc.player.getX() - target.getX() > 0.0 ? 0.29 : -0.29;
                  double offsetZ = this.mc.player.getZ() - target.getZ() > 0.0 ? 0.29 : -0.29;
                  targetPos = targetPos.add(offsetX, 0.0, offsetZ);
               }

               Rotation rotation = RotationUtils.getDirection(this.mc.player, targetPos);
               double angleToRotation = RotationUtils.getAngleToRotation(rotation);
               if (!(angleToRotation > this.fov.getValueInt() / 2.0)) {
                  float yawStrength = this.yaw / 50.0F;
                  float pitchStrength = this.pitch / 50.0F;
                  float yaw = this.mc.player.getYaw();
                  float pitch = this.mc.player.getPitch();
                  if (this.lerp.isMode(AimAssist.LerpMode.Smoothstep)) {
                     yaw = (float)this.smoothStepLerp(yawStrength, this.mc.player.getYaw(), (float)rotation.yaw());
                     pitch = (float)this.smoothStepLerp(pitchStrength, this.mc.player.getPitch(), (float)rotation.pitch());
                  }

                  if (this.lerp.isMode(AimAssist.LerpMode.Normal)) {
                     yaw = this.lerp(yawStrength, this.mc.player.getYaw(), (float)rotation.yaw());
                     pitch = this.lerp(pitchStrength, this.mc.player.getPitch(), (float)rotation.pitch());
                  }

                  if (this.lerp.isMode(AimAssist.LerpMode.EaseOut)) {
                     yaw = (float)easeOutBackDegrees(this.mc.player.getYaw(), rotation.yaw(), yawStrength * RenderTickCounter.ONE.getLastFrameDuration());
                     pitch = (float)easeOutBackDegrees(
                        this.mc.player.getPitch(), rotation.pitch(), pitchStrength * RenderTickCounter.ONE.getLastFrameDuration()
                     );
                  }

                  if (MathUtils.randomInt(1, 100) <= this.randomization.getValueInt() && this.move) {
                     if (this.yawAssist.getValue()) {
                        if (this.stopAtTargetHorizontal.getValue()
                           && WorldUtils.getHitResult(this.radius.getValue()) instanceof EntityHitResult hitResult
                           && hitResult.getEntity() == target) {
                           return;
                        }

                        this.mc.player.setYaw(yaw);
                     }

                     if (this.pitchAssist.getValue()) {
                        if (this.stopAtTargetVertical.getValue()
                           && WorldUtils.getHitResult(this.radius.getValue()) instanceof EntityHitResult hitResult
                           && hitResult.getEntity() == target) {
                           return;
                        }

                        this.mc.player.setPitch(pitch);
                     }
                  }
               }
            }
         }
      }
   }

   public float lerp(float delta, float start, float end) {
      return start + MathHelper.wrapDegrees(end - start) * delta;
   }

   public static double easeOutBackDegrees(double start, double end, float speed) {
      double c1 = 1.70158;
      double c3 = 2.70158;
      double x = 1.0 - Math.pow(1.0 - speed, 3.0);
      return start + MathHelper.wrapDegrees(end - start) * (1.0 + c3 * Math.pow(x - 1.0, 3.0) + c1 * Math.pow(x - 1.0, 2.0));
   }

   public double smoothStepLerp(double delta, double start, double end) {
      delta = Math.max(0.0, Math.min(1.0, delta));
      double t = delta * delta * (3.0 - 2.0 * delta);
      return start + MathHelper.wrapDegrees(end - start) * t;
   }

   @Override
   public void onMouseMove(MouseMoveListener.MouseMoveEvent event) {
      this.move = false;
      this.timer.reset();
   }

   public static enum AimMode {
      Head,
      Chest,
      Legs;

      private AimMode() {
      }
   }

   public static enum LerpMode {
      Normal,
      Smoothstep,
      EaseOut;

      private LerpMode() {
      }
   }

   public static enum PosMode {
      Normal,
      Lerped;

      private PosMode() {
      }
   }

   public static enum WeaponMode {
      MACE_ONLY("Mace Only"),
      WEAPONS_ONLY("Weapons Only"),
      MACE_AND_WEAPONS("Mace and Weapons"),
      ALL("All Items");

      private final String name;

      private WeaponMode(String name) {
         this.name = name;
      }

      @Override
      public String toString() {
         return this.name;
      }
   }
}
