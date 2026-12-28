package br.com.cinema.gui;

import br.com.cinema.gui.client.GuiMediaLibrary;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class CinemaGuiHandler implements IGuiHandler {
    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world,
            int x, int y, int z) {
        return null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world,
            int x, int y, int z) {
        if (id == 1) {
            return new GuiMediaLibrary(new BlockPos(x, y, z));
        }
        return null;
    }
}
