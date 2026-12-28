package br.com.cinema.client;

import br.com.cinema.media.CinemaPlayback;
import br.com.cinema.tile.TileEntityCinemaScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class ClientEvents {
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft minecraft = Minecraft.getMinecraft();
        BlockPos screenPosition = CinemaPlayback.getBoundScreen();
        if (screenPosition != null) {
            if (minecraft.world == null) {
                CinemaPlayback.stop();
                CinemaPlayback.bindScreen(null);
            } else {
                TileEntity tile = minecraft.world.getTileEntity(screenPosition);
                if (!(tile instanceof TileEntityCinemaScreen)
                        || !((TileEntityCinemaScreen) tile).isPowered()) {
                    CinemaPlayback.stop();
                    CinemaPlayback.bindScreen(null);
                }
            }
        }
        CinemaPlayback.update();
    }
}
