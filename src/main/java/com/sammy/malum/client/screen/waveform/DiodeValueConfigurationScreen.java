package com.sammy.malum.client.screen.waveform;

import com.sammy.malum.common.block.curiosities.artifice.RedstoneTimeIntervalType;
import com.sammy.malum.common.block.curiosities.artifice.waveform.*;
import com.sammy.malum.common.payloads.waveform.*;
import net.minecraft.client.gui.*;
import net.minecraft.network.chat.Component;
import net.minecraft.util.*;
import net.neoforged.neoforge.network.*;
import team.lodestar.lodestone.systems.rendering.builder.VFXBuilders;

import static com.sammy.malum.client.screen.codex.helper.CodexRenderHelper.renderTexture;
import static net.minecraft.util.FastColor.ARGB32.color;

public class DiodeValueConfigurationScreen extends AbstractValueConfigurationScreen {

    private static final int CONTAINER_WIDTH = 160;
    private static final int CONTAINER_HEIGHT = 80;

    private final WaveformDiodeBlockEntity diode;

    private RedstoneTimeIntervalType timeInterval;

    private int oldFrequency;
    private int frequency;

    private int dialLeft, dialTop, functionalDialLeft, functionalDialTop;
    private int windowLeft, windowTop;

    public DiodeValueConfigurationScreen(WaveformDiodeBlockEntity diode) {
        super(getTitleComponent(diode), CONTAINER_WIDTH, CONTAINER_HEIGHT);
        this.diode = diode;
        this.timeInterval = diode.type;
        this.frequency = diode.frequency;
    }

    @Override
    protected void init() {
        super.init();
        dialLeft = xContainerCenter - DIAL_WIDTH / 2;
        dialTop = yContainerCenter - DIAL_HEIGHT / 2;
        windowLeft = xContainerCenter - WINDOW_WIDTH / 2;
        windowTop = containerTop - WINDOW_HEIGHT / 2;
        functionalDialLeft = dialLeft + 14;
        functionalDialTop = dialTop + 9;
        updateMousePosition();
    }

    @Override
    protected void notifyServer(boolean isOpen) {
        PacketDistributor.sendToServer(new SpiritDiodeStateUpdatePayload(diode.getBlockPos(), isOpen, new SpiritDiodeConfigurationInfo(timeInterval, frequency)));
    }

    @Override
    public void updateMousePosition(double mouseX, double mouseY) {
        double newMouseX = functionalDialLeft + frequency;
        setCursor(newMouseX, mouseY);
    }

    @Override
    protected boolean hasChanged() {
        if (oldFrequency != frequency) {
            oldFrequency = frequency;
            return true;
        }
        return false;
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        if (isNaturalMovement) {
            if (isHovering(mouseX, mouseY, functionalDialLeft, functionalDialTop, FUNCTIONAL_DIAL_WIDTH, FUNCTIONAL_DIAL_HEIGHT)) {
                double xOffset = mouseX - functionalDialLeft;
                frequency = Mth.floor(xOffset) + 1;
            }
        }
        super.mouseMoved(mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        timeInterval = RedstoneTimeIntervalType.values()[(timeInterval.ordinal() + 1) % 3];
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        setFrequency(frequency + (scrollY > 0 ? 1 : -1));
        updateMousePosition(mouseX, mouseY);
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        for (int i = 0; i < 3; i++) {
            var guideText = Component.translatable("malum.waveform_artifice.guide." + i);
            int y = guiTop + screenHeight - 10 * (3 - i);
            guiGraphics.drawString(font, guideText, xCenter - font.width(guideText) / 2, y, 0xdddddd, false);
        }

        renderGradientBackground(guiGraphics, containerLeft, containerTop, CONTAINER_WIDTH, CONTAINER_HEIGHT);
//        renderDial(guiGraphics, dialLeft, dialTop);
//        for (int i = 0; i < 3; i++) {
//            var type = RedstoneTimeIntervalType.values()[i];
//            renderTextWidget(guiGraphics, type.getText(true), dialLeft - GRADIENT_PADDING, dialTop + 13 * i, type.equals(timeInterval), partialTick);
//        }

        renderContainer(guiGraphics, containerLeft, containerTop, CONTAINER_WIDTH, CONTAINER_HEIGHT);

        renderRedstoneControls(guiGraphics);
        renderDial(guiGraphics, partialTick);
        renderWindow(guiGraphics, partialTick);
    }

    public void setFrequency(int newFrequency) {
        frequency = updateValue(frequency, newFrequency, 5, 100);
    }

    public void renderRedstoneControls(GuiGraphics graphics) {
        int x = containerLeft -19, y = containerTop +4;

        var builder = VFXBuilders.createScreen();
        var wireTexture = switch (timeInterval) {
            case REDSTONE_TICK: yield WIRES_TOP;
            case SECOND: yield WIRES_MIDDLE;
            case MINUTE: yield WIRES_BOTTOM;
        };

        builder.setTexture(CONTROLLER).setPositionWithWidth(x, y, 19, 11).blit(graphics);
        builder.setTexture(wireTexture).setPositionWithWidth(x+1, y+11, 12, 20).blit(graphics);

        for (int i = 0; i < 3; i++) {
            boolean isSelected = timeInterval.ordinal() == i;
            int buttonX = x + 10;
            int buttonY = y + 11 + i * 7;
            var texture = isSelected ? BUTTON_ACTIVE : BUTTON;
            builder.setTexture(texture).setPositionWithWidth(buttonX, buttonY, 9, 7).blit(graphics);
        }
    }

    public void renderDial(GuiGraphics graphics, float partialTick) {
        int x = dialLeft, y = dialTop;
        VFXBuilders.createScreen()
                .setTexture(DIAL)
                .setPositionWithWidth(x, y, DIAL_WIDTH, DIAL_HEIGHT)
                .blit(graphics);
        float oscillationDelta = frequency / 100f;
        oscillationDelta = Mth.lerp(oscillationDelta, 0.1f, 0.9f);
        renderRedstoneTexture(graphics, DIAL_DISPLAY, partialTick, x, y, DIAL_WIDTH, DIAL_HEIGHT, oscillationDelta);
    }

    public void renderWindow(GuiGraphics graphics, float partialTick) {
        int x = windowLeft, y = windowTop;
        VFXBuilders.createScreen()
                .setTexture(WINDOW)
                .setPositionWithWidth(x, y, WINDOW_WIDTH, WINDOW_HEIGHT)
                .blit(graphics);

        var text = Component.literal(String.valueOf(frequency));

//        var type = RedstoneTimeIntervalType.values()[i];
//        renderTextWidget(graphics, type.getText(frequency), dialLeft - GRADIENT_PADDING, dialTop + 13 * i, type.equals(timeInterval), partialTick);

        renderRedstoneText(graphics, text, xContainerCenter + 0.5f - font.width(text) / 2f, containerTop + 0.5f - font.lineHeight / 2f, true, partialTick);
    }
}