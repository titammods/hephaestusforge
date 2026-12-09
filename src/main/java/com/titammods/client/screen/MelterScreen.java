package com.titammods.client.screen;

import com.titammods.TitamMods;
import com.titammods.common.blockentities.SearedTankBlockEntity;
import com.titammods.menu.MelterMenu;
import com.titammods.titamlib.fluid.FluidUnits;
import com.titammods.titamlib.tooltip.TooltipKey;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

public class MelterScreen extends AbstractContainerScreen<MelterMenu> {

    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(TitamMods.MODID, "textures/gui/melter.png");
    private static final int TEX = 256;

    private boolean shiftHeld = false;

    public MelterScreen(MelterMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
    }

    @Override
    protected void init() {
        super.init();
        this.inventoryLabelY = 10000;
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
    }
    @SuppressWarnings("removal")
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        blit(graphics, x, y, 0, 0, imageWidth, imageHeight);

        if (getMenu().isBurning()) {
            int fireH = getMenu().getScaledFuel();
            blit(graphics, x + 152, y + 15 + 14 - fireH, 176, 136 + 14 - fireH, 14, fireH);
        }

        if (minecraft != null && minecraft.level != null) {
            BlockEntity below = minecraft.level.getBlockEntity(
                    getMenu().getBlockEntity().getBlockPos().below());
            if (below instanceof SearedTankBlockEntity fuelBE) {
                blit(graphics, x + 152, y + 31, 194, 52, 14, 38);
                FluidStack fuelFluid = fuelBE.getFluidTank().getFluid();
                if (!fuelFluid.isEmpty()) {
                    int fuelCap = fuelBE.getFluidTank().getCapacity();
                    int fuelH   = (int) (((float) fuelFluid.getAmount() / fuelCap) * 36);
                    if (fuelH > 0) {
                        drawFluidFill(graphics, x + 153, y + 32 + 36 - fuelH, 12, fuelH, fuelFluid);
                    }
                }
            }
        }

        for (int i = 0; i < 3; i++) {
            int state = getMenu().getState(i);
            if (state == 0) continue;

            int progressH = getMenu().getScaledProgress(i);
            int texX      = 176;

            if (state == 4) { texX = 179; progressH = 16; }
            else if (state == 3) { texX = 185; progressH = 16; }
            else if (state == 2) { texX = 182; progressH = 16; }

            if (progressH > 0) {
                blit(graphics, x + 18, y + 16 + (i * 18) + 16 - progressH,
                        texX, 150 + 16 - progressH, 3, progressH);
            }
        }

        int tankX = x + 90;
        int tankY = y + 16;
        FluidStack fluid = getMenu().getBlockEntity().tank.getFluid();

