package com.titammods.setup;

import com.titammods.TitamMods;
import com.titammods.titamlib.fluid.FluidSet;
import com.titammods.titamlib.fluid.HotFluidType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class ModFluids {

    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, TitamMods.MODID);

    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(BuiltInRegistries.FLUID, TitamMods.MODID);

    public static final FluidSet.Registers REGISTERS =
            new FluidSet.Registers(FLUID_TYPES, FLUIDS, ModBlocks.BLOCKS, ModItems.ITEMS);

    public static final FluidSet MOLTEN_COBALT   = special("molten_cobalt",   0xFF7E8BC4);
    public static final FluidSet MOLTEN_QUARTZ   = special("molten_quartz",   0xFFE8DFD0);
    public static final FluidSet MOLTEN_DIAMOND  = special("molten_diamond",  0xFF4AEEEE);
    public static final FluidSet MOLTEN_EMERALD  = special("molten_emerald",  0xFF4AEE72);
    public static final FluidSet MOLTEN_AMETHYST = special("molten_amethyst", 0xFFB04AEE);
    public static final FluidSet MOLTEN_BLAZE    = special("molten_blaze",    0xFFFF8C00);

    private static FluidSet special(String name, int color) {
        return new FluidSet(REGISTERS, name, name + "_flowing", () -> new HotFluidType(
                HotFluidType.lavaLike()
                        .descriptionId("fluid." + TitamMods.MODID + "." + name)
                        .fallDistanceModifier(0F)
                        .canExtinguish(false)
                        .canConvertToSource(false)
                        .supportsBoating(false)
                        .temperature(1300)
                        .density(3000)
                        .viscosity(6000)
                        .lightLevel(15),
                color), 15);
    }

    public static FluidSet molten(String materialName, int color, int temperature) {
        String name = "molten_" + materialName;
        return new FluidSet(REGISTERS, name, "flowing_" + name, () -> new HotFluidType(
                HotFluidType.lavaLike()
                        .temperature(temperature)
                        .density(2000)
                        .viscosity(10000)
                        .lightLevel(10),
                color), 10);
    }
}
