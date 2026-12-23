package com.titammods.misc.metalworks;

import com.titammods.TitamMods;
import com.titammods.setup.ModBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.level.ChunkDataEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.fluids.FluidStack;

@EventBusSubscriber(modid = TitamMods.MODID)
public class MetalworksWorldConverter {

    private static final int PLAYER_CHECK_INTERVAL = 40;

    @SubscribeEvent
    public static void onChunkLoad(ChunkDataEvent.Load event) {
        if (ModList.get().isLoaded(MetalworksMigration.OLD)) return;
        CompoundTag data = event.getData();
        if (!data.contains("block_entities", Tag.TAG_LIST)) return;

        ChunkAccess chunk = event.getChunk();
        ListTag blockEntities = data.getList("block_entities", Tag.TAG_COMPOUND);
        for (int i = blockEntities.size() - 1; i >= 0; i--) {
            CompoundTag blockEntity = blockEntities.getCompound(i);
            MetalworksNbt.convertItems(blockEntity);
            if (!MetalworksNbt.isMetalworks(blockEntity)) continue;

            boolean basin = chunk.getBlockState(BlockEntity.getPosFromTag(blockEntity)).is(ModBlocks.SEARED_BASIN.get());
            CompoundTag translated = MetalworksNbt.translate(blockEntity, basin);
            if (translated == null) {
                blockEntities.remove(i);
            } else {
                MetalworksNbt.replaceContents(blockEntity, translated);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || player.tickCount % PLAYER_CHECK_INTERVAL != 0) return;
        HolderLookup.Provider registries = player.registryAccess();
        convertContainer(player.getInventory(), registries);
        convertContainer(player.getEnderChestInventory(), registries);
    }

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !(event.getEntity() instanceof ItemEntity itemEntity)) return;
        ItemStack stack = itemEntity.getItem();
        if (convertStack(stack, event.getLevel().registryAccess())) itemEntity.setItem(stack);
    }

    private static void convertContainer(Container container, HolderLookup.Provider registries) {
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            ItemStack stack = container.getItem(slot);
            if (convertStack(stack, registries)) container.setChanged();
        }
    }

    private static boolean convertStack(ItemStack stack, HolderLookup.Provider registries) {
        MetalworksMigration.LegacyFluid legacy = stack.get(MetalworksMigration.LEGACY_FLUID);
        if (legacy == null) return false;
        stack.remove(MetalworksMigration.LEGACY_FLUID);
        FluidStack fluid = legacy.fluid();
        if (!fluid.isEmpty() && !stack.has(DataComponents.BLOCK_ENTITY_DATA)) {
            CompoundTag fluidTag = (CompoundTag) fluid.save(registries);
            stack.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(MetalworksNbt.tankData(fluidTag)));
        }
        return true;
    }
}
