package ru.damager;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

public class DamagerBlock extends BlockWithEntity {
    private static final int ATTACK_INTERVAL_TICKS = 20;
    private static final MapCodec<DamagerBlock> CODEC = createCodec(DamagerBlock::new);

    public DamagerBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() {
        return CODEC;
    }

    @Override
    public DamagerBlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new DamagerBlockEntity(pos, state);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos,
                                 PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient && world.getBlockEntity(pos) instanceof DamagerBlockEntity damager) {
            player.openHandledScreen(damager);
        }
        return ActionResult.SUCCESS;
    }

    @Override
    protected void onBlockAdded(BlockState state, World world, BlockPos pos,
                                BlockState oldState, boolean notify) {
        super.onBlockAdded(state, world, pos, oldState, notify);
        if (!world.isClient && oldState.getBlock() != this) {
            world.scheduleBlockTick(pos, this, ATTACK_INTERVAL_TICKS);
        }
    }

    @Override
    protected void scheduledTick(BlockState state, ServerWorld world,
                                 BlockPos pos, Random random) {
        if (world.getBlockEntity(pos) instanceof DamagerBlockEntity damager && damager.isActive()) {
            double range = damager.getRadius();
            Box area = new Box(pos).expand(range).stretch(0.0, 0.5, 0.0);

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
        }

        world.scheduleBlockTick(pos, this, ATTACK_INTERVAL_TICKS);
    }
}
