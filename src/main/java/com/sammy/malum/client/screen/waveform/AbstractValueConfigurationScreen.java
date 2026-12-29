package com.sammy.malum.client.screen.waveform;

import com.mojang.blaze3d.platform.*;
import com.mojang.blaze3d.systems.*;
import com.sammy.malum.registry.client.MalumShaders;
import com.sammy.malum.registry.common.sound.*;
import net.minecraft.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.network.chat.*;
import net.minecraft.resources.*;
import net.minecraft.sounds.*;
import net.minecraft.util.*;
import net.minecraft.world.level.block.*;
import org.jetbrains.annotations.*;
import org.joml.Vector3f;
import org.lwjgl.glfw.*;
import org.lwjgl.opengl.*;
import team.lodestar.lodestone.modules.core.easing.Easing;
import team.lodestar.lodestone.modules.rendering.LodestoneMaterials;
import team.lodestar.lodestone.registry.client.*;
import team.lodestar.lodestone.modules.toolkit.blockentity.*;
import team.lodestar.lodestone.systems.rendering.builder.ScreenVFXBuilder;
import team.lodestar.lodestone.systems.rendering.builder.VFXBuilders;
import team.lodestar.lodestone.systems.rendering.shader.*;
import team.lodestar.lodestone.systems.rendering.wrapper.LodestoneBufferWrapper;

import java.text.*;
import java.util.function.*;

import static com.sammy.malum.MalumMod.*;

public abstract class AbstractValueConfigurationScreen extends Screen {

    protected static final Function<GuiGraphics, LodestoneBufferWrapper> TEXT_WRAPPER_FUNCTION = Util.memoize(guiGraphics -> new LodestoneBufferWrapper(LodestoneMaterials.ADDITIVE_TEXT, guiGraphics.bufferSource));

    protected static final DecimalFormat FORMAT = new DecimalFormat("0.##");

    protected static final ResourceLocation CONTAINER = malumPath("textures/gui/waveform_artifice/waveform_container.png");

    protected static final ResourceLocation DIAL = malumPath("textures/gui/waveform_artifice/waveform_dial.png");
    protected static final ResourceLocation DIAL_DISPLAY = malumPath("textures/gui/waveform_artifice/waveform_dial_display.png");

    protected static final ResourceLocation WINDOW = malumPath("textures/gui/waveform_artifice/waveform_window.png");

    protected static final ResourceLocation CONTROLLER = malumPath("textures/gui/waveform_artifice/redstone_controller.png");
    protected static final ResourceLocation WIRES_TOP = malumPath("textures/gui/waveform_artifice/wires_top.png");
    protected static final ResourceLocation WIRES_MIDDLE = malumPath("textures/gui/waveform_artifice/wires_middle.png");
    protected static final ResourceLocation WIRES_BOTTOM = malumPath("textures/gui/waveform_artifice/wires_bottom.png");

    protected static final ResourceLocation BUTTON = malumPath("textures/gui/waveform_artifice/selection_button.png");
    protected static final ResourceLocation BUTTON_ACTIVE = malumPath("textures/gui/waveform_artifice/selection_button_active.png");


    protected static final int DIAL_WIDTH = 128;
    protected static final int DIAL_HEIGHT = 48;

    protected static final int FUNCTIONAL_DIAL_WIDTH = 100;
    protected static final int FUNCTIONAL_DIAL_HEIGHT = 30;

    protected static final int WINDOW_WIDTH = 64;
    protected static final int WINDOW_HEIGHT = 32;


    protected static final int FADE_PADDING = 6;
    protected static final int GRADIENT_PADDING = 4;

    protected final int screenWidth;
    protected final int screenHeight;
    protected final int interfaceWidth;
    protected final int interfaceHeight;

    protected int guiLeft, guiTop, xCenter, yCenter, containerLeft, containerRight, containerTop, containerBottom, xContainerCenter, yContainerCenter;

    protected boolean isNaturalMovement;

    protected int ticksOpen = 0;

    public AbstractValueConfigurationScreen(Component component, int interfaceWidth, int interfaceHeight) {
        this(component, 80 + interfaceWidth, 40 + interfaceHeight, interfaceWidth, interfaceHeight);
    }

    public AbstractValueConfigurationScreen(Component component, int screenWidth, int screenHeight, int interfaceWidth, int interfaceHeight) {
        super(component);
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        this.interfaceWidth = interfaceWidth;
        this.interfaceHeight = interfaceHeight;
    }

    public static Component getTitleComponent(LodestoneBlockEntity blockEntity) {
        return getTitleComponent(blockEntity.getBlockState().getBlock());
    }

    public static Component getTitleComponent(Block block) {
        var id = BuiltInRegistries.BLOCK.getKey(block);
        return Component.translatable("malum.waveform_artifice." + id.getPath());
    }

    protected abstract void notifyServer(boolean isOpen);

    public abstract void updateMousePosition(double mouseX, double mouseY);

    protected abstract boolean hasChanged();

    public void updateMousePosition() {
        var window = minecraft.getWindow();
        double x = minecraft.mouseHandler.xpos() * window.getGuiScaledWidth() / window.getScreenWidth();
        double y = minecraft.mouseHandler.ypos() * window.getGuiScaledHeight() / window.getScreenHeight();
        updateMousePosition(x, y);
    }

    @Override
    protected void init() {
        guiLeft = (width - screenWidth) / 2;
        guiTop = (height - screenHeight) / 2;
        xCenter = guiLeft + screenWidth / 2;
        yCenter = guiTop + screenHeight / 2;
        containerLeft = xCenter - interfaceWidth / 2;
        containerRight = xCenter + interfaceWidth / 2;
        containerTop = guiTop + 20;
        containerBottom = containerTop + interfaceHeight;

        xContainerCenter = containerLeft + interfaceWidth / 2;
        yContainerCenter = containerTop + interfaceHeight / 2;
        notifyServer(true);
    }

    @Override
    public void tick() {
        super.tick();
        ticksOpen++;
        if (hasChanged()) {
            playSound(MalumBlockSoundEvents.WAVEFORM_CONFIG_DRAG);
        }
        if (ticksOpen % 20 == 0) {
            notifyServer(true);
        }
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        isNaturalMovement = true;
    }

    public static boolean isHovering(double mouseX, double mouseY, float posX, float posY, int width, int height) {
        return mouseX > posX && mouseX < posX + width && mouseY > posY && mouseY < posY + height;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        playSound(MalumBlockSoundEvents.WAVEFORM_CONFIG_CLICK);
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        isNaturalMovement = false;
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        float delta = Math.min(1, (ticksOpen + partialTick) / 5f);
        int fadeXStart = (int) (guiLeft + ((screenWidth) * (0.5f - delta / 2))) - FADE_PADDING;
        int fadeXEnd = (int) (guiLeft + ((screenWidth) * (0.5f + delta / 2))) + FADE_PADDING;
        int fadeYStart = guiTop - FADE_PADDING;
        int fadeYEnd = guiTop + screenHeight + FADE_PADDING;

        int a = ((int) (0x80 * delta) << 24);
        guiGraphics.fillGradient(fadeXStart, fadeYStart, fadeXEnd, fadeYEnd, 0x101010 | a, 0x101010 | a);

        guiGraphics.drawString(font, title, xCenter - font.width(title) / 2, guiTop, 0xdddddd, false);
    }

