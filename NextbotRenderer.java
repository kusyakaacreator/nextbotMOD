package com.ultimateescape.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.ultimateescape.NextbotUltimateEscape;
import com.ultimateescape.entity.NextbotEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.joml.Matrix4f;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Camera-facing image renderer with client-side runtime PNG imports. */
public class NextbotRenderer extends EntityRenderer<NextbotEntity> {
    private static final ResourceLocation DEFAULT_TEXTURE = new ResourceLocation(NextbotUltimateEscape.MOD_ID, "textures/entity/nextbot/default.png");
    private static final Map<String, ResourceLocation> LOADED = new ConcurrentHashMap<>();
    private static final Map<String, Boolean> ATTEMPTED = new ConcurrentHashMap<>();

    public NextbotRenderer(EntityRendererProvider.Context context) { super(context); this.shadowRadius = 0.0F; }

    @Override public void render(NextbotEntity entity, float entityYaw, float partialTick, PoseStack pose,
                                 MultiBufferSource buffers, int packedLight) {
        ResourceLocation texture = textureFor(entity.getProfileId());
        pose.pushPose();
        pose.mulPose(this.entityRenderDispatcher.cameraOrientation());
        pose.scale(-1.0F, -1.0F, 1.0F);
        float width = entity.getImageWidth() * 0.5F;
        float height = entity.getImageHeight();
        Matrix4f matrix = pose.last().pose();
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityTranslucent(texture));
        vertex(consumer, matrix, -width, 0, 0, 0, 1, packedLight);
        vertex(consumer, matrix, width, 0, 0, 1, 1, packedLight);
        vertex(consumer, matrix, width, height, 0, 1, 0, packedLight);
        vertex(consumer, matrix, -width, height, 0, 0, 0, packedLight);
        pose.popPose();
        super.render(entity, entityYaw, partialTick, pose, buffers, packedLight);
    }

    private static ResourceLocation textureFor(String profileId) {
        if (profileId == null || !profileId.matches("[a-z0-9_-]{1,32}")) return DEFAULT_TEXTURE;
        ResourceLocation existing = LOADED.get(profileId);
        if (existing != null) return existing;
        if (ATTEMPTED.putIfAbsent(profileId, Boolean.TRUE) == null) {
            Path textureRoot = FMLPaths.GAMEDIR.get().resolve("config/ultimateescape/textures");
            Path file = Files.isRegularFile(textureRoot.resolve(profileId + ".png")) ? textureRoot.resolve(profileId + ".png")
                    : (Files.isRegularFile(textureRoot.resolve(profileId + ".jpg")) ? textureRoot.resolve(profileId + ".jpg") : textureRoot.resolve(profileId + ".jpeg"));
            if (Files.isRegularFile(file)) {
                try (InputStream input = Files.newInputStream(file)) {
                    NativeImage image = NativeImage.read(input);
                    if (image.getWidth() > 0 && image.getHeight() > 0 && image.getWidth() <= 4096 && image.getHeight() <= 4096) {
                        ResourceLocation location = new ResourceLocation(NextbotUltimateEscape.MOD_ID, "runtime/" + profileId);
                        Minecraft.getInstance().getTextureManager().register(location, new DynamicTexture(image));
                        LOADED.put(profileId, location);
                        return location;
                    }
                    image.close();
                } catch (Exception exception) {
                    NextbotUltimateEscape.LOGGER.warn("Could not load custom Nextbot image {}: {}", file, exception.getMessage());
                }
            }
        }
        return DEFAULT_TEXTURE;
    }

    private static void vertex(VertexConsumer out, Matrix4f matrix, float x, float y, float z, float u, float v, int light) {
        out.vertex(matrix, x, y, z).color(255, 255, 255, 255).uv(u, v)
                .overlayCoords(0).uv2(light).normal(0.0F, 1.0F, 0.0F).endVertex();
    }

    @Override public ResourceLocation getTextureLocation(NextbotEntity entity) { return textureFor(entity.getProfileId()); }
}
