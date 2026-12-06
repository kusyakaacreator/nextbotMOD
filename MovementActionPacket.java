package com.ultimateescape.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public record MovementActionPacket(Action action, boolean pressed) {
    public enum Action { DASH, WALL_JUMP, WALL_BOUNCE, DOUBLE_JUMP, SLIDE, WALL_RUN, BOOST }
    public static void encode(MovementActionPacket packet, FriendlyByteBuf buffer) {
        buffer.writeEnum(packet.action);
        buffer.writeBoolean(packet.pressed);
    }
    public static MovementActionPacket decode(FriendlyByteBuf buffer) {
        return new MovementActionPacket(buffer.readEnum(Action.class), buffer.readBoolean());
    }
    public static void handle(MovementActionPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) MovementNetwork.perform(player, packet.action, packet.pressed);
        });
        context.setPacketHandled(true);
    }
}
