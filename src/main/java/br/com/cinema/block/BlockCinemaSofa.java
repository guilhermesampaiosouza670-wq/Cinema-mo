package br.com.cinema.block;

import br.com.cinema.CinemaMod;
import br.com.cinema.entity.EntityCinemaSeat;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockCinemaSofa extends Block {
    public BlockCinemaSofa() {
        super(Material.WOOD);
        setRegistryName(CinemaMod.MODID, "cinema_sofa");
        setTranslationKey(CinemaMod.MODID + ".cinema_sofa");
        setCreativeTab(net.minecraft.creativetab.CreativeTabs.DECORATIONS);
        setHardness(1.5F);
        setResistance(4.0F);
        setHarvestLevel("axe", 0);
        setLightOpacity(0);
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public void addCollisionBoxToList(IBlockState state, World worldIn, BlockPos pos,
            AxisAlignedBB entityBox, List<AxisAlignedBB> collidingBoxes,
            Entity entityIn, boolean isActualState) {
        Block.addCollisionBoxToList(pos, entityBox, collidingBoxes,
                new AxisAlignedBB(3 / 16.0D, 4 / 16.0D, 2 / 16.0D, 13 / 16.0D, 8 / 16.0D, 14 / 16.0D));
        Block.addCollisionBoxToList(pos, entityBox, collidingBoxes,
                new AxisAlignedBB(3 / 16.0D, 8 / 16.0D, 12 / 16.0D, 13 / 16.0D, 15 / 16.0D, 15 / 16.0D));
        Block.addCollisionBoxToList(pos, entityBox, collidingBoxes,
                new AxisAlignedBB(0.0D, 4 / 16.0D, 2 / 16.0D, 3 / 16.0D, 10 / 16.0D, 15 / 16.0D));
        Block.addCollisionBoxToList(pos, entityBox, collidingBoxes,
                new AxisAlignedBB(13 / 16.0D, 4 / 16.0D, 2 / 16.0D, 1.0D, 10 / 16.0D, 15 / 16.0D));
        Block.addCollisionBoxToList(pos, entityBox, collidingBoxes,
                new AxisAlignedBB(1 / 16.0D, 0.0D, 3 / 16.0D, 3 / 16.0D, 4 / 16.0D, 5 / 16.0D));
        Block.addCollisionBoxToList(pos, entityBox, collidingBoxes,
                new AxisAlignedBB(13 / 16.0D, 0.0D, 3 / 16.0D, 15 / 16.0D, 4 / 16.0D, 5 / 16.0D));
        Block.addCollisionBoxToList(pos, entityBox, collidingBoxes,
                new AxisAlignedBB(1 / 16.0D, 0.0D, 12 / 16.0D, 3 / 16.0D, 4 / 16.0D, 14 / 16.0D));
        Block.addCollisionBoxToList(pos, entityBox, collidingBoxes,
                new AxisAlignedBB(13 / 16.0D, 0.0D, 12 / 16.0D, 15 / 16.0D, 4 / 16.0D, 14 / 16.0D));
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state,
            EntityPlayer player, EnumHand hand, EnumFacing side,
            float hitX, float hitY, float hitZ) {
        if (player.isSpectator() || player.isRiding()) {
            return true;
        }
        if (!world.isRemote) {
            EntityCinemaSeat seat = new EntityCinemaSeat(world, pos);
            if (world.spawnEntity(seat)) {
                if (!player.startRiding(seat, true)) {
                    seat.setDead();
                }
            }
        }
        return true;
    }
}
