package ru.damager;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

public class DamagerBlock extends Block {
    private static final int ATTACK_INTERVAL_TICKS = 20;
    private static final double RANGE = 2.0;

    public DamagerBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected void onBlockAdded(BlockState state, World world, BlockPos pos,
                                BlockState oldState, boolean notify) {
        super.onBlockAdded(state, world, pos, oldState, notify);
        if (world instanceof ServerWorld) {
            world.scheduleBlockTick(pos, this, ATTACK_INTERVAL_TICKS);
        }
    }

    @Override
    protected void scheduledTick(BlockState state, ServerWorld world,
                                 BlockPos pos, Random random) {
        Box area = new Box(pos).expand(RANGE).stretch(0.0, 0.5, 0.0);
        HostileEntity target = world.getEntitiesByClass(
            HostileEntity.class,
            area,
            entity -> entity.isAlive() && !entity.isRemoved()
        ).stream().min((a, b) -> Double.compare(
            a.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5),
            b.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5)
        )).orElse(null);

        if (target != null) {
            target.damage(world, world.getDamageSources().generic(), 4.0F);
            world.spawnParticles(
                ParticleTypes.CRIT,
                target.getX(), target.getBodyY(0.5), target.getZ(),
                5, 0.18, 0.2, 0.18, 0.02
            );
        }

        world.scheduleBlockTick(pos, this, ATTACK_INTERVAL_TICKS);
    }
}
