package ru.damager;

import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

public class DamagerBlockEntity extends BlockEntity
        implements ExtendedScreenHandlerFactory<BlockPos>, PropertyDelegate {

    private boolean active = true;
    private int radius = 4;

    public DamagerBlockEntity(BlockPos pos, BlockState state) {
        super(DamagerMod.DAMAGER_BLOCK_ENTITY, pos, state);
    }

    public boolean isActive() {
        return active;
    }

    public int getRadius() {
        return radius;
    }

    public void setActive(boolean active) {
        this.active = active;
        markDirty();
    }

    public void setRadius(int radius) {
        this.radius = MathHelper.clamp(radius, 2, 12);
        markDirty();
    }

    @Override
    public int get(int index) {
        return switch (index) {
            case 0 -> active ? 1 : 0;
            case 1 -> radius;
            default -> 0;
        };
    }

    @Override
    public void set(int index, int value) {
        switch (index) {
            case 0 -> active = value != 0;
            case 1 -> radius = MathHelper.clamp(value, 2, 12);
            default -> {
                return;
            }
        }
        markDirty();
    }

    @Override
    public int size() {
        return 2;
    }

    @Override
    protected void readData(ReadView view) {
        super.readData(view);
        active = view.getBoolean("Active", true);
        radius = MathHelper.clamp(view.getInt("Radius", 4), 2, 12);
    }

    @Override
    protected void writeData(WriteView view) {
        super.writeData(view);
        view.putBoolean("Active", active);
        view.putInt("Radius", radius);
    }

    @Override
    public Text getDisplayName() {
        return Text.literal("Блок Дамагер");
    }

    @Override
    public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
        return new DamagerScreenHandler(syncId, playerInventory, this.pos, this);
    }

    @Override
    public BlockPos getScreenOpeningData(ServerPlayerEntity player) {
        return this.pos;
    }
}
