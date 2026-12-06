package com.ultimateescape.client;

import com.ultimateescape.NextbotUltimateEscape;
import com.ultimateescape.network.MovementActionPacket;
import com.ultimateescape.network.MovementNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = NextbotUltimateEscape.MOD_ID, value = Dist.CLIENT)
public final class ClientInputEvents {
    private static boolean boost, wallRun, jump, wasColliding;
    @SubscribeEvent public static void onKeyInput(net.minecraftforge.client.event.InputEvent.Key event) {
        while (ClientEvents.DASH.consumeClick()) MovementNetwork.send(MovementActionPacket.Action.DASH);
        while (ClientEvents.WALL_JUMP.consumeClick()) MovementNetwork.send(MovementActionPacket.Action.WALL_JUMP);
        while (ClientEvents.SLIDE.consumeClick()) MovementNetwork.send(MovementActionPacket.Action.SLIDE);
        while (ClientEvents.EDITOR.consumeClick()) Minecraft.getInstance().setScreen(new NextbotEditorScreen());
    }
    @SubscribeEvent public static void onClientTick(TickEvent.ClientTickEvent event) {
        if(event.phase!=TickEvent.Phase.END) return;
        Minecraft mc=Minecraft.getInstance(); if(mc.player==null) return;
        boolean b=ClientEvents.BOOST.isDown();
        if(b!=boost){ boost=b; MovementNetwork.send(MovementActionPacket.Action.BOOST,b); }
        boolean w=ClientEvents.WALL_RUN.isDown();
        if(w!=wallRun){ wallRun=w; MovementNetwork.send(MovementActionPacket.Action.WALL_RUN,w); }
        boolean j=mc.options.keyJump.isDown();
        if(j && !jump && !mc.player.onGround()) MovementNetwork.send(MovementActionPacket.Action.DOUBLE_JUMP);
        jump=j;

        // Detect the transition into a wall collision client-side; the server validates it.
        boolean colliding = mc.player.horizontalCollision && !mc.player.onGround();
        if (colliding && !wasColliding) MovementNetwork.send(MovementActionPacket.Action.WALL_BOUNCE);
        wasColliding = colliding;
    }
    private ClientInputEvents() {}
}
