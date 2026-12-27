package ru.damager;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.function.Function;

public class DamagerMod implements ModInitializer {
    public static final String MOD_ID = "damagerblock";

    public static final Block DAMAGER_BLOCK = registerBlock(
        "damager_block",
        DamagerBlock::new,
        Block.Settings.create().strength(3.5f).requiresTool()
    );

    public static final BlockEntityType<DamagerBlockEntity> DAMAGER_BLOCK_ENTITY =
        Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            Identifier.of(MOD_ID, "damager_block"),
            FabricBlockEntityTypeBuilder.create(DamagerBlockEntity::new, DAMAGER_BLOCK).build()
        );

    public static final ExtendedScreenHandlerType<DamagerScreenHandler, BlockPos> DAMAGER_SCREEN_HANDLER =
        Registry.register(
            Registries.SCREEN_HANDLER,
            Identifier.of(MOD_ID, "damager"),
            new ExtendedScreenHandlerType<>(
                (syncId, inventory, pos) -> new DamagerScreenHandler(syncId, inventory, pos),
                BlockPos.PACKET_CODEC
            )
        );

    public static final Item DAMAGER_BLOCK_ITEM = registerBlockItem(
        "damager_block",
        DAMAGER_BLOCK
    );

    private static Block registerBlock(
        String name,
        Function<AbstractBlock.Settings, Block> factory,
        AbstractBlock.Settings settings
    ) {
        Identifier id = Identifier.of(MOD_ID, name);
        RegistryKey<Block> key = RegistryKey.of(RegistryKeys.BLOCK, id);
        Block block = factory.apply(settings.registryKey(key));
        return Registry.register(Registries.BLOCK, key, block);
    }

    private static Item registerBlockItem(String name, Block block) {
        Identifier id = Identifier.of(MOD_ID, name);
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
        Item.Settings settings = new Item.Settings()
            .useBlockPrefixedTranslationKey()
            .registryKey(key);
        return Registry.register(
            Registries.ITEM,
            key,
            new BlockItem(block, settings)
        );
    }

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL)
            .register(entries -> entries.add(DAMAGER_BLOCK_ITEM));
        System.out.println("[Damager Block] Loaded with interactive control menu!");
    }
}
