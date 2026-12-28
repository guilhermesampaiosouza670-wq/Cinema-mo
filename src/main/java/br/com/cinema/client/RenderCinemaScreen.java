package br.com.cinema.client;

import br.com.cinema.media.CinemaPlayback;
import br.com.cinema.tile.TileEntityCinemaScreen;
import java.awt.image.BufferedImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderCinemaScreen extends TileEntitySpecialRenderer<TileEntityCinemaScreen> {
    private DynamicTexture texture;
    private ResourceLocation textureLocation;
    private BufferedImage lastFrame;
    private int textureWidth;
    private int textureHeight;

    @Override
    public void render(TileEntityCinemaScreen tile, double x, double y, double z,
            float partialTicks, int destroyStage, float alpha) {
        BufferedImage frame = CinemaPlayback.getVideoFrame();
        if (frame == null || tile == null) {
            return;
        }

        if (texture == null || textureWidth != frame.getWidth()
                || textureHeight != frame.getHeight()) {
            textureWidth = frame.getWidth();
            textureHeight = frame.getHeight();
            texture = new DynamicTexture(textureWidth, textureHeight);
            textureLocation = Minecraft.getMinecraft().getTextureManager()
                    .getDynamicTextureLocation("cinema_screen", texture);
            lastFrame = null;
        }

        if (frame != lastFrame) {
            frame.getRGB(0, 0, textureWidth, textureHeight,
                    texture.getTextureData(), 0, textureWidth);
            texture.updateDynamicTexture();
            lastFrame = frame;
        }

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.disableLighting();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        bindTexture(textureLocation);
        drawFace(0.002D, false);
        drawFace(0.998D, true);
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
    }

    private void drawFace(double z, boolean reverse) {
        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        if (!reverse) {
            buffer.pos(0, 0, z).tex(0, 1).endVertex();
            buffer.pos(1, 0, z).tex(1, 1).endVertex();
            buffer.pos(1, 1, z).tex(1, 0).endVertex();
            buffer.pos(0, 1, z).tex(0, 0).endVertex();
        } else {
            buffer.pos(1, 0, z).tex(0, 1).endVertex();
            buffer.pos(0, 0, z).tex(1, 1).endVertex();
            buffer.pos(0, 1, z).tex(1, 0).endVertex();
            buffer.pos(1, 1, z).tex(0, 0).endVertex();
        }
        Tessellator.getInstance().draw();
    }
}
