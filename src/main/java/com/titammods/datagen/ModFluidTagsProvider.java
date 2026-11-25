package com.titammods.datagen;

import com.titammods.TitamMods;
import com.titammods.registry.HephaestusFluids;
import com.titammods.registry.fluids.MoltenFluidSet;
import com.titammods.setup.ModFluids;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.FluidTagsProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ModFluidTagsProvider extends FluidTagsProvider {

    public ModFluidTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, TitamMods.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        for (HephaestusFluids.Material mat : HephaestusFluids.Material.values()) {
            String path = "molten_" + mat.name;
            TagKey<Fluid> local = fTag(TitamMods.MODID, path);
            MoltenFluidSet set = HephaestusFluids.SETS.get(mat);
            if (mat.requiredMod == null && set != null) {
                tag(local).add(set.source.get()).add(set.flowing.get());
            } else {
                optional(local, Identifier.fromNamespaceAndPath(TitamMods.MODID, path));
                optional(local, Identifier.fromNamespaceAndPath(TitamMods.MODID, "flowing_" + path));
            }
            tag(fTag("c", commonName(mat, path))).addTag(local);
        }

        for (ModFluids.MoltenFluid fluid : List.of(
                ModFluids.MOLTEN_COBALT,
                ModFluids.MOLTEN_QUARTZ,
                ModFluids.MOLTEN_DIAMOND,
                ModFluids.MOLTEN_EMERALD,
                ModFluids.MOLTEN_AMETHYST,
                ModFluids.MOLTEN_BLAZE)) {
            String path = fluid.source.getId().getPath();
            TagKey<Fluid> local = fTag(TitamMods.MODID, path);
            tag(local).add(fluid.source.get()).add(fluid.flowing.get());
            tag(fTag("c", path)).addTag(local);
        }
    }

    private static String commonName(HephaestusFluids.Material mat, String path) {
        return switch (mat) {
            case SEARED_STONE -> "seared_stone";
            case SCORCHED_STONE -> "scorched_stone";
            case MOLTEN_ANCIENT_DEBRIS -> "molten_debris";
            default -> path;
        };
    }

    private void optional(TagKey<Fluid> tag, Identifier id) {
        this.getOrCreateRawBuilder(tag).addOptionalElement(id);
    }

    private static TagKey<Fluid> fTag(String namespace, String path) {
        return TagKey.create(Registries.FLUID, Identifier.fromNamespaceAndPath(namespace, path));
    }
}