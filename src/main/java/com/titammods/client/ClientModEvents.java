package com.titammods.client;

import com.titammods.TitamMods;
import com.titammods.common.blockentities.render.SearedTankRenderer;
import com.titammods.registry.HephaestusFluids;
import com.titammods.setup.ModBlockEntities;
import com.titammods.setup.ModMenus;
import com.titammods.setup.ModFluids;
import com.titammods.titamlib.client.FluidModels;
import com.titammods.titamlib.fluid.FluidSet;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.resources.Identifier;
import com.titammods.common.blockentities.render.MelterRenderer;
import com.titammods.common.blockentities.render.SearedTankItemRenderer;
import com.titammods.common.blockentities.render.FaucetRenderer;
import com.titammods.common.blockentities.render.TableRenderer;
import com.titammods.common.blockentities.render.BasinRenderer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import com.titammods.client.model.FluidTextureModel;
import net.neoforged.neoforge.client.event.RegisterBlockStateModels;
import com.titammods.common.blockentities.render.SmelteryControllerRenderer;

public class ClientModEvents {

    private static final FluidModel.Unbaked MOLTEN_METAL_MODEL = FluidModels.tinted(
            Identifier.fromNamespaceAndPath(TitamMods.MODID, "fluid/liquid/molten_metal"),
            Identifier.fromNamespaceAndPath(TitamMods.MODID, "fluid/liquid/molten_metal_flow"));

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ClientModEvents::onRegisterFluidModels);
        modEventBus.addListener(ClientModEvents::onClientSetup);
        modEventBus.addListener(ClientModEvents::onRegisterSpecialModelRenderer);
        modEventBus.addListener(ClientModEvents::onRegisterMenuScreens);
        modEventBus.addListener(ClientModEvents::onRegisterBlockStateModels);
    }

    private static void onRegisterFluidModels(RegisterFluidModelsEvent event) {
        for (HephaestusFluids.Material mat : HephaestusFluids.Material.values()) {
            FluidSet set = HephaestusFluids.SETS.get(mat);
            if (set == null) continue;
            if (mat.texture != null) {
                FluidModels.register(event, set, Identifier.fromNamespaceAndPath(TitamMods.MODID, mat.texture));
            } else {
                FluidModels.register(event, MOLTEN_METAL_MODEL, set);
            }
        }
        FluidModels.register(event, ModFluids.MOLTEN_COBALT,   id("fluid/molten/ore/cobalt"));
        FluidModels.register(event, ModFluids.MOLTEN_QUARTZ,   id("fluid/molten/ore/quartz"));
        FluidModels.register(event, ModFluids.MOLTEN_DIAMOND,  id("fluid/molten/ore/diamond"));
        FluidModels.register(event, ModFluids.MOLTEN_EMERALD,  id("fluid/molten/ore/emerald"));
        FluidModels.register(event, ModFluids.MOLTEN_AMETHYST, id("fluid/molten/ore/amethyst"));
        FluidModels.register(event, ModFluids.MOLTEN_BLAZE,    id("fluid/molten/blaze"));
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(TitamMods.MODID, path);
    }

    private static void onRegisterSpecialModelRenderer(RegisterSpecialModelRendererEvent event) {
        var unbaked = new SearedTankItemRenderer.Unbaked();
        event.register(SearedTankItemRenderer.RENDERER_ID, unbaked.type());
    }

    private static void onRegisterBlockStateModels(RegisterBlockStateModels event) {
        event.registerModel(FluidTextureModel.ID, FluidTextureModel.Unbaked.CODEC);
    }

    private static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.MELTER_MENU.get(), com.titammods.client.screen.MelterScreen::new);
        event.register(ModMenus.SMELTERY_MENU.get(), com.titammods.client.screen.SmelteryScreen::new);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() ->
                BlockEntityRenderers.register(
                        ModBlockEntities.SEARED_TANK.get(),
                        SearedTankRenderer::new)
        );
        BlockEntityRenderers.register(ModBlockEntities.SMELTERY_CONTROLLER.get(), SmelteryControllerRenderer::new);
        event.enqueueWork(() ->
                BlockEntityRenderers.register(
                        ModBlockEntities.MELTER.get(),
                        MelterRenderer::new)
        );
        event.enqueueWork(() ->
                BlockEntityRenderers.register(
                        ModBlockEntities.FAUCET.get(),
                        FaucetRenderer::new)
        );
        event.enqueueWork(() ->
                BlockEntityRenderers.register(
                        ModBlockEntities.TABLE.get(),
                        TableRenderer::new)
        );
        event.enqueueWork(() ->
                BlockEntityRenderers.register(
                        ModBlockEntities.BASIN.get(),
                        BasinRenderer::new)
        );

        if (com.titammods.TitamMods.hasConflict) {
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(ClientModEvents::showErrorScreen);
        }
    }
    public static void showErrorScreen(net.neoforged.neoforge.client.event.ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof net.minecraft.client.gui.screens.TitleScreen) {
            net.minecraft.client.Minecraft.getInstance().setScreen(
                    new net.minecraft.client.gui.screens.ConfirmScreen(
                            ignored -> net.minecraft.client.Minecraft.getInstance().stop(),
                            net.minecraft.network.chat.Component
                                    .translatable("gui.hephaestus.conflict.title"),
                            net.minecraft.network.chat.Component
                                    .translatable("gui.hephaestus.conflict.description")
                    )
            );
        }
    }

}