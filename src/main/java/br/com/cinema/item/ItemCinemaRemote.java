package br.com.cinema.item;

import br.com.cinema.CinemaMod;
import br.com.cinema.block.ModBlocks;
import br.com.cinema.tile.TileEntityCinemaScreen;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;

public class ItemCinemaRemote extends Item {
    public ItemCinemaRemote() {
        setRegistryName(CinemaMod.MODID, "tv_remote");
        setTranslationKey(CinemaMod.MODID + ".tv_remote");
        setCreativeTab(net.minecraft.creativetab.CreativeTabs.TOOLS);
        setMaxStackSize(1);
    }

    @Override
    public EnumActionResult onItemUseFirst(EntityPlayer player, World world, BlockPos pos,
            EnumFacing side, float hitX, float hitY, float hitZ, EnumHand hand) {
        if (hand != EnumHand.MAIN_HAND
                || world.getBlockState(pos).getBlock() != ModBlocks.CINEMA_SCREEN) {
            return EnumActionResult.PASS;
        }

        if (!world.isRemote) {
            TileEntity tile = world.getTileEntity(pos);
            if (tile instanceof TileEntityCinemaScreen && player.isSneaking()) {
                TileEntityCinemaScreen screen = (TileEntityCinemaScreen) tile;
                screen.setPowered(!screen.isPowered());
                player.sendStatusMessage(new TextComponentString(
                        screen.isPowered() ? "TV ligada." : "TV desligada."), true);
            } else if (tile instanceof TileEntityCinemaScreen
                    && !((TileEntityCinemaScreen) tile).isPowered()) {
                ((TileEntityCinemaScreen) tile).setPowered(true);
                player.sendStatusMessage(new TextComponentString("TV ligada."), true);
            } else {
                // A missing tile entity should not make the remote appear unresponsive.
                player.openGui(CinemaMod.INSTANCE, 1, world, pos.getX(), pos.getY(), pos.getZ());
            }
        }
        return EnumActionResult.SUCCESS;
    }
}
