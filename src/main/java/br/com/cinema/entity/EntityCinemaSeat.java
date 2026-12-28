package br.com.cinema.entity;

import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class EntityCinemaSeat extends Entity {
    public EntityCinemaSeat(World world) {
        super(world);
        setSize(0.08F, 0.08F);
        setInvisible(true);
        setNoGravity(true);
        noClip = true;
    }

    public EntityCinemaSeat(World world, BlockPos sofaPosition) {
        this(world);
        setPosition(sofaPosition.getX() + 0.5D,
                sofaPosition.getY() + 0.5D,
                sofaPosition.getZ() + 0.5D);
    }

    @Override
    protected void entityInit() {
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound compound) {
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound compound) {
    }

    @Override
    public double getMountedYOffset() {
        return 0.0D;
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!world.isRemote && ticksExisted > 1 && getPassengers().isEmpty()) {
            setDead();
        }
    }
}
