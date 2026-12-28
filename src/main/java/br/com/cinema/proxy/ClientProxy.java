package br.com.cinema.proxy;

import br.com.cinema.client.ClientEvents;
import br.com.cinema.client.RenderCinemaScreen;
import br.com.cinema.tile.TileEntityCinemaScreen;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;

public class ClientProxy extends CommonProxy {
    @Override
    public void preInit() {
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCinemaScreen.class,
                new RenderCinemaScreen());
        MinecraftForge.EVENT_BUS.register(new ClientEvents());
    }
}
