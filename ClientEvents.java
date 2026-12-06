package com.ultimateescape.client;

import com.ultimateescape.NextbotUltimateEscape;
import com.ultimateescape.registry.ModEntities;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = NextbotUltimateEscape.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientEvents {
    public static final KeyMapping DASH = new KeyMapping("key.ultimateescape.dash", GLFW.GLFW_KEY_G, "key.categories.ultimateescape");
    public static final KeyMapping WALL_JUMP = new KeyMapping("key.ultimateescape.wall_jump", GLFW.GLFW_KEY_V, "key.categories.ultimateescape");
    public static final KeyMapping WALL_RUN = new KeyMapping("key.ultimateescape.wall_run", GLFW.GLFW_KEY_C, "key.categories.ultimateescape");
    public static final KeyMapping SLIDE = new KeyMapping("key.ultimateescape.slide", GLFW.GLFW_KEY_X, "key.categories.ultimateescape");
    public static final KeyMapping BOOST = new KeyMapping("key.ultimateescape.boost", GLFW.GLFW_KEY_LEFT_CONTROL, "key.categories.ultimateescape");
    public static final KeyMapping EDITOR = new KeyMapping("key.ultimateescape.editor", GLFW.GLFW_KEY_M, "key.categories.ultimateescape");
    @SubscribeEvent public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) { event.registerEntityRenderer(ModEntities.NEXTBOT.get(), NextbotRenderer::new); }
    @SubscribeEvent public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(DASH); event.register(WALL_JUMP); event.register(WALL_RUN); event.register(SLIDE); event.register(BOOST); event.register(EDITOR);
    }
    private ClientEvents() {}
}
