package com.ultimateescape.network;

import com.ultimateescape.NextbotUltimateEscape;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class MovementNetwork {
    private static final String PROTOCOL = "2";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(NextbotUltimateEscape.MOD_ID, "main"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
    private static int packetId = 0;
    public static void register() {
        CHANNEL.messageBuilder(MovementActionPacket.class, packetId++)
                .encoder(MovementActionPacket::encode).decoder(MovementActionPacket::decode)
                .consumerMainThread(MovementActionPacket::handle).add();
    }
    public static void send(MovementActionPacket.Action action) { send(action, true); }
    public static void send(MovementActionPacket.Action action, boolean pressed) {
        CHANNEL.sendToServer(new MovementActionPacket(action, pressed));
    }
    /** Abilities are enabled by default until the player explicitly toggles one off. */
    public static boolean isAbilityEnabled(ServerPlayer player, String ability) {
        String key = "ue_ability_" + ability;
        var data = player.getPersistentData();
        return !data.contains(key) || data.getBoolean(key);
    }
    private static boolean ready(ServerPlayer p, String key, int cooldown) {
        long now=p.level().getGameTime();
        if (p.getPersistentData().getLong(key)>now) return false;
        p.getPersistentData().putLong(key, now+cooldown); return true;
    }
    public static void perform(ServerPlayer p, MovementActionPacket.Action action, boolean pressed) {
        if (p.isSpectator() || p.isPassenger()) return;
        var data=p.getPersistentData(); Vec3 v=p.getDeltaMovement();
        switch(action) {
            case BOOST -> data.putBoolean("ue_boost", isAbilityEnabled(p, "boost") && pressed);
            case WALL_RUN -> {
                data.putBoolean("ue_wallrun", isAbilityEnabled(p, "wall_run") && pressed);
                data.putLong("ue_wallrun_start", pressed ? p.level().getGameTime() : 0L);
            }
            case DASH -> {
                if (!isAbilityEnabled(p, "dash") || !pressed || !ready(p,"ue_dash_cd",18)) return;
                Vec3 dir=p.getLookAngle().multiply(1,0,1);
                if(dir.lengthSqr()<0.001) return; dir=dir.normalize();
                p.setDeltaMovement(v.x*0.35+dir.x*1.55, Math.max(v.y,0.16), v.z*0.35+dir.z*1.55);
                p.fallDistance=0; p.hurtMarked=true;
            }
            case WALL_JUMP -> {
                if(!isAbilityEnabled(p, "wall_jump") || !pressed || p.onGround() || !p.horizontalCollision || !ready(p,"ue_wall_cd",7)) return;
                Vec3 away=p.getLookAngle().multiply(-1,0,-1);
                if(away.lengthSqr()<0.001) away=new Vec3(-v.x,0,-v.z);
                if(away.lengthSqr()<0.001) return; away=away.normalize();
                p.setDeltaMovement(away.x*0.82,0.72,away.z*0.82); p.fallDistance=0; p.hurtMarked=true;
            }
            case WALL_BOUNCE -> {
                if (!isAbilityEnabled(p, "wall_bounce") || !pressed || p.onGround() || !p.horizontalCollision || !ready(p, "ue_bounce_cd", 9)) return;
                double speed = Math.sqrt(v.x * v.x + v.z * v.z);
                // A fast approach produces a stronger rebound, but the impulse is capped.
                double strength = Math.max(0.48D, Math.min(1.18D, 0.48D + speed * 0.42D));
                Vec3 away = new Vec3(-v.x, 0.0D, -v.z);
                if (away.lengthSqr() < 0.0025D) {
                    away = p.getLookAngle().multiply(-1.0D, 0.0D, -1.0D);
                }
                if (away.lengthSqr() < 0.0025D) return;
                away = away.normalize();
                p.setDeltaMovement(away.x * strength, Math.max(v.y, 0.38D + strength * 0.22D), away.z * strength);
                p.fallDistance = 0.0F;
                p.hurtMarked = true;
            }
            case DOUBLE_JUMP -> {
                if(!isAbilityEnabled(p, "double_jump") || !pressed || p.onGround() || data.getBoolean("ue_double_used") || !ready(p,"ue_double_cd",3)) return;
                p.setDeltaMovement(v.x*1.08,0.68,v.z*1.08); data.putBoolean("ue_double_used",true);
                p.fallDistance=0; p.hurtMarked=true;
            }
            case SLIDE -> {
                if(!isAbilityEnabled(p, "slide") || !pressed || !p.onGround() || !ready(p,"ue_slide_cd",28)) return;
                Vec3 dir=p.getLookAngle().multiply(1,0,1);
                if(dir.lengthSqr()<0.001) return; dir=dir.normalize();
                p.setDeltaMovement(v.x*0.55+dir.x*1.15,v.y,v.z*0.55+dir.z*1.15);
                data.putLong("ue_slide_until",p.level().getGameTime()+12); p.hurtMarked=true;
            }
        }
    }
    private MovementNetwork() {}
}
