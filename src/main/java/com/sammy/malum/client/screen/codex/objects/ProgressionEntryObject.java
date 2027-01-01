package com.sammy.malum.client.screen.codex.objects;

import com.sammy.malum.client.screen.codex.chapters.BookChapter;
import com.mojang.blaze3d.vertex.*;
import com.sammy.malum.client.screen.codex.*;
import com.sammy.malum.client.screen.codex.display.gizmo.GizmoTooltipBuilder;
import com.sammy.malum.client.screen.codex.screens.progression.*;
import com.sammy.malum.registry.common.sound.*;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.*;
import team.lodestar.lodestone.modules.core.easing.Easing;
import team.lodestar.lodestone.modules.toolkit.tooltip.ClientTooltipComponentWrapper;
import team.lodestar.lodestone.modules.toolkit.util.StringUtils;

import static com.sammy.malum.MalumMod.malumPath;
import static com.sammy.malum.client.screen.codex.helper.CodexRenderHelper.renderTexture;

public class ProgressionEntryObject extends SelectableEntryObject<AbstractProgressionCodexScreen> {

    public static final int OBJECT_SPACING = 32;
    public static final ResourceLocation CHAPTER_ICON = malumPath("icon/chapter");
    public static final ResourceLocation ENTRY_ICON = malumPath("icon/entry");

    public final EntryWidgetDesign design;
    public BookChapter chapter;

    protected int oldOutlineVisibility;
    protected int outlineVisibility;

    public ProgressionEntryObject(PlacedBookEntry entry) {
        super(entry, 32, 32);
        design = entry.getDesign();
    }

    @Override
    public boolean isInView(AbstractProgressionCodexScreen screen) {
        int posX = getOffsetX() - 16;
        int posY = getOffsetY() - 16;
        return posX + 32 >= 0
                && posY + 32 >= 0
                && posX <= AbstractProgressionCodexScreen.BOOK_WIDTH
                && posY <= AbstractProgressionCodexScreen.BOOK_HEIGHT;
    }

    @Override
    public boolean isHovering(AbstractProgressionCodexScreen screen, double mouseX, double mouseY) {
        if (isInSubspace) {
            double bookX = mouseX - screen.getGuiLeft();
            double bookY = mouseY - screen.getGuiTop();
            boolean insideBook = bookX >= 0 && bookY >= 0
                    && bookX <= AbstractProgressionCodexScreen.BOOK_WIDTH
                    && bookY <= AbstractProgressionCodexScreen.BOOK_HEIGHT;
            int left = getOffsetX();
            int top = getOffsetY();
            return insideBook && mouseX > left && mouseX < left + width && mouseY > top && mouseY < top + height;
        }
        return super.isHovering(screen, mouseX, mouseY);
    }

    @Override
    public void tick(AbstractProgressionCodexScreen screen, double mouseX, double mouseY) {
        oldOutlineVisibility = outlineVisibility;
        if (isHoveredOver) {
            if (outlineVisibility == 6) {
                screen.playSound(MalumSoundEvents.ARCANA_ENTRY_HOVER, 0.2f, 1f);
            }
            if (outlineVisibility < 20) {
                outlineVisibility = Math.min(outlineVisibility + 2, 20);
            }
            return;
        }
        if (outlineVisibility == 15) {
            screen.playSound(MalumSoundEvents.ARCANA_ENTRY_UNHOVER, 0.1f, 0.75f);
        }
        if (outlineVisibility > 0) {
            outlineVisibility--;
        }
    }

    @Override
    public void applyTransforms(AbstractProgressionCodexScreen screen, PoseStack poseStack, int mouseX, int mouseY, float partialTicks) {
        float effectStrength = Mth.lerp(partialTicks, oldOutlineVisibility, outlineVisibility) / 20f;
        if (effectStrength > 0) {
            float offset = Easing.CIRC_OUT.ease(effectStrength) * 2;
            poseStack.translate(0, -offset, 0);
        }
    }

    @Override
    public void render(AbstractProgressionCodexScreen screen, GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        var poseStack = guiGraphics.pose();
        int left = getOffsetX();
        int top = getOffsetY();
        int centerX = getCenterX();
        int centerY = getCenterY();

        renderTexture(WIDGET_FADE_TEXTURE, poseStack, centerX - 29, centerY - 29, 0, 0, 58, 58);
        if (design != null) {
            float effectStrength = Mth.lerp(partialTicks, oldOutlineVisibility, outlineVisibility) / 20f;
            design.render(poseStack, left, top, effectStrength);
        }
        icon.render(screen, this, guiGraphics, centerX - 8, centerY - 8, mouseX, mouseY, partialTicks);
    }

    @Override
    public void addGizmoTooltip(GizmoTooltipBuilder builder) {
        String chapterNumeral = chapter != null ? StringUtils.intToRoman(chapter.getNumber()) : null;
        String entryNumeral = entry.hasContents() ? StringUtils.intToRoman(entry.number) : null;
        if (chapterNumeral != null || entryNumeral != null) {
            builder.addComponent(ClientTooltipComponentWrapper.wrap(new ClientTooltipComponent() {
                @Override
                public int getHeight() {
                    return 10;
                }

                @Override
                public int getWidth(Font font) {
                    return renderIcons(font, null, 0, 0);
                }

                @Override
                public void renderImage(Font font, int x, int y, GuiGraphics guiGraphics) {
                    renderIcons(font, guiGraphics, x, y);
                }

                private int renderIcons(Font font, GuiGraphics guiGraphics, int x, int y) {
                    int start = x;
                    if (chapterNumeral != null) {
                        x = renderTooltipIcon(font, guiGraphics, CHAPTER_ICON, 7, chapterNumeral, x, y) + 4;
                    }
                    if (entryNumeral != null) {
                        x = renderTooltipIcon(font, guiGraphics, ENTRY_ICON, 8, entryNumeral, x, y) + 4;
                    }
                    return x - start - 4;
                }
            }));
        }
        super.addGizmoTooltip(builder);
        entry.addBookmarks(builder::add);
    }

    private static int renderTooltipIcon(Font font, GuiGraphics guiGraphics, ResourceLocation sprite, int width, String numeral, int x, int y) {
        if (guiGraphics != null) {
            guiGraphics.blitSprite(sprite, x, y, width, 8);
            guiGraphics.drawString(font, numeral, x + width + 2, y, -1);
        }
        return numeral.isEmpty() ? x + width : x + width + 2 + font.width(numeral);
    }

    @Override
    public int getOffsetX() {
        return (int) (x * OBJECT_SPACING + xOffset);
    }

    @Override
    public int getOffsetY() {
        return (int) (y * OBJECT_SPACING + yOffset);
    }

    public int getCenterX() {
        return getOffsetX() + width / 2;
    }

    public int getCenterY() {
        return getOffsetY() + height / 2;
    }
}
