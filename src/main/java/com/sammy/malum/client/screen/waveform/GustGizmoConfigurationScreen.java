package com.sammy.malum.client.screen.waveform;

import com.mojang.blaze3d.platform.*;
import com.sammy.malum.common.block.curiosities.artifice.elemental.aerial.GustIgniterBlock;
import com.sammy.malum.common.block.curiosities.artifice.elemental.aerial.GustIgniterBlockEntity;
import com.sammy.malum.common.block.curiosities.artifice.elemental.aerial.WindTunnelBlockEntity;
import com.sammy.malum.common.block.curiosities.artifice.elemental.ElementalArtificeUpdateData;
import com.sammy.malum.common.payloads.block.waveform.GustGizmoStateUpdatePayload;
import com.sammy.malum.core.handlers.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.network.chat.*;
import net.minecraft.network.chat.contents.*;
import net.minecraft.resources.*;
import net.minecraft.util.*;
import net.neoforged.neoforge.network.*;
import team.lodestar.lodestone.modules.toolkit.blockentity.*;
import team.lodestar.lodestone.modules.core.easing.Easing;

import static com.sammy.malum.MalumMod.malumPath;

public class GustGizmoConfigurationScreen extends AbstractValueConfigurationScreen {

    private static final int DIAL_WIDTH = 32;
    private static final int DIAL_HEIGHT = 64;

    protected static final ResourceLocation DIAL_TEXTURE = malumPath("textures/gui/waveform_artifice/gust_gizmo_configuration_dial.png");
    protected static final ResourceLocation DIAL_OVERLAY = malumPath("textures/gui/waveform_artifice/gust_gizmo_configuration_dial_overlay.png");

    private final GustIgniterBlockEntity gustIgniter;

    private float displayedStrength;
    private int oldStrength, strength;
    private boolean modified;

    public GustGizmoConfigurationScreen(GustIgniterBlockEntity gustIgniter, boolean isTunnel) {
        super(getTitleComponent(gustIgniter), 180+DIAL_WIDTH, 60+DIAL_HEIGHT, DIAL_WIDTH, DIAL_HEIGHT);
        this.gustIgniter = gustIgniter;
        this.strength = gustIgniter.getStateData().getStrength();
        this.modified = gustIgniter.getStateData().isModified();
    }

    @Override
    protected void init() {
        super.init();
        updateMousePosition();
    }

    public static Component getTitleComponent(LodestoneBlockEntity blockEntity) {
        if (blockEntity instanceof GustIgniterBlockEntity igniter) {
            var igniterPos = igniter.getBlockPos();
            var facing = igniter.getBlockState().getValue(GustIgniterBlock.FACING);
            var tunnelPos = igniterPos.relative(facing);
            if (igniter.getLevel().getBlockEntity(tunnelPos) instanceof WindTunnelBlockEntity tunnel) {
                return AbstractValueConfigurationScreen.getTitleComponent(tunnel);
            }
        }
        return AbstractValueConfigurationScreen.getTitleComponent(blockEntity);
    }

    @Override
    protected void notifyServer(boolean isOpen) {
        PacketDistributor.sendToServer(new GustGizmoStateUpdatePayload(gustIgniter.getBlockPos(), new ElementalArtificeUpdateData(strength, modified, isOpen)));
    }

    @Override
    public void updateMousePosition(double mouseX, double mouseY) {
        double newMouseX = Mth.clamp(mouseX, containerLeft, containerRight);
        double newMouseY = containerBottom - strength * 2;
        setCursor(newMouseX, newMouseY);
    }

    @Override
    protected boolean hasChanged() {
        if (oldStrength != strength) {
            oldStrength = strength;
            return true;
        }
        return false;
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        if (isNaturalMovement) {
            if (isHovering(mouseX, mouseY, containerLeft, containerTop, DIAL_WIDTH, DIAL_HEIGHT)) {
                double offsetY = (containerBottom - mouseY) / 2;
                strength = clampStrength(Mth.ceil(offsetY));
            }
        }
        super.mouseMoved(mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        modified = !modified;
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        strength = clampStrength(strength+(scrollY > 0 ? 1 : -1));
        updateMousePosition(mouseX, mouseY);
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        for (int i = 0; i < 3; i++) {
            Component guideText = Component.translatable("malum.waveform_artifice.guide." + i);
            int y = guiTop + screenHeight - 10 * (3 - i);
            guiGraphics.drawString(font, guideText, xCenter - font.width(guideText) / 2, y, 0xdddddd, false);
        }
        for (int i = 0; i < 2; i++) {
            boolean isModified = i == 1;
            Component text = getModeText(isModified);
            renderTextWidget(guiGraphics, text, containerLeft - GRADIENT_PADDING, containerTop + 13 * i, isModified == modified, partialTick);
        }

        renderGradientBackground(guiGraphics, containerLeft, containerTop, DIAL_WIDTH, DIAL_HEIGHT);
        renderDial(guiGraphics, containerLeft, containerTop);
        renderContainer(guiGraphics, containerLeft, containerTop, DIAL_WIDTH, DIAL_HEIGHT);
        var text = Component.literal(FORMAT.format(strength));
        renderRedstoneText(guiGraphics, text, xContainerCenter + 0.5f - font.width(text) / 2f, yContainerCenter + 0.5f - font.lineHeight / 2f, true, partialTick);
    }

    @Override
    public void tick() {
        displayedStrength = Mth.lerp(0.1f, displayedStrength, strength);
        super.tick();
    }

    public void renderDial(GuiGraphics graphics, int x, int y) {
        renderDial(graphics, DIAL_TEXTURE, x, y);
        float delta = displayedStrength / WindTunnelHandler.MAX_STRENGTH;
        float range = Easing.QUAD_IN.lerp(delta, 90f, 270f);
        float alpha = Easing.EXPO_IN_OUT.lerp(delta, 0.25f, 1f);
        renderDialOverlay(graphics, DIAL_TEXTURE, x, y, 0, range, alpha);
    }

    public int clampStrength(int strength) {
        int newStrength = strength;
        if (InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), 340) || InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), 344)) {
            if (oldStrength > strength) {
                newStrength = Mth.floor((strength / 4f)) * 4;
            } else {
                newStrength = Mth.ceil((strength / 4f)) * 4;
            }
        }
        int min = 1;
        int max = Mth.floor(WindTunnelHandler.MAX_STRENGTH);
        return Mth.clamp(newStrength, min, max);
    }

    public Component getModeText(boolean isModified) {
        if (title.getContents() instanceof TranslatableContents contents) {
            return Component.translatable(contents.getKey() + "." + (isModified ? "alt" : "default"));
        }
        throw new IllegalArgumentException();
    }
}