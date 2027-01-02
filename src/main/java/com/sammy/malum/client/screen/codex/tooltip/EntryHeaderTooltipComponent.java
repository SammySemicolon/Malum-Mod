package com.sammy.malum.client.screen.codex.tooltip;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import team.lodestar.lodestone.systems.rendering.builder.ScreenVFXBuilder;
import team.lodestar.lodestone.systems.rendering.builder.VFXBuilders;

import static com.sammy.malum.MalumMod.malumPath;

public class EntryHeaderTooltipComponent implements ClientTooltipComponent {

    public static final ResourceLocation CHAPTER_ICON = malumPath("icon/chapter");
    public static final ResourceLocation ENTRY_ICON = malumPath("icon/entry");

    private final String chapterNumeral;
    private final String entryNumeral;
    private final int color;

    public EntryHeaderTooltipComponent(String chapterNumeral, String entryNumeral, int color) {
        this.chapterNumeral = chapterNumeral;
        this.entryNumeral = entryNumeral;
        this.color = color;
    }

    @Override
    public int getHeight() {
        return 10;
    }

    @Override
    public int getWidth(Font font) {
        return 0;
    }

    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics guiGraphics) {
        renderIcons(font, guiGraphics, x, y);
    }

    private void renderIcons(Font font, GuiGraphics guiGraphics, int x, int y) {
        if (chapterNumeral != null) {
            renderIcon(guiGraphics, font, CHAPTER_ICON, chapterNumeral, x, y);
        }
        if (entryNumeral != null) {
            renderIcon(guiGraphics, font, ENTRY_ICON, entryNumeral, x+16, y);
        }
    }

    private void renderIcon(GuiGraphics guiGraphics, Font font, ResourceLocation texture, String numeral, int x, int y) {

        float r = (float)(color >> 16 & 0xFF) / 255.0F;
        float g = (float)(color >> 8 & 0xFF) / 255.0F;
        float b = (float)(color & 0xFF) / 255.0F;

        var builder = VFXBuilders.createScreen()
                .setShader(GameRenderer::getPositionTexColorShader)
                .setPositionWithWidth(x, y, 8, 8)
                .setSprite(texture);



        builder.setOffset(1, 1).setColor(r, g, b).multiplyColor(0.25f).blit(guiGraphics);
        builder.clearOffset().setColor(r, g, b).blit(guiGraphics);
        guiGraphics.drawString(font, numeral, x + 10, y, color);
//        return numeral.isEmpty() ? x + width : x + width + 2 + font.width(numeral);
    }
}
