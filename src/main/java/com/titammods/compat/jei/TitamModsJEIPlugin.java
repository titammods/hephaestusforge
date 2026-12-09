package com.titammods.compat.jei;

import com.titammods.TitamMods;
import com.titammods.titamlib.client.ClientRecipes;
import com.titammods.setup.ModBlocks;
import com.titammods.setup.ModRecipes;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IModIngredientRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;

import java.util.List;

@JeiPlugin
public class TitamModsJEIPlugin implements IModPlugin {

    @SuppressWarnings("removal")
    public static final RecipeType<ModRecipes.AlloyRecipe> ALLOY_TYPE =
            RecipeType.create(TitamMods.MODID, "alloy", ModRecipes.AlloyRecipe.class);

    @SuppressWarnings("removal")
    public static final RecipeType<ModRecipes.MeltingRecipe> SMELTERY_TYPE =
            RecipeType.create(TitamMods.MODID, "smeltery_melting", ModRecipes.MeltingRecipe.class);

    @SuppressWarnings("removal")
    public static final RecipeType<ModRecipes.MeltingRecipe> MELTING_TYPE =
            RecipeType.create(TitamMods.MODID, "melting", ModRecipes.MeltingRecipe.class);

    @SuppressWarnings("removal")
    public static final RecipeType<ModRecipes.CastingTableRecipe> CASTING_TABLE_TYPE =
            RecipeType.create(TitamMods.MODID, "casting_table", ModRecipes.CastingTableRecipe.class);

    @SuppressWarnings("removal")
    public static final RecipeType<ModRecipes.CastingBasinRecipe> CASTING_BASIN_TYPE =
            RecipeType.create(TitamMods.MODID, "casting_basin", ModRecipes.CastingBasinRecipe.class);

    @SuppressWarnings("removal")
    public static final RecipeType<ModRecipes.EntityMeltingRecipe> ENTITY_MELTING_TYPE =
            RecipeType.create(TitamMods.MODID, "entity_melting", ModRecipes.EntityMeltingRecipe.class);

    @Override
    public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath(TitamMods.MODID, "jei_plugin");
    }

    @Override
    public void registerIngredients(IModIngredientRegistration registration) {
        registration.register(EnergyIngredient.TYPE, List.of(), new EnergyIngredientHelper(),
                new EnergyIngredientRenderer(16, 16), EnergyIngredient.CODEC);
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(
                new MelterCategory(gui),
                new CastingTableCategory(gui),
                new CastingBasinCategory(gui),
                new AlloyCategory(gui),
                new SmelteryCategory(gui),
                new EntityMeltingCategory(gui)
        );
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        RecipeMap recipes = java.util.Objects.requireNonNullElse(ClientRecipes.get(), RecipeMap.EMPTY);

        List<ModRecipes.MeltingRecipe> melting = recipes
                .byType(ModRecipes.MELTING_TYPE.get())
                .stream().map(RecipeHolder::value).toList();
        registration.addRecipes(MELTING_TYPE, melting);
        SmelteryCategory.updateEnergyTemperature(melting);

        List<ModRecipes.CastingTableRecipe> table = recipes
                .byType(ModRecipes.CASTING_TABLE_TYPE.get())
                .stream().map(RecipeHolder::value).toList();
        registration.addRecipes(CASTING_TABLE_TYPE, table);

        List<ModRecipes.CastingBasinRecipe> basin = recipes
                .byType(ModRecipes.CASTING_BASIN_TYPE.get())
                .stream().map(RecipeHolder::value).toList();
        registration.addRecipes(CASTING_BASIN_TYPE, basin);

        List<ModRecipes.AlloyRecipe> alloy = recipes
                .byType(ModRecipes.ALLOY_TYPE.get())
                .stream().map(RecipeHolder::value).toList();
        registration.addRecipes(ALLOY_TYPE, alloy);
        registration.addRecipes(SMELTERY_TYPE, melting);

        List<ModRecipes.EntityMeltingRecipe> entityMelting = recipes
                .byType(ModRecipes.ENTITY_MELTING_TYPE.get())
                .stream().map(RecipeHolder::value).toList();
        registration.addRecipes(ENTITY_MELTING_TYPE, entityMelting);
    }

    @SuppressWarnings("removal")
    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        HephaestusGuiHandlers.register(registration);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(
                new net.minecraft.world.item.ItemStack(ModBlocks.SEARED_MELTER.get()),
                MELTING_TYPE);
        registration.addRecipeCatalyst(
                new net.minecraft.world.item.ItemStack(ModBlocks.SEARED_TABLE.get()),
                CASTING_TABLE_TYPE);
        registration.addRecipeCatalyst(
                new net.minecraft.world.item.ItemStack(ModBlocks.SEARED_BASIN.get()),
                CASTING_BASIN_TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.SMELTERY_CONTROLLER.get()), ALLOY_TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.SMELTERY_CONTROLLER.get()), SMELTERY_TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.SMELTERY_CONTROLLER.get()), ENTITY_MELTING_TYPE);
    }
}