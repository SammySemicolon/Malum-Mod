package com.sammy.malum.client.screen.waveform;

import com.mojang.blaze3d.platform.*;
import com.mojang.blaze3d.systems.*;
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
import org.lwjgl.glfw.*;
import org.lwjgl.opengl.*;
import team.lodestar.lodestone.modules.core.easing.Easing;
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

    protected static final Function<GuiGraphics, LodestoneBufferWrapper> TEXT_WRAPPER_FUNCTION = Util.memoize(guiGraphics -> new LodestoneBufferWrapper(LodestoneRenderTypes.ADDITIVE_TEXT, guiGraphics.bufferSource));

    protected static final DecimalFormat FORMAT = new DecimalFormat("0.##");

    protected static final ResourceLocation CONTAINER = malumPath("textures/gui/waveform_artifice/waveform_container.png");
    protected static final ResourceLocation CONTROLLER = malumPath("textures/gui/waveform_artifice/redstone_controller.png");
    protected static final ResourceLocation BUTTON = malumPath("textures/gui/waveform_artifice/selection_button.png");
    protected static final ResourceLocation BUTTON_ACTIVE = malumPath("textures/gui/waveform_artifice/selection_button_active.png");

    protected static final int FADE_SIZE = 6;
    protected static final int GRADIENT_PADDING = 5;

    protected final int screenWidth;
    protected final int screenHeight;
    protected final int interfaceWidth;
    protected final int interfaceHeight;

    protected int guiLeft, guiTop, xCenter, yCenter, dialLeft, dialRight, dialTop, dialBottom, xDialCenter, yDialCenter;

    protected boolean disableMouse;

    protected int ticksOpen = 0;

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

    @Override
    protected void init() {
        guiLeft = (width - screenWidth) / 2;
        guiTop = (height - screenHeight) / 2;
        xCenter = guiLeft + screenWidth / 2;
        yCenter = guiTop + screenHeight / 2;
        dialLeft = xCenter - interfaceWidth / 2;
        dialRight = xCenter + interfaceWidth / 2;
        dialTop = guiTop + 20;
        dialBottom = dialTop + interfaceHeight;

        xDialCenter = dialLeft + interfaceWidth / 2;
        yDialCenter = dialTop + interfaceHeight / 2;
        notifyServer(true);
        Window window = minecraft.getWindow();
        double x = minecraft.mouseHandler.xpos() * window.getGuiScaledWidth() / window.getScreenWidth();
        double y = minecraft.mouseHandler.ypos() * window.getGuiScaledHeight() / window.getScreenHeight();
        updateMousePosition(x, y);
    }

    @SuppressWarnings("DataFlowIssue")
    public void playSound(Holder<SoundEvent> soundEvent) {
        var player = minecraft.player;
        var level = minecraft.level;
        float pitch = Easing.SINE_IN_OUT.asWeighedRandom(level.getRandom(), 0.9f, 1.1f);
        level.playSound(player, player.blockPosition(), soundEvent.value(), SoundSource.BLOCKS, 0.8f, pitch);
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
        disableMouse = false;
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
        disableMouse = true;
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        float delta = Math.min(1, (ticksOpen + partialTick) / 5f);
        int fadeXStart = (int) (guiLeft + ((screenWidth) * (0.5f - delta / 2))) - FADE_SIZE;
        int fadeXEnd = (int) (guiLeft + ((screenWidth) * (0.5f + delta / 2))) + FADE_SIZE;
        int fadeYStart = guiTop - FADE_SIZE;
        int fadeYEnd = guiTop + screenHeight + FADE_SIZE;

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
        double guiScale = minecraft.getWindow()
                .getGuiScale();
        GLFW.glfwSetCursorPos(minecraft.getWindow()
                .getWindow(), mouseX * guiScale, mouseY * guiScale);
    }

    protected void renderGradientBackground(GuiGraphics graphics, int x, int y, int width, int height) {
        int startX = x - GRADIENT_PADDING;
        int startY = y - GRADIENT_PADDING;
        int endX = x + width + GRADIENT_PADDING;
        int endY = y + height + GRADIENT_PADDING;
        graphics.fillGradient(startX, startY, endX, endY, 0, 0xFF0F0306, 0xFF1A1314);
    }

    protected void renderTextWidget(GuiGraphics graphics, Component text, int x, int y, boolean powered, float pPartialTick) {
        int offset = powered ? 7 : 5;
        VFXBuilders.createScreen()
                .setTexture(BUTTON)
                .setUVWithWidth(powered ? 0 : 7, 16, 7, 12, 32)
                .setPositionWithWidth(x - offset, y, 7, 12)
                .blit(graphics.pose());
        renderText(graphics, text, x - font.width(text) - offset, y + 1.5f, powered, pPartialTick);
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

//    public void renderWidgetTexture(GuiGraphics graphics, int x, int y, int u, int v, int width, int height) {
//        VFXBuilders.createScreen().setTexture(BUTTON)
//                .setPositionWithWidth(x, y, width, height)
//                .setUVWithWidth(u, v, width, height, 32)
//                .blit(graphics.pose());
//    }
//
//    public void renderWidgetTexture(GuiGraphics graphics, int x, int y, int u, int v, int xCoverage, int yCoverage, int width, int height) {
//        VFXBuilders.createScreen().setTexture(BUTTON)
//                .setPositionWithWidth(x, y, xCoverage, yCoverage)
//                .setUVWithWidth(u, v, width, height, 32)
//                .blit(graphics.pose());
//    }

    protected void renderText(GuiGraphics guiGraphics, Component component, float x, float y, boolean isPowered, float partialTick) {
        var text = component.getString();

        guiGraphics.drawString(font, text, x - 1f, y, 0x80320A0A, false);
        guiGraphics.drawString(font, text, x + 1f, y, 0x50320A0A, false);
        guiGraphics.drawString(font, text, x, y - 1f, 0x50A31818, false);
        guiGraphics.drawString(font, text, x, y + 1f, 0x60320A0A, false);

        guiGraphics.drawString(font, text, x, y, 0xA31818, false);

        if (isPowered) {
            float gameTime = (minecraft.level.getGameTime() + partialTick);
            int alpha = Mth.floor(255 * (0.4f + Mth.abs(0.3f * (Mth.sin((gameTime / 20f) % 6.28f)))));
            int base = (alpha << 24) | 0xE61919;
            int dim = base & 0xFFFFFF | (alpha / 3) << 24;
            int dimmer = base & 0xFFFFFF | (alpha / 6) << 24;

            var buffer = TEXT_WRAPPER_FUNCTION.apply(guiGraphics);
            RenderSystem.enableBlend();

            float offsetMultiplier = Mth.sin((gameTime / 10f) % 6.28f);
            float xOffset = 1.25f * offsetMultiplier;
            float yOffset = 2f * offsetMultiplier;

            renderText(guiGraphics, buffer, text, x, y, base);

            renderText(guiGraphics, buffer, text, x + 1, y, dim);
            renderText(guiGraphics, buffer, text, x - 1, y, dimmer);
            renderText(guiGraphics, buffer, text, x, y + 1, dim);
            renderText(guiGraphics, buffer, text, x, y - 1, dimmer);

            renderText(guiGraphics, buffer, text, x + xOffset, y, dim);
            renderText(guiGraphics, buffer, text, x - xOffset, y, dimmer);
            renderText(guiGraphics, buffer, text, x, y + yOffset, dim);
            renderText(guiGraphics, buffer, text, x, y - yOffset, dimmer);
            RenderSystem.defaultBlendFunc();
        }
    }

    private void renderText(GuiGraphics guiGraphics, MultiBufferSource buffer, String text, float x, float y, int color) {
        var pose = guiGraphics.pose().last().pose();
        font.drawInBatch(text, x, y, color, false, pose, buffer, Font.DisplayMode.NORMAL, 0, 15728880);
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