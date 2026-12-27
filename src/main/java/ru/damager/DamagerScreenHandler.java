package ru.damager;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.math.BlockPos;

public class DamagerScreenHandler extends ScreenHandler {
    private final BlockPos blockPos;
    private final DamagerBlockEntity blockEntity;
    private final PropertyDelegate properties;

    // Client constructor: the block position is sent in the opening packet.
    public DamagerScreenHandler(int syncId, PlayerInventory playerInventory, BlockPos blockPos) {
        this(syncId, playerInventory, blockPos, null, new ArrayPropertyDelegate(2));
    }

    // Server constructor: properties are read directly from the block entity.
    public DamagerScreenHandler(int syncId, PlayerInventory playerInventory,
                                BlockPos blockPos, DamagerBlockEntity blockEntity) {
        this(syncId, playerInventory, blockPos, blockEntity, blockEntity);
    }

    private DamagerScreenHandler(int syncId, PlayerInventory playerInventory,
                                 BlockPos blockPos, DamagerBlockEntity blockEntity,
                                 PropertyDelegate properties) {
        super(DamagerMod.DAMAGER_SCREEN_HANDLER, syncId);
        this.blockPos = blockPos.toImmutable();
        this.blockEntity = blockEntity;
        this.properties = properties;
        addProperties(properties);
    }

    public boolean isActive() {
        return properties.get(0) != 0;
    }

    public int getRadius() {
        return properties.get(1);
    }

    @Override
    public boolean onButtonClick(PlayerEntity player, int id) {
        if (blockEntity == null || player.getWorld() != blockEntity.getWorld()) {
            return false;
        }
        if (player.squaredDistanceTo(
                blockPos.getX() + 0.5,
                blockPos.getY() + 0.5,
                blockPos.getZ() + 0.5
        ) > 64.0 || !player.getWorld().getBlockState(blockPos).isOf(DamagerMod.DAMAGER_BLOCK)) {
            return false;
        }

        switch (id) {
            case 0 -> blockEntity.setActive(!blockEntity.isActive());
            case 1 -> blockEntity.setRadius(blockEntity.getRadius() - 1);
            case 2 -> blockEntity.setRadius(blockEntity.getRadius() + 1);
            default -> {
                return false;
            }
        }
        sendContentUpdates();
        return true;
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return player.getWorld().getBlockState(blockPos).isOf(DamagerMod.DAMAGER_BLOCK)
                && player.squaredDistanceTo(
                    blockPos.getX() + 0.5,
                    blockPos.getY() + 0.5,
                    blockPos.getZ() + 0.5
                ) <= 64.0;
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int slot) {
        return ItemStack.EMPTY;
    }
}