        if (!fluid.isEmpty()) {
            int fluidH = (int) ((fluid.getAmount() / (float) getMenu().getBlockEntity().tank.getCapacity()) * 52);
            if (fluidH > 0) {
                drawFluidFill(graphics, tankX, tankY + 52 - fluidH, 52, fluidH, fluid);
            }
        }
        blit(graphics, tankX, tankY, 176, 0, 52, 52);
    }
    @SuppressWarnings("removal")
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        int tankX = leftPos + 90;
        int tankY = topPos + 16;

        if (mouseX >= tankX && mouseX < tankX + 52 && mouseY >= tankY && mouseY < tankY + 52) {
            FluidStack fluid = getMenu().getBlockEntity().tank.getFluid();
            if (!fluid.isEmpty()) {
                int amount = fluid.getAmount();
                int cap    = getMenu().getBlockEntity().tank.getCapacity();
                List<Component> tooltip = new ArrayList<>();
                tooltip.add(fluid.getHoverName());
                tooltip.add(Component.translatable("gui.hephaestus.fluid_amount", amount, cap)
                        .withStyle(ChatFormatting.GRAY));
                if (shiftHeld) {
                    tooltip.add(FluidUnits.breakdown(amount).withStyle(ChatFormatting.DARK_GRAY));
                    int free = cap - amount;
                    tooltip.add(Component.translatable("gui.hephaestus.tank_free", free)
                            .withStyle(ChatFormatting.DARK_GRAY));
                } else {
                    tooltip.add(TooltipKey.SHIFT.hint("gui.hephaestus.shift_hint").copy()
                            .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
                }
                graphics.setComponentTooltipForNextFrame(this.font, tooltip, mouseX, mouseY);
            } else {
                graphics.setComponentTooltipForNextFrame(this.font,
                        List.of(Component.translatable("gui.hephaestus.tank_capacity",
                                        0, getMenu().getBlockEntity().tank.getCapacity())
                                .withStyle(ChatFormatting.GRAY)),
                        mouseX, mouseY);
            }
        }

        if (minecraft != null && minecraft.level != null) {
            BlockEntity below = minecraft.level.getBlockEntity(
                    getMenu().getBlockEntity().getBlockPos().below());
            if (below instanceof SearedTankBlockEntity fuelBE) {
                int fx = leftPos + 152, fy = topPos + 31;
                if (mouseX >= fx && mouseX < fx + 14 && mouseY >= fy && mouseY < fy + 38) {
                    FluidStack fuelFluid = fuelBE.getFluidTank().getFluid();
                    int fuelCap = fuelBE.getFluidTank().getCapacity();
                    List<Component> tips = new ArrayList<>();
                    if (!fuelFluid.isEmpty()) {
                        tips.add(Component.translatable(fuelFluid.getDescriptionId())
                                .withStyle(ChatFormatting.GOLD));
                        tips.add(Component.translatable("gui.hephaestus.fluid_amount",
                                fuelFluid.getAmount(), fuelCap).withStyle(ChatFormatting.GRAY));
                    } else {
                        tips.add(Component.translatable("gui.hephaestus.melting.no_fuel")
                                .withStyle(ChatFormatting.RED));
                        tips.add(Component.translatable("gui.hephaestus.fluid_amount", 0, fuelCap)
                                .withStyle(ChatFormatting.GRAY));
                    }
                    graphics.setComponentTooltipForNextFrame(this.font, tips, mouseX, mouseY);
                }
            }
        }
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_LEFT_SHIFT || event.key() == GLFW.GLFW_KEY_RIGHT_SHIFT)
            shiftHeld = true;
        return super.keyPressed(event);
    }

    @Override
    public boolean keyReleased(net.minecraft.client.input.KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_LEFT_SHIFT || event.key() == GLFW.GLFW_KEY_RIGHT_SHIFT)
            shiftHeld = false;
        return super.keyReleased(event);
    }

    private void blit(GuiGraphicsExtractor g, int x, int y, int u, int v, int w, int h) {
        g.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, (float) u, (float) v, w, h, TEX, TEX);
    }

    private void drawFluidFill(GuiGraphicsExtractor graphics, int x, int y, int w, int h, FluidStack fluid) {
        if (fluid.isEmpty() || w <= 0 || h <= 0) return;
        try {
            FluidState fs = fluid.getFluid().defaultFluidState();
            var fluidModel = Minecraft.getInstance().getModelManager()
                    .getFluidStateModelSet().get(fs);

            TextureAtlasSprite sprite = fluidModel.stillMaterial().sprite();

            var tintSrc = fluidModel.fluidTintSource();
            int r, g, b, a;
            if (tintSrc != null) {
                int color = tintSrc.colorAsStack(fluid);
                a = (color >> 24 & 0xFF); if (a == 0) a = 210;
                r = (color >> 16) & 0xFF;
                g = (color >>  8) & 0xFF;
                b =  color        & 0xFF;
            } else if (fluid.getFluidType() instanceof com.titammods.titamlib.fluid.HotFluidType mft) {
                int color = mft.tintColor;
                a = (color >> 24 & 0xFF); if (a == 0) a = 210;
                r = (color >> 16) & 0xFF;
                g = (color >>  8) & 0xFF;
                b =  color        & 0xFF;
            } else if (fluid.is(net.minecraft.tags.FluidTags.LAVA)) {
                r = 0xFF; g = 0x66; b = 0x00; a = 210;
            } else {
                r = 0xAA; g = 0xAA; b = 0xAA; a = 210;
            }

            int argb = (a << 24) | (r << 16) | (g << 8) | b;
            int texW = Math.round(16f / (sprite.getU1() - sprite.getU0()));
            int texH = Math.round(16f / (sprite.getV1() - sprite.getV0()));
            float uPx = sprite.getU0() * texW;
            float vPx = sprite.getV0() * texH;
            graphics.enableScissor(x, y, x + w, y + h);
            for (int ty = y; ty < y + h; ty += 16) {
                for (int tx = x; tx < x + w; tx += 16) {
                    graphics.blit(
                            net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                            sprite.atlasLocation(),
                            tx, ty, uPx, vPx, 16, 16, texW, texH, argb
                    );
                }
            }
            graphics.disableScissor();
        } catch (Exception e) {
            graphics.fill(x, y, x + w, y + h, 0xD23399FF);
        }
    }

    public @Nullable HoveredFluid getHoveredFluid(double mouseX, double mouseY) {
        int tankX = leftPos + 90, tankY = topPos + 16;
        if (mouseX >= tankX && mouseX < tankX + 52 && mouseY >= tankY && mouseY < tankY + 52) {
            FluidStack fluid = getMenu().getBlockEntity().tank.getFluid();
            return fluid.isEmpty() ? null : new HoveredFluid(fluid, tankX, tankY, 52, 52);
        }
        int fuelX = leftPos + 152, fuelY = topPos + 31;
        if (mouseX >= fuelX && mouseX < fuelX + 14 && mouseY >= fuelY && mouseY < fuelY + 38
                && minecraft != null && minecraft.level != null
                && minecraft.level.getBlockEntity(getMenu().getBlockEntity().getBlockPos().below()) instanceof SearedTankBlockEntity fuelBE) {
            FluidStack fuel = fuelBE.getFluidTank().getFluid();
            return fuel.isEmpty() ? null : new HoveredFluid(fuel.copy(), fuelX, fuelY, 14, 38);
        }
        return null;
    }

}