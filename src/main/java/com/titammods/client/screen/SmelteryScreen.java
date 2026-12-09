package com.titammods.client.screen;

import com.titammods.TitamMods;
import com.titammods.common.blockentities.SmelteryControllerBlockEntity;
import com.titammods.menu.SmelteryMenu;
import com.titammods.titamlib.fluid.FluidUnits;
import com.titammods.titamlib.tooltip.TooltipKey;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class SmelteryScreen extends AbstractContainerScreen<SmelteryMenu> {

    public static final Identifier BACKGROUND =
            Identifier.fromNamespaceAndPath(TitamMods.MODID, "textures/gui/heating_structure.png");
    private static final Identifier ENERGY_BAR = Identifier.fromNamespaceAndPath(TitamMods.MODID, "textures/gui/smeltery_energy.png");
    private static final int TEX = 256;

    private static final int SLOT_W     = 22;
    private static final int SLOT_H     = 18;
    private static final int HEAT_BAR_W = 4;
    private static final int MAX_VIS_ROWS = 8;

    public final SmelteryControllerBlockEntity blockEntity;

    private boolean shiftHeld     = false;
    private float   scrollProgress = 0f;
    private boolean isScrolling    = false;

    public SmelteryScreen(SmelteryMenu menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title);
        this.blockEntity = menu.blockEntity;
    }

    @Override
    protected void init() {
        try {
            var fH = AbstractContainerScreen.class.getDeclaredField("imageHeight");
            fH.setAccessible(true);
            fH.set(this, 220);
        } catch (Exception ignored) {}
        super.init();
        this.inventoryLabelY = 10000;
    }

    @SuppressWarnings("removal")
    private int totalSlots()  {
        return blockEntity != null ? blockEntity.itemHandler.getSlots() : 0;
    }
    private int getCols()     { return SmelteryMenu.calcColumns(totalSlots()); }
    private int getTotalRows(){ return (int) Math.ceil((double) totalSlots() / getCols()); }
    private int getVisRows()  { return Math.min(getTotalRows(), MAX_VIS_ROWS); }
    private int hasScroll()   { return getTotalRows() > MAX_VIS_ROWS ? 1 : 0; }

    private int panelW() { return getCols() * SLOT_W + 9; }

    private int panelH() {
        return 4 + 7 + getVisRows() * SLOT_H + 7;
    }

    private int panelX() {
        return this.leftPos - panelW() - 0;
    }

    private int panelY() {
        return this.topPos + 16;
    }

    private int slotsBaseX() {
        return this.leftPos - 22;
    }

    private int slotsBaseY() {
        return panelY() + 7 + 1;
    }

    @SuppressWarnings("removal")
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mx, int my, float partial) {
        super.extractBackground(graphics, mx, my, partial);
        int x = this.leftPos;
        int y = this.topPos;

        blit(graphics, x, y, 0, 0, 176, 220);

        int total   = totalSlots();
        int cols    = getCols();
        int visRows = getVisRows();
        int winSize = cols * visRows;
        int rowOff  = menu.getCurrentRowOffset();

        if (visRows > 0) {
            int pw = panelW(), ph = panelH();
            int px = panelX(), py = panelY();
            int bx = slotsBaseX(), by = slotsBaseY();

            drawDynamicBorder(graphics, px, py, pw, ph);

            int fullRows = Math.min(visRows, (int) Math.ceil((double) total / cols) - rowOff);
            for (int row = 0; row < fullRows; row++) {
                int slotsInRow = (row < fullRows - 1) ? cols
                        : Math.min(cols, total - (rowOff + row) * cols);
                int rowY = by + row * SLOT_H;
                for (int col = 0; col < slotsInRow; col++) {
                    blit(graphics, bx - col * SLOT_W, rowY, 0, 238, SLOT_W, SLOT_H);
                }
                for (int col = slotsInRow; col < cols; col++) {
                    blit(graphics, bx - col * SLOT_W, rowY, 22, 238, SLOT_W, SLOT_H);
                }

                for (int col = 0; col < slotsInRow; col++) {
                    int realIdx = (rowOff + row) * cols + col;
                    int slotX = bx - col * SLOT_W;
                    if (realIdx < blockEntity.meltingState.length) {
                        drawHeatBar(graphics,
                                slotX - HEAT_BAR_W + 1 - -4, rowY + 1,
                                realIdx);
                    }
                }
            }

            if (hasScroll() == 1) {
                int totalRows = getTotalRows();
                int tw = 6;
                int tx = px - tw - -8;
                int ty = py + 7, th = visRows * SLOT_H;
                graphics.fill(tx, ty, tx + tw, ty + th, 0xFF373737);
                graphics.fill(tx + 1, ty + 1, tx + tw - 1, ty + th - 1, 0xFF181818);
                int thumbH  = Math.max(10, th * visRows / totalRows);
                int travel  = th - thumbH;
                int hidden  = totalRows - visRows;
                int sly     = ty + (hidden > 0 ? Math.round(scrollProgress * travel) : 0);
                graphics.fill(tx + 1, sly,      tx + tw - 1, sly + thumbH, 0xFFC6C6C6);
                graphics.fill(tx + 1, sly,      tx + tw - 1, sly + 1,      0xFFFFFFFF);
                graphics.fill(tx + 1, sly,      tx + 2,      sly + thumbH, 0xFFFFFFFF);
                graphics.fill(tx + tw - 1, sly + 1, tx + tw, sly + thumbH, 0xFF555555);
                graphics.fill(tx + 2, sly + thumbH - 1, tx + tw - 1, sly + thumbH, 0xFF555555);
            }
        }

        List<FluidStack> fluids   = blockEntity.fluidTank.getFluids();
        int totalCap = blockEntity.fluidTank.getCapacity();
        int tankX = x + 8, tankY = y + 16, tankW = 106, tankH = 106;
        if (totalCap > 0 && !fluids.isEmpty()) {
            int[] heights = calcLiquidHeights(fluids, totalCap, tankH, 3);
            int cy = tankY + tankH;
            for (int i = 0; i < fluids.size(); i++) {
                cy -= heights[i];
                renderFluidLayer(graphics, fluids.get(i), tankX, cy, tankW, heights[i]);
            }
        }
        blit(graphics, tankX, tankY, 176, 0, 80, 106);

        if (blockEntity.energyCapacity > 0) {
            int fh   = 90;
            float pct = (float) blockEntity.energy / blockEntity.energyCapacity;
            int fh2  = blockEntity.energy > 0 ? Math.max(1, Math.round(pct * fh)) : 0;
            if (fh2 > 0)
                graphics.blit(RenderPipelines.GUI_TEXTURED, ENERGY_BAR, x + 152, y + 32 + fh - fh2,
                        0f, (float) (fh - fh2), 16, fh2, 16, 90);
        } else if (blockEntity.fuelCapacity > 0 && !blockEntity.currentFuel.isEmpty()) {
            int fh   = 90;
            float pct = (float) blockEntity.currentFuel.getAmount() / blockEntity.fuelCapacity;
            int fh2  = Math.max(1, Math.round(pct * fh));
            renderFluidLayer(graphics, blockEntity.currentFuel,
                    x + 152, y + 32 + fh - fh2, 16, fh2);
        }

        if (menu.bucketHandler.getStackInSlot(0).isEmpty())
            blit(graphics, x + 125, y + 46, 224, 186, 16, 16);

        if (mx >= x + 124 && mx < x + 142 && my >= y + 69 && my < y + 87)
            blit(graphics, x + 124, y + 69, 176, 202, 18, 18);
        blit(graphics, x + 125, y + 70, 176, 186, 16, 16);

        if (blockEntity.fuel > 0 && blockEntity.maxFuel > 0) {
            int fh2 = (int)(((float) blockEntity.fuel / blockEntity.maxFuel) * 14);
            blit(graphics, x + 153, y + 15 + (14 - fh2), 176, 136 + (14 - fh2), 14, fh2);
        }
    }

    @SuppressWarnings("removal")
    private void drawHeatBar(GuiGraphicsExtractor g, int x, int y, int realIdx) {
        if (realIdx >= blockEntity.meltingState.length) return;
        int state = blockEntity.meltingState[realIdx];
        int prog  = blockEntity.meltingProgress[realIdx];
        int max   = blockEntity.meltingTime[realIdx];

        if (state == 1) {
            blit(g, x, y, 185, 150, 3, 16);
        } else if (state == 2) {
            blit(g, x, y, 179, 150, 3, 16);
        } else if (state == 3) {
            blit(g, x, y, 182, 150, 3, 16);
        } else if (state == 0 && max > 0 && prog > 0) {
            int bh = (int)(((float) prog / max) * 16);
            blit(g, x, y + (16 - bh), 176, 150 + (16 - bh), 3, bh);
        }
    }

    private void drawDynamicBorder(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        g.fill(x + 7, y + 7, x + w, y + h - 7, 0xFFC6C6C6);
        blit(g, x, y,         0, 0,   7, 7);
        blit(g, x, y + h - 7, 0, 213, 7, 7);
        blit(g, x + 7, y,         7, 0,   w - 7, 7);
        blit(g, x + 7, y + h - 7, 7, 213, w - 7, 7);
        blit(g, x, y + 7, 0, 7, 7, h - 14);
    }

    @SuppressWarnings("removal")
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mx, int my, float partial) {
        super.extractRenderState(graphics, mx, my, partial);
        int x = this.leftPos;
        int y = this.topPos;

        if (mx >= x + 124 && mx < x + 142 && my >= y + 69 && my < y + 87)
            graphics.setComponentTooltipForNextFrame(font,
                    List.of(Component.translatable("gui.hephaestus.tank.bucket.auto.title")), mx, my);

        if (mx >= x + 8 && mx < x + 114 && my >= y + 16 && my < y + 122) {
            List<FluidStack> fluids = blockEntity.fluidTank.getFluids();
            int cap = blockEntity.fluidTank.getCapacity();
            if (cap > 0 && !fluids.isEmpty()) {
                int[] heights = calcLiquidHeights(fluids, cap, 106, 3);
                int cy = y + 122;
                boolean hit = false;
                for (int i = 0; i < fluids.size(); i++) {
                    cy -= heights[i];
                    if (my >= cy && my < cy + heights[i]) {
                        graphics.setComponentTooltipForNextFrame(font,
                                fluidTooltip(fluids.get(i), cap, shiftHeld), mx, my);
                        hit = true;
                        break;
                    }
                }
                if (!hit) {
                    int total = fluids.stream().mapToInt(FluidStack::getAmount).sum();
                    int free  = cap - total;
                    List<Component> tips = new ArrayList<>();
                    tips.add(Component.translatable("gui.hephaestus.tank_capacity", total, cap)
                            .withStyle(ChatFormatting.GRAY));
                    if (shiftHeld) {
                        tips.add(FluidUnits.breakdown(free).withStyle(ChatFormatting.DARK_GRAY));
                        tips.add(Component.translatable("gui.hephaestus.tank_free", free)
                                .withStyle(ChatFormatting.DARK_GRAY));
                    } else {
                        tips.add(TooltipKey.SHIFT.hint("gui.hephaestus.shift_hint").copy()
                                .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
                    }
                    graphics.setComponentTooltipForNextFrame(font, tips, mx, my);
                }
            } else if (cap > 0) {
                graphics.setComponentTooltipForNextFrame(font,
                        List.of(Component.translatable("gui.hephaestus.tank_capacity", 0, cap)
                                .withStyle(ChatFormatting.GRAY)), mx, my);
            }
        }

        if (mx >= x + 152 && mx < x + 168 && my >= y + 32 && my < y + 122) {
            List<Component> tips = new ArrayList<>();
            if (blockEntity.energyCapacity > 0) {
                tips.add(Component.translatable("gui.hephaestus.energy").withStyle(ChatFormatting.RED));
                tips.add(Component.translatable("gui.hephaestus.energy_amount",
                        blockEntity.energy, blockEntity.energyCapacity).withStyle(ChatFormatting.GRAY));
                if (blockEntity.fuel <= 0 && blockEntity.energy < SmelteryControllerBlockEntity.ENERGY_PER_FUEL)
                    tips.add(Component.translatable("gui.hephaestus.melting.no_fuel").withStyle(ChatFormatting.RED));
            } else if (blockEntity.fuelCapacity > 0) {
                if (!blockEntity.currentFuel.isEmpty()) {
                    tips.add(Component.translatable(blockEntity.currentFuel.getDescriptionId())
                            .withStyle(ChatFormatting.GOLD));
                    tips.add(Component.translatable("gui.hephaestus.fluid_amount",
                                    blockEntity.currentFuel.getAmount(), blockEntity.fuelCapacity)
                            .withStyle(ChatFormatting.GRAY));
                } else {
                    tips.add(Component.translatable("gui.hephaestus.melting.no_fuel")
                            .withStyle(ChatFormatting.RED));
                    tips.add(Component.translatable("gui.hephaestus.fluid_amount",
                            0, blockEntity.fuelCapacity).withStyle(ChatFormatting.GRAY));
                }
            } else {
                tips.add(Component.translatable("gui.hephaestus.melting.no_tank")
                        .withStyle(ChatFormatting.DARK_RED));
            }
            graphics.setComponentTooltipForNextFrame(font, tips, mx, my);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        int x = this.leftPos, y = this.topPos;

        if (hasScroll() == 1 && event.button() == 0) {
            int tw2 = 6; int tx = panelX() - tw2 - -8, ty = panelY() + 7, th = getVisRows() * SLOT_H;
            if (mx >= tx && mx < tx + 6 && my >= ty && my < ty + th) {
                isScrolling = true;
                updateScrollProgress(my);
                return true;
            }
        }

        int tankX = x + 8, tankY = y + 16, tankH = 106;
        if (event.button() == 0 && mx >= tankX && mx < tankX + 106 && my >= tankY && my < tankY + tankH) {
            List<FluidStack> fluids = blockEntity.fluidTank.getFluids();
            int cap = blockEntity.fluidTank.getCapacity();
            if (cap > 0 && fluids.size() > 1) {
                int[] heights = calcLiquidHeights(fluids, cap, tankH, 3);
                int cy = tankY + tankH;
                for (int i = 0; i < fluids.size(); i++) {
                    cy -= heights[i];
                    if (my >= cy && my < cy + heights[i]) {
                        Minecraft.getInstance().getConnection().send(
                                new net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket(
                                        new com.titammods.network.FluidClickPayload(blockEntity.getBlockPos(), i)));
                        Minecraft.getInstance().getSoundManager().play(
                                net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(
                                        net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0f));
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == 0) isScrolling = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (isScrolling) { updateScrollProgress(event.y()); return true; }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        int totalRows = getTotalRows();
        int visRows   = getVisRows();
        if (totalRows > visRows) {
            int hidden = totalRows - visRows;
            scrollProgress -= (float)(scrollY / hidden);
            scrollProgress = Math.max(0f, Math.min(scrollProgress, 1f));
            int row = Math.round(scrollProgress * hidden);
            syncScroll(row);
            return true;
        }
        return super.mouseScrolled(mx, my, scrollX, scrollY);
    }

    private void updateScrollProgress(double my) {
        int visRows   = getVisRows();
        int totalRows = getTotalRows();
        if (visRows == 0 || totalRows <= visRows) return;

        int ty     = panelY() + 7;
        int th     = visRows * SLOT_H;
        int thumbH = Math.max(10, th * visRows / totalRows);
        int travel = th - thumbH;

        scrollProgress = (float)(my - ty - thumbH / 2.0) / travel;
        scrollProgress = Math.max(0f, Math.min(scrollProgress, 1f));
        syncScroll(Math.round(scrollProgress * (totalRows - visRows)));
    }

    private void syncScroll(int row) {
        if (row != menu.getCurrentRowOffset()) {
            menu.updateScrollOffset(row);
            Minecraft.getInstance().getConnection().send(
                    new net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket(
                            new com.titammods.network.ScrollSyncPayload(row)));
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

    private void renderFluidLayer(GuiGraphicsExtractor graphics, FluidStack fluid,
                                  int x, int y, int width, int height) {
        if (fluid.isEmpty() || height <= 0) return;
        try {
            FluidState fs    = fluid.getFluid().defaultFluidState();
            var model        = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fs);
            TextureAtlasSprite sprite = model.stillMaterial().sprite();
            var tintSrc      = model.fluidTintSource();
            int r, g2, b, a;
            if (tintSrc != null) {
                int c = tintSrc.colorAsStack(fluid);
                a = (c >> 24 & 0xFF); if (a == 0) a = 210;
                r = (c >> 16) & 0xFF; g2 = (c >> 8) & 0xFF; b = c & 0xFF;
            } else if (fluid.getFluidType() instanceof com.titammods.titamlib.fluid.HotFluidType mft) {
                int c = mft.tintColor;
                a = (c >> 24 & 0xFF); if (a == 0) a = 210;
                r = (c >> 16) & 0xFF; g2 = (c >> 8) & 0xFF; b = c & 0xFF;
            } else if (fluid.is(net.minecraft.tags.FluidTags.LAVA)) {
                r = 0xFF; g2 = 0x66; b = 0x00; a = 210;
            } else {
                r = 0xAA; g2 = 0xAA; b = 0xAA; a = 210;
            }
            int argb = (a << 24) | (r << 16) | (g2 << 8) | b;
            int texW = Math.round(16f / (sprite.getU1() - sprite.getU0()));
            int texH = Math.round(16f / (sprite.getV1() - sprite.getV0()));
            float uPx = sprite.getU0() * texW, vPx = sprite.getV0() * texH;
            graphics.enableScissor(x, y, x + width, y + height);
            for (int ty = y; ty < y + height; ty += 16)
                for (int tx = x; tx < x + width; tx += 16)
                    graphics.blit(RenderPipelines.GUI_TEXTURED, sprite.atlasLocation(),
                            tx, ty, uPx, vPx, 16, 16, texW, texH, argb);
            graphics.disableScissor();
        } catch (Exception ignored) {
            graphics.fill(x, y, x + width, y + height, 0xD2FF6600);
        }
    }

    private List<Component> fluidTooltip(FluidStack fluid, int totalCap, boolean shift) {
        List<Component> tips = new ArrayList<>();
        tips.add(Component.translatable(fluid.getDescriptionId()).withStyle(ChatFormatting.GOLD));
        int amt = fluid.getAmount();
        if (shift) {
            tips.add(FluidUnits.breakdown(amt).withStyle(ChatFormatting.GRAY));
            tips.add(Component.translatable("gui.hephaestus.fluid_amount", amt, totalCap)
                    .withStyle(ChatFormatting.DARK_GRAY));
        } else {
            tips.add(Component.translatable("gui.hephaestus.fluid_amount", amt, totalCap)
                    .withStyle(ChatFormatting.GRAY));
            tips.add(TooltipKey.SHIFT.hint("gui.hephaestus.shift_hint").copy()
                    .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        }
        return tips;
    }

    public List<Rect2i> getSidePanelAreas() {
        if (getVisRows() <= 0) return List.of();
        return List.of(new Rect2i(panelX(), panelY(), panelW(), panelH()));
    }

    public @Nullable HoveredFluid getHoveredFluid(double mouseX, double mouseY) {
        if (blockEntity == null) return null;
        int tankX = leftPos + 8, tankY = topPos + 16, tankW = 106, tankH = 106;
        if (mouseX >= tankX && mouseX < tankX + tankW && mouseY >= tankY && mouseY < tankY + tankH) {
            List<FluidStack> fluids = blockEntity.fluidTank.getFluids();
            int cap = blockEntity.fluidTank.getCapacity();
            if (cap <= 0 || fluids.isEmpty()) return null;
            int[] heights = calcLiquidHeights(fluids, cap, tankH, 3);
            int currentY = tankY + tankH;
            for (int i = 0; i < fluids.size(); i++) {
                currentY -= heights[i];
                if (mouseY >= currentY && mouseY < currentY + heights[i]) {
                    return new HoveredFluid(fluids.get(i), tankX, currentY, tankW, heights[i]);
                }
            }
            return null;
        }
        if (isOverFuel(mouseX, mouseY) && blockEntity.energyCapacity <= 0 && !blockEntity.currentFuel.isEmpty()) {
            return new HoveredFluid(blockEntity.currentFuel, leftPos + 152, topPos + 32, 16, 90);
        }
        return null;
    }

    public @Nullable Rect2i getHoveredEnergyArea(double mouseX, double mouseY) {
        if (blockEntity == null || blockEntity.energyCapacity <= 0 || !isOverFuel(mouseX, mouseY)) return null;
        return new Rect2i(leftPos + 152, topPos + 32, 16, 90);
    }

    private boolean isOverFuel(double mouseX, double mouseY) {
        int fuelX = leftPos + 152, fuelY = topPos + 32;
        return mouseX >= fuelX && mouseX < fuelX + 16 && mouseY >= fuelY && mouseY < fuelY + 90;
    }

    private int[] calcLiquidHeights(List<FluidStack> fluids, int cap, int height, int min) {
        int[] h = new int[fluids.size()];
        int total = 0;
        for (int i = 0; i < fluids.size(); i++) {
            total += fluids.get(i).getAmount();
            h[i] = Math.max(min, (int) Math.ceil((float) fluids.get(i).getAmount() / cap * height));
        }
        if (total < cap) height -= min;
        int sum;
        do {
            sum = 0; int big = -1, bigI = 0;
            for (int i = 0; i < h.length; i++) { sum += h[i]; if (h[i] > big) { big = h[i]; bigI = i; } }
            if (sum > height && big > min) h[bigI]--;
            else if (sum > height) break;
        } while (sum > height);
        return h;
    }

    private void blit(GuiGraphicsExtractor g, int x, int y, int u, int v, int w, int h) {
        g.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, x, y, (float) u, (float) v, w, h, TEX, TEX);
    }
}