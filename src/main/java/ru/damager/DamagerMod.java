package ru.damager;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class DamagerMod implements ModInitializer {
    public static final String MOD_ID = "damagerblock";

    public static final Block DAMAGER_BLOCK = Registry.register(
        Registries.BLOCK,
        Identifier.of(MOD_ID, "damager_block"),
        new DamagerBlock(Block.Settings.create().strength(3.5f).requiresTool())
    );

    public static final Item DAMAGER_BLOCK_ITEM = Registry.register(
        Registries.ITEM,
        Identifier.of(MOD_ID, "damager_block"),
        new BlockItem(DAMAGER_BLOCK, new Item.Settings())
    );

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL)
            .register(entries -> entries.add(DAMAGER_BLOCK_ITEM));
        System.out.println("[Damager Block] Loaded!");
    }
}
