package br.com.cinema.proxy;

import br.com.cinema.client.ClientEvents;
import br.com.cinema.client.RenderCinemaScreen;
import br.com.cinema.entity.EntityCinemaSeat;
import br.com.cinema.tile.TileEntityCinemaScreen;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.RenderingRegistry;

public class ClientProxy extends CommonProxy {
    @Override
    public void preInit() {
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCinemaScreen.class,
                new RenderCinemaScreen());
        RenderingRegistry.registerEntityRenderingHandler(EntityCinemaSeat.class,
                manager -> new Render<EntityCinemaSeat>(manager) {
                    @Override
                    public void doRender(EntityCinemaSeat entity, double x, double y, double z,
                            float entityYaw, float partialTicks) {
                        // Invisible seat entity: it only supplies a mount point.
                    }

                    @Override
                    protected ResourceLocation getEntityTexture(EntityCinemaSeat entity) {
                        return null;
                    }
                });
        MinecraftForge.EVENT_BUS.register(new ClientEvents());
    }
}
