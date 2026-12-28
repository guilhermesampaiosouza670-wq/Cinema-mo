package br.com.cinema.client;

import br.com.cinema.media.CinemaPlayback;
import br.com.cinema.media.VideoPlayer;
import br.com.cinema.tile.TileEntityCinemaScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.opengl.GL11;

public class RenderCinemaScreen extends TileEntitySpecialRenderer<TileEntityCinemaScreen> {
    private DynamicTexture texture;
    private ResourceLocation textureLocation;
    private VideoPlayer.VideoFrame lastFrame;
    private int textureWidth;
    private int textureHeight;

    @Override
    public void render(TileEntityCinemaScreen tile, double x, double y, double z,
            float partialTicks, int destroyStage, float alpha) {
        if (tile == null || !tile.isPowered()) {
            return;
        }
        BlockPos activeScreen = CinemaPlayback.getBoundScreen();
        if (activeScreen == null || !activeScreen.equals(tile.getPos())) {
            return;
        }
        VideoPlayer.VideoFrame frame = CinemaPlayback.getVideoFrame();
        if (frame == null || frame.pixels == null) {
            return;
        }

        if (texture == null || textureWidth != frame.width || textureHeight != frame.height) {
            textureWidth = frame.width;
            textureHeight = frame.height;
            texture = new DynamicTexture(textureWidth, textureHeight);
            textureLocation = Minecraft.getMinecraft().getTextureManager()
                    .getDynamicTextureLocation("cinema_screen", texture);
            lastFrame = null;
        }

        if (frame != lastFrame) {
            System.arraycopy(frame.pixels, 0, texture.getTextureData(), 0, frame.pixels.length);
            texture.updateDynamicTexture();
            lastFrame = frame;
        }

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.disableLighting();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        bindTexture(textureLocation);
        drawScreenFace(2.0D / 16.0D - 0.001D, false);
        drawScreenFace(14.0D / 16.0D + 0.001D, true);
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
    }

    private void drawScreenFace(double z, boolean reverse) {
        // This rectangle aligns with the dark glass area in tv_front.png.
        double minX = 1.0D / 16.0D;
        double maxX = 15.0D / 16.0D;
        double minY = 4.25D / 16.0D;
        double maxY = 13.6D / 16.0D;

        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        if (!reverse) {
            buffer.pos(minX, minY, z).tex(0, 1).endVertex();
            buffer.pos(maxX, minY, z).tex(1, 1).endVertex();
            buffer.pos(maxX, maxY, z).tex(1, 0).endVertex();
            buffer.pos(minX, maxY, z).tex(0, 0).endVertex();
        } else {
            buffer.pos(maxX, minY, z).tex(0, 1).endVertex();
            buffer.pos(minX, minY, z).tex(1, 1).endVertex();
            buffer.pos(minX, maxY, z).tex(1, 0).endVertex();
            buffer.pos(maxX, maxY, z).tex(0, 0).endVertex();
        }
        Tessellator.getInstance().draw();
    }
}
