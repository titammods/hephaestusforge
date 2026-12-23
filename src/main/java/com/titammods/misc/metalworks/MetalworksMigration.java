package com.titammods.misc.metalworks;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.titammods.TitamMods;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@EventBusSubscriber(modid = TitamMods.MODID, bus = EventBusSubscriber.Bus.MOD)
public class MetalworksMigration {

    public static final String OLD = "productivemetalworks";

    private static final Set<String> SPECIAL_FLUIDS = Set.of(
            "molten_amethyst", "molten_emerald", "molten_diamond", "molten_quartz", "molten_blaze");

    private static final List<String> FLUIDS = List.of(
            "molten_heavy_core", "molten_amethyst", "molten_glowstone", "molten_redstone", "molten_obsidian",
            "molten_glass", "molten_emerald", "molten_diamond", "molten_lapis", "molten_quartz", "molten_carbon",
            "molten_ender", "molten_ancient_debris", "molten_shulker_shell", "molten_blaze", "molten_slime",
            "molten_magma_cream", "molten_wax",
            "molten_iron", "molten_copper", "molten_gold", "molten_netherite",
            "molten_aluminum", "molten_lead", "molten_nickel", "molten_osmium", "molten_platinum", "molten_silver",
            "molten_tin", "molten_uranium", "molten_zinc", "molten_iridium",
            "molten_steel", "molten_invar", "molten_electrum", "molten_bronze", "molten_brass", "molten_enderium",
            "molten_lumium", "molten_signalum", "molten_constantan", "molten_refined_glowstone", "molten_refined_obsidian");

    private static final List<String> CASTS = List.of(
            "ingot_cast", "nugget_cast", "gem_cast", "gear_cast", "rod_cast", "plate_cast");

    public static final ResourceLocation LEGACY_FLUID_ID = ResourceLocation.fromNamespaceAndPath(TitamMods.MODID, "metalworks_fluid");

    public static final DataComponentType<LegacyFluid> LEGACY_FLUID = DataComponentType.<LegacyFluid>builder()
            .persistent(LegacyFluid.CODEC)
            .networkSynchronized(LegacyFluid.STREAM_CODEC)
            .build();

    public record LegacyFluid(FluidStack fluid) {
        public static final Codec<LegacyFluid> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                FluidStack.OPTIONAL_CODEC.fieldOf("fluid").forGetter(LegacyFluid::fluid)
        ).apply(instance, LegacyFluid::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, LegacyFluid> STREAM_CODEC =
                FluidStack.OPTIONAL_STREAM_CODEC.map(LegacyFluid::new, LegacyFluid::fluid);

        @Override
        public boolean equals(Object other) {
            return other instanceof LegacyFluid legacy && FluidStack.matches(fluid, legacy.fluid);
        }

        @Override
        public int hashCode() {
            return FluidStack.hashFluidAndComponents(fluid) * 31 + fluid.getAmount();
        }
    }

    @SubscribeEvent
    public static void onRegister(RegisterEvent event) {
        if (event.getRegistryKey().equals(Registries.BLOCK)) {
            alias(event.getRegistry(Registries.BLOCK), blocks());
        } else if (event.getRegistryKey().equals(Registries.ITEM)) {
            alias(event.getRegistry(Registries.ITEM), items());
        } else if (event.getRegistryKey().equals(Registries.FLUID)) {
            alias(event.getRegistry(Registries.FLUID), fluids());
        } else if (event.getRegistryKey().equals(Registries.DATA_COMPONENT_TYPE)) {
            event.register(Registries.DATA_COMPONENT_TYPE, LEGACY_FLUID_ID, () -> LEGACY_FLUID);
            alias(event.getRegistry(Registries.DATA_COMPONENT_TYPE), Map.of("fluid_stack", LEGACY_FLUID_ID.getPath()));
        }
    }

    private static <T> void alias(Registry<T> registry, Map<String, String> aliases) {
        if (registry == null) return;
        aliases.forEach((from, to) -> registry.addAlias(
                ResourceLocation.fromNamespaceAndPath(OLD, from),
                ResourceLocation.fromNamespaceAndPath(TitamMods.MODID, to)));
    }

    private static Map<String, String> structureBlocks() {
        Map<String, String> map = new LinkedHashMap<>();
        for (DyeColor color : DyeColor.values()) {
            String c = color.getSerializedName();
            map.put(c + "_foundry_controller", "smeltery_controller");
            map.put(c + "_foundry_drain", "seared_drain");
            map.put(c + "_foundry_tank", "seared_fuel_tank");
            map.put(c + "_foundry_capacitor", "seared_bricks");
            map.put(c + "_foundry_window", "seared_glass");
            map.put(c + "_fire_bricks", "seared_bricks");
        }
        map.put("foundry_tap", "seared_faucet");
        map.put("casting_basin", "seared_basin");
        map.put("casting_table", "seared_table");
        map.put("liquid_heating_coil", "seared_bricks");
        map.put("powered_heating_coil", "seared_bricks");
        map.put("high_powered_heating_coil", "seared_bricks");
        return map;
    }

    private static Map<String, String> blocks() {
        Map<String, String> map = structureBlocks();
        for (String fluid : FLUIDS) map.put(fluid, fluid + "_block");
        map.put("meat", "molten_meat_block");
        return map;
    }

    private static Map<String, String> items() {
        Map<String, String> map = structureBlocks();
        map.put("fire_brick", "forge_brick");
        for (String cast : CASTS) map.put(cast, cast);
        for (String fluid : FLUIDS) map.put(fluid + "_bucket", fluid + "_bucket");
        map.put("meat_bucket", "molten_meat_bucket");
        return map;
    }

    private static Map<String, String> fluids() {
        Map<String, String> map = new LinkedHashMap<>();
        for (String fluid : FLUIDS) {
            map.put(fluid, fluid);
            map.put("flowing_" + fluid, SPECIAL_FLUIDS.contains(fluid) ? fluid + "_flowing" : "flowing_" + fluid);
        }
        map.put("meat", "molten_meat");
        map.put("flowing_meat", "flowing_molten_meat");
        return map;
    }
}
