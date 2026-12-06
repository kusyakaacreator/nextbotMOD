package com.ultimateescape.movement;

import com.ultimateescape.NextbotUltimateEscape;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Server-authoritative movement assists. All impulses are applied server-side so
 * multiplayer clients cannot choose their own final velocity.
 */
@Mod.EventBusSubscriber(modid = NextbotUltimateEscape.MOD_ID)
public final class MovementServerEvents {
    private static final double GROUND_SPEED_CAP = 0.62D;
    private static final double AIR_SPEED_CAP = 0.52D;
    private static final int WALL_RUN_MAX_TICKS = 38;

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

        // Momentum-preserving automatic sprint. The forward vector is used only as
        // an assist; ordinary player input remains responsible for steering.
        if (data.getBoolean("ue_boost") && !player.isCrouching()) {
            Vec3 forward = player.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
            if (forward.lengthSqr() > 0.001D) {
                forward = forward.normalize();
                double acceleration = player.onGround() ? 0.055D : 0.025D;
                double cap = player.onGround() ? GROUND_SPEED_CAP : AIR_SPEED_CAP;
                double x = velocity.x + forward.x * acceleration;
                double z = velocity.z + forward.z * acceleration;
                double horizontal = Math.sqrt(x * x + z * z);
                if (horizontal > cap) {
                    x = x / horizontal * cap;
                    z = z / horizontal * cap;
                }
                player.setDeltaMovement(x, velocity.y, z);
                player.hurtMarked = true;
                velocity = player.getDeltaMovement();
            }
        }

        // Wall-run: temporarily suppress most downward acceleration while the
        // player actively holds the bound key and is scraping a wall.
        if (data.getBoolean("ue_wallrun")) {
            long started = data.getLong("ue_wallrun_start");
            boolean invalid = player.onGround() || !player.horizontalCollision
                    || player.isInWaterOrBubble() || player.isFallFlying()
                    || now - started > WALL_RUN_MAX_TICKS;
            if (invalid) {
                data.putBoolean("ue_wallrun", false);
            } else {
                Vec3 horizontal = new Vec3(velocity.x, 0.0D, velocity.z);
                double speed = horizontal.length();
                if (speed > 0.08D) {
                    // Preserve horizontal momentum; gently limit vertical fall.
                    double y = Math.max(velocity.y, -0.045D);
                    player.setDeltaMovement(velocity.x * 0.995D, y, velocity.z * 0.995D);
                    player.fallDistance = 0.0F;
                    player.hurtMarked = true;
                }
            }
        }

        // Slide is a short momentum carry window, not a permanent speed modifier.
        long slideUntil = data.getLong("ue_slide_until");
        if (slideUntil > now && player.onGround()) {
            Vec3 horizontal = new Vec3(velocity.x, 0.0D, velocity.z).scale(0.992D);
            player.setDeltaMovement(horizontal.x, velocity.y, horizontal.z);
            player.hurtMarked = true;
        } else if (slideUntil != 0L && slideUntil <= now) {
            data.putLong("ue_slide_until", 0L);
        }
    }

    private MovementServerEvents() {}
}