    @Override
    public void renderBackground(@NotNull GuiGraphics graphics, int pMouseX, int pMouseY, float pPartialTick) {
        int a = ((int) (0x50 * Math.min(1, (ticksOpen + pPartialTick) / 20f))) << 24;
        graphics.fillGradient(0, 0, this.width, this.height, 0x101010 | a, 0x101010 | a);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean keyReleased(int pKeyCode, int pScanCode, int pModifiers) {
        if (minecraft.options.keyUse.matches(pKeyCode, pScanCode)) {
            onClose();
            return true;
        }
        return super.keyReleased(pKeyCode, pScanCode, pModifiers);
    }

    @Override
    public boolean mouseReleased(double pMouseX, double pMouseY, int pButton) {
        if (minecraft.options.keyUse.matchesMouse(pButton)) {
            onClose();
            return true;
        }
        return super.mouseReleased(pMouseX, pMouseY, pButton);
    }

    @Override
    public void onClose() {
        notifyServer(false);
        super.onClose();
    }

    protected void setCursor(double mouseX, double mouseY) {
        var window = minecraft.getWindow();
        double guiScale = window.getGuiScale();
        GLFW.glfwSetCursorPos(window.getWindow(), mouseX * guiScale, mouseY * guiScale);
    }

    @SuppressWarnings("DataFlowIssue")
    public void playSound(Holder<SoundEvent> soundEvent) {
        var player = minecraft.player;
        var level = minecraft.level;
        float pitch = Easing.SINE_IN_OUT.asWeighedRandom(level.getRandom(), 0.9f, 1.1f);
        level.playSound(player, player.blockPosition(), soundEvent.value(), SoundSource.BLOCKS, 0.8f, pitch);
    }

    protected void renderGradientBackground(GuiGraphics graphics, int x, int y, int width, int height) {
        int startX = x - GRADIENT_PADDING;
        int startY = y - GRADIENT_PADDING;
        int endX = x + width + GRADIENT_PADDING;
        int endY = y + height + GRADIENT_PADDING;
        graphics.fillGradient(startX, startY, endX, endY, 0, 0xFF0F0306, 0xFF1A1314);
    }

    public int updateValue(int oldValue, int value, float step, int ceiling) {
        int newValue = value;
        assert minecraft != null;
        var window = minecraft.getWindow().getWindow();
        if (InputConstants.isKeyDown(window, 340) || InputConstants.isKeyDown(window, 344)) {
            float sub = value / step;
            if (oldValue > value) {
                newValue = Mth.floor(sub);
            } else {
                newValue = Mth.ceil(sub);
            }
            newValue = Mth.floor(newValue * step);
        }
        if (newValue > ceiling) {
            newValue = 1;
        } else if (newValue <= 0) {
            newValue = ceiling;
        }
        return newValue;
    }

    protected void renderTextWidget(GuiGraphics graphics, Component text, int x, int y, boolean powered, float pPartialTick) {
        int offset = powered ? 7 : 5;
        VFXBuilders.createScreen()
                .setTexture(BUTTON)
                .setUVWithWidth(powered ? 0 : 7, 16, 7, 12, 32)
                .setPositionWithWidth(x - offset, y, 7, 12)
                .blit(graphics.pose());
        renderRedstoneText(graphics, text, x - font.width(text) - offset, y + 1.5f, powered, pPartialTick);
    }

    public void renderContainer(GuiGraphics graphics, int x, int y, int width, int height) {
        var nineSlice = LodestoneShaders.MANUAL_NINE_SLICE.getShaderInstance();
        nineSlice.safeGetUniform("Size").set(width/16f,height/16f);

        var builder = VFXBuilders.createScreen()
                .setShader(nineSlice)
                .setTexture(CONTAINER)
                .setPositionWithWidth(x, y, width, height);

        builder.blit(graphics);

        nineSlice.applyUniformDefaults();
    }

    protected void renderRedstoneText(GuiGraphics guiGraphics, Component component, float x, float y, boolean isPowered, float partialTick) {
        var text = component.getString();

        guiGraphics.drawString(font, text, x - 1f, y, 0x80320A0A, false);
        guiGraphics.drawString(font, text, x + 1f, y, 0x50320A0A, false);
        guiGraphics.drawString(font, text, x, y - 1f, 0x50A31818, false);
        guiGraphics.drawString(font, text, x, y + 1f, 0x60320A0A, false);

        guiGraphics.drawString(font, text, x, y, 0xA31818, false);

        if (isPowered) {
            var offsets = getPulseOscillation(partialTick);
            int alpha = Mth.floor(255 * (0.4f + offsets.z * 0.3f));
            int base = (alpha << 24) | 0xE61919;
            int dim = base & 0xFFFFFF | (alpha / 3) << 24;
            int dimmer = base & 0xFFFFFF | (alpha / 6) << 24;

            var buffer = TEXT_WRAPPER_FUNCTION.apply(guiGraphics);
            RenderSystem.enableBlend();

            float xOffset = offsets.x;
            float yOffset = offsets.y;

            renderRedstoneText(guiGraphics, buffer, text, x, y, base);

            renderRedstoneText(guiGraphics, buffer, text, x + 1, y, dim);
            renderRedstoneText(guiGraphics, buffer, text, x - 1, y, dimmer);
            renderRedstoneText(guiGraphics, buffer, text, x, y + 1, dim);
            renderRedstoneText(guiGraphics, buffer, text, x, y - 1, dimmer);

            renderRedstoneText(guiGraphics, buffer, text, x + xOffset, y, dim);
            renderRedstoneText(guiGraphics, buffer, text, x - xOffset, y, dimmer);
            renderRedstoneText(guiGraphics, buffer, text, x, y + yOffset, dim);
            renderRedstoneText(guiGraphics, buffer, text, x, y - yOffset, dimmer);
            RenderSystem.defaultBlendFunc();
        }
    }

    private void renderRedstoneText(GuiGraphics guiGraphics, MultiBufferSource buffer, String text, float x, float y, int color) {
        var pose = guiGraphics.pose().last().pose();
        font.drawInBatch(text, x, y, color, false, pose, buffer, Font.DisplayMode.NORMAL, 0, 15728880);
    }

    protected void renderRedstoneTexture(GuiGraphics graphics, ResourceLocation texture, float partialTick, int x, int y, int width, int height, float oscillationDelta) {
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);

        var oscillation = MalumShaders.REDSTONE_OSCILLATION.getShaderInstance();

        oscillation.safeGetUniform("Width").set((float)width);
        oscillation.safeGetUniform("Height").set((float)height);
        oscillation.safeGetUniform("Speed").set(2000f);

        oscillation.safeGetUniform("XFrequency").set(8f);
        oscillation.safeGetUniform("YFrequency").set(64f);
        oscillation.safeGetUniform("XIntensity").set(0.025f);
        oscillation.safeGetUniform("YIntensity").set(0.25f);
        oscillation.safeGetUniform("OscillationFrequency").set(oscillationDelta);
        oscillation.safeGetUniform("OscillationPullRadius").set(0.25f);

        var builder = VFXBuilders.createScreen()
                .setPositionWithWidth(x, y, width, height)
                .setTexture(texture)
                .setShader(oscillation);
        builder.setAlpha(0.95f).blit(graphics);

        var offsets = getPulseOscillation(partialTick);
        float xOffset = offsets.x;
        float yOffset = offsets.y;
        float base = (0.3f + offsets.z * 0.2f);
        float dim = base / 3f;
        float dimmer = base / 6f;
        builder.setAlpha(base);

        builder.setAlpha(dim)
                .setOffset(1, 0).blit(graphics)
                .setOffset(0, 1).blit(graphics)
                .setOffset(xOffset, 0).blit(graphics)
                .setOffset(0, yOffset).blit(graphics);

        builder.setAlpha(dimmer)
                .setOffset(-1, 0).blit(graphics)
                .setOffset(0, -1).blit(graphics)
                .setOffset(-xOffset, 0).blit(graphics)
                .setOffset(0, -yOffset).blit(graphics);

        oscillation.applyUniformDefaults();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    protected Vector3f getPulseOscillation(float partialTick) {
        assert minecraft != null;
        assert minecraft.level != null;
        float gameTime = (minecraft.level.getGameTime() + partialTick);
        float rate = Mth.sin((gameTime / 10f) % 6.28f);
        float halfRate = Mth.sin((gameTime / 20f) % 6.28f);

        float xOffset = 1.25f * rate;
        float yOffset = 2f * rate;
        float alpha = Mth.abs(halfRate);
        return new Vector3f(xOffset, yOffset, alpha);
    }

    public void renderDial(GuiGraphics graphics, ResourceLocation texture, int x, int y) {
        ExtendedShaderInstance shaderInstance = LodestoneShaders.SCREEN_DISTORTED_TEXTURE.getShaderInstance();
        shaderInstance.safeGetUniform("YFrequency").set(10f);
        shaderInstance.safeGetUniform("XFrequency").set(10f);
        shaderInstance.safeGetUniform("Speed").set(400f);
        shaderInstance.safeGetUniform("Intensity").set(100f);

        ScreenVFXBuilder builder = VFXBuilders.createScreen()
                .setShader(shaderInstance)
                .setAlpha(0.9f)
                .setColor(0.7f, 0.1f, 0.1f);

        RenderSystem.enableBlend();
        RenderSystem.enableDepthTest();
        RenderSystem.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        renderDialTexture(graphics, builder, texture, x, y);
        builder.setAlpha(0.2f);
        shaderInstance.safeGetUniform("Speed").set(800f);
        renderDialTexture(graphics, builder, texture, x - 1, y);
        renderDialTexture(graphics, builder, texture, x + 1, y);
        renderDialTexture(graphics, builder, texture, x, y - 1);
        renderDialTexture(graphics, builder, texture, x, y + 1);
        shaderInstance.applyUniformDefaults();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.disableBlend();
    }

    public void renderDialOverlay(GuiGraphics graphics, ResourceLocation texture, int x, int y, int angle, float range, float alpha) {
        ExtendedShaderInstance shaderInstance = LodestoneShaders.RADIAL_DISTORTED_SCREEN_LIGHT.getShaderInstance();
        shaderInstance.safeGetUniform("YFrequency").set(10f);
        shaderInstance.safeGetUniform("XFrequency").set(10f);
        shaderInstance.safeGetUniform("Speed").set(400f);
        shaderInstance.safeGetUniform("Intensity").set(100f);
        shaderInstance.safeGetUniform("Angle").set(angle);
        shaderInstance.safeGetUniform("LightAngleRange").set(range);

        ScreenVFXBuilder builder = VFXBuilders.createScreen()
                .setShader(shaderInstance)
                .setAlpha(0.95f * alpha)
                .setColor(0.5f, 0.2f, 0.7f);

        RenderSystem.enableBlend();
        RenderSystem.enableDepthTest();
        RenderSystem.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        renderDialTexture(graphics, builder, texture, x, y);
        builder.setAlpha(0.6f * alpha);
        shaderInstance.safeGetUniform("Speed").set(800f);
        renderDialTexture(graphics, builder, texture, x - 1, y);
        renderDialTexture(graphics, builder, texture, x + 1, y);
        renderDialTexture(graphics, builder, texture, x, y - 1);
        renderDialTexture(graphics, builder, texture, x, y + 1);
        shaderInstance.applyUniformDefaults();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.disableBlend();
    }

    public void renderDialTexture(GuiGraphics graphics, ScreenVFXBuilder builder, ResourceLocation texture, int x, int y) {
        builder.setTexture(texture).setPositionWithWidth(x, y, interfaceWidth, interfaceHeight).blit(graphics.pose());
    }
}