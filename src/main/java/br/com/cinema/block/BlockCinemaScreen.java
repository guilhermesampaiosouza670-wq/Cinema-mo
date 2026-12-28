package br.com.cinema.block;

import br.com.cinema.CinemaMod;
import br.com.cinema.tile.TileEntityCinemaScreen;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;

public class BlockCinemaScreen extends BlockContainer {
    public BlockCinemaScreen() {
        super(Material.ROCK);
        setRegistryName(CinemaMod.MODID, "cinema_screen");
        setTranslationKey(CinemaMod.MODID + ".cinema_screen");
        setCreativeTab(net.minecraft.creativetab.CreativeTabs.DECORATIONS);
        setHardness(2.0F);
        setResistance(8.0F);
        setHarvestLevel("pickaxe", 0);
        setLightLevel(0.05F);
    }

    @Override
    public TileEntity createNewTileEntity(World worldIn, int meta) {
        return new TileEntityCinemaScreen();
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state,
            EntityPlayer player, EnumHand hand, EnumFacing side,
            float hitX, float hitY, float hitZ) {
        if (hand != EnumHand.MAIN_HAND) {
            return true;
        }

        if (!world.isRemote) {
            TileEntity tile = world.getTileEntity(pos);
            if (tile instanceof TileEntityCinemaScreen
                    && !((TileEntityCinemaScreen) tile).isPowered()) {
                player.sendStatusMessage(new TextComponentString(
                        "A TV está desligada. Use o controle remoto para ligar."), true);
            } else {
                // Open the library even if a launcher failed to restore the tile entity.
                player.openGui(CinemaMod.INSTANCE, 1, world, pos.getX(), pos.getY(), pos.getZ());
            }
        }
        return true;
    }
}
