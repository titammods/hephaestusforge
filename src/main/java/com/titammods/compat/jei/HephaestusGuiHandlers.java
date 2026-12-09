package com.titammods.compat.jei;

import com.titammods.client.screen.HoveredFluid;
import com.titammods.client.screen.MelterScreen;
import com.titammods.client.screen.SmelteryScreen;
import mezz.jei.api.gui.builder.IClickableIngredientFactory;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.runtime.IClickableIngredient;
import net.minecraft.client.renderer.Rect2i;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class HephaestusGuiHandlers {

    private HephaestusGuiHandlers() {}

    public static void register(IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(SmelteryScreen.class, new IGuiContainerHandler<SmelteryScreen>() {
            @Override
            public List<Rect2i> getGuiExtraAreas(SmelteryScreen screen) {
                return screen.getSidePanelAreas();
            }

            @Override
            public Optional<? extends IClickableIngredient<?>> getClickableIngredientUnderMouse(
                    IClickableIngredientFactory factory, SmelteryScreen screen, double mouseX, double mouseY) {
                Rect2i energy = screen.getHoveredEnergyArea(mouseX, mouseY);
                if (energy != null) {
                    return factory.createBuilder(EnergyIngredient.TYPE, EnergyIngredient.FUEL).buildWithArea(energy);
                }
                return clickableFluid(factory, screen.getHoveredFluid(mouseX, mouseY));
            }
        });

        registration.addGuiContainerHandler(MelterScreen.class, new IGuiContainerHandler<MelterScreen>() {
            @Override
            public Optional<? extends IClickableIngredient<?>> getClickableIngredientUnderMouse(
                    IClickableIngredientFactory factory, MelterScreen screen, double mouseX, double mouseY) {
                return clickableFluid(factory, screen.getHoveredFluid(mouseX, mouseY));
            }
        });
    }

    private static Optional<? extends IClickableIngredient<?>> clickableFluid(IClickableIngredientFactory factory,
                                                                             @Nullable HoveredFluid hovered) {
        if (hovered == null || hovered.fluid().isEmpty()) return Optional.empty();
        return factory.createBuilder(NeoForgeTypes.FLUID_STACK, hovered.fluid().copy())
                .buildWithArea(hovered.x(), hovered.y(), hovered.width(), hovered.height());
    }
}
