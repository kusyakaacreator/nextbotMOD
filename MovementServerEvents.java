package com.ultimateescape.movement;

import com.ultimateescape.NextbotUltimateEscape;
import com.ultimateescape.network.MovementNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Server-authoritative movement assists and parkour physics. */
@Mod.EventBusSubscriber(modid = NextbotUltimateEscape.MOD_ID)
public final class MovementServerEvents {
    private static final double GROUND_SPEED_CAP = 0.62D;
    private static final double AIR_SPEED_CAP = 0.68D;
    private static final int WALL_RUN_MAX_TICKS = 42;
    private static final double AIR_STEER_ACCEL = 0.018D;

    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.isSpectator() || player.isPassenger()) return;

        var data = player.getPersistentData();
        long now = player.level().getGameTime();
        Vec3 velocity = player.getDeltaMovement();

        if (player.onGround()) {
            data.putBoolean("ue_double_used", false);
            data.putBoolean("ue_wallrun", false);
            data.putBoolean("ue_was_airborne", false);
            data.putFloat("ue_air_ticks", 0.0F);
        } else {
            data.putBoolean("ue_was_airborne", true);
            data.putFloat("ue_air_ticks", data.getFloat("ue_air_ticks") + 1.0F);
        }

        // Air control: steer existing momentum instead of replacing it. Input is
        // normalized, so diagonal movement does not receive extra acceleration.
        if (!player.onGround() && !player.isInWaterOrBubble() && !player.isFallFlying()
                && MovementNetwork.isAbilityEnabled(player, "air_control")) {
            float forwardInput = player.zza;
            float sideInput = player.xxa;
            double inputLength = Math.sqrt(forwardInput * forwardInput + sideInput * sideInput);
            if (inputLength > 0.001D) {
                forwardInput /= (float) inputLength;
                sideInput /= (float) inputLength;
                double yaw = Math.toRadians(player.getYRot());
                double forwardX = -Math.sin(yaw), forwardZ = Math.cos(yaw);
                double rightX = Math.cos(yaw), rightZ = Math.sin(yaw);
                double ax = (forwardX * forwardInput + rightX * sideInput) * AIR_STEER_ACCEL;
                double az = (forwardZ * forwardInput + rightZ * sideInput) * AIR_STEER_ACCEL;
                double x = velocity.x + ax, z = velocity.z + az;
                double speed = Math.sqrt(x * x + z * z);
                if (speed > AIR_SPEED_CAP) { x = x / speed * AIR_SPEED_CAP; z = z / speed * AIR_SPEED_CAP; }
                player.setDeltaMovement(x, velocity.y, z);
                player.hurtMarked = true;
                velocity = player.getDeltaMovement();
            }
        }

        // Momentum-preserving sprint assist.
        if (data.getBoolean("ue_boost") && MovementNetwork.isAbilityEnabled(player, "boost") && !player.isCrouching()) {
            Vec3 forward = player.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
            if (forward.lengthSqr() > 0.001D) {
                forward = forward.normalize();
                double acceleration = player.onGround() ? 0.055D : 0.025D;
                double cap = player.onGround() ? GROUND_SPEED_CAP : AIR_SPEED_CAP;
                double x = velocity.x + forward.x * acceleration;
                double z = velocity.z + forward.z * acceleration;
                double horizontal = Math.sqrt(x * x + z * z);
                if (horizontal > cap) { x = x / horizontal * cap; z = z / horizontal * cap; }
                player.setDeltaMovement(x, velocity.y, z);
                player.hurtMarked = true;
                velocity = player.getDeltaMovement();
            }
        }

        // Wall run: retain horizontal speed and soften gravity for a short window.
        if (data.getBoolean("ue_wallrun") && MovementNetwork.isAbilityEnabled(player, "wall_run")) {
            long started = data.getLong("ue_wallrun_start");
            boolean invalid = player.onGround() || !player.horizontalCollision
                    || player.isInWaterOrBubble() || player.isFallFlying()
                    || now - started > WALL_RUN_MAX_TICKS;
            if (invalid) {
                data.putBoolean("ue_wallrun", false);
            } else {
                Vec3 horizontal = new Vec3(velocity.x, 0.0D, velocity.z);
                if (horizontal.lengthSqr() > 0.0064D) {
                    double y = Math.max(velocity.y, -0.035D);
                    player.setDeltaMovement(velocity.x * 0.998D, y, velocity.z * 0.998D);
                    player.fallDistance = 0.0F;
                    player.hurtMarked = true;
                }
            }
        }

        // Slide lowers the pose dimensions while preserving momentum. Restore the
        // standing pose only if this system changed it, so crawling/swimming isn't overridden.
        long slideUntil = data.getLong("ue_slide_until");
        if (slideUntil > now && player.onGround() && MovementNetwork.isAbilityEnabled(player, "slide")) {
            if (!data.getBoolean("ue_slide_pose") && player.getPose() == Pose.STANDING) {
                player.setPose(Pose.SWIMMING);
                data.putBoolean("ue_slide_pose", true);
            }
            Vec3 horizontal = new Vec3(velocity.x, 0.0D, velocity.z).scale(0.994D);
            player.setDeltaMovement(horizontal.x, velocity.y, horizontal.z);
            player.hurtMarked = true;
        } else {
            if (data.getBoolean("ue_slide_pose")) {
                player.setPose(player.isCrouching() ? Pose.CROUCHING : Pose.STANDING);
                data.putBoolean("ue_slide_pose", false);
            }
            if (slideUntil != 0L && slideUntil <= now) data.putLong("ue_slide_until", 0L);
        }
    }

    private MovementServerEvents() {}
}
