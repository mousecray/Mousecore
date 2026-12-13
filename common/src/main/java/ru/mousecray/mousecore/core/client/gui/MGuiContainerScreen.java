/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.client.gui;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.log.MouseLogger;
import ru.mousecray.mousecore.core.client.gui.component.MGuiRenderHelper;
import ru.mousecray.mousecore.core.client.gui.container.MGuiAnchorPanel;
import ru.mousecray.mousecore.core.client.gui.control.base.MGuiBaseSlider;
import ru.mousecray.mousecore.core.client.gui.dim.GuiShape;
import ru.mousecray.mousecore.core.client.gui.dim.GuiVector;
import ru.mousecray.mousecore.core.client.gui.dim.layout.AnchorPos;
import ru.mousecray.mousecore.core.client.gui.dim.layout.GuiMargin;
import ru.mousecray.mousecore.core.client.gui.misc.FontSize;
import ru.mousecray.mousecore.core.client.gui.misc.cache.GuiCacheInitiator;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public abstract class MGuiContainerScreen<M extends AbstractContainerMenu> extends AbstractContainerScreen<M> {
    private final MGuiScreen guiDelegate;

    protected MGuiContainerScreen(
            M menu,
            Inventory playerInventory,
            Component title,
            String screenName,
            GuiVector guiDefaultSize,
            GuiVector guiDefaultBound,
            MouseLogger logger
    ) {
        super(menu, playerInventory, title);
        guiDelegate = new MGuiScreen(title, screenName, guiDefaultSize, guiDefaultBound, logger) {
            @Override
            public void initGui() {
                super.initGui();
                MGuiContainerScreen.this.initGui();
            }

            @Override
            protected void drawContent(GuiGraphics guiGraphics, float partialTicks, int mouseX, int mouseY) {
                MGuiContainerScreen.this.drawContent(guiGraphics, partialTicks, mouseX, mouseY);
            }

            @Override
            void registerChildWidget(AbstractWidget widget) {
                MGuiContainerScreen.this.addRenderableWidget(widget);
            }

            @Override
            protected void clearWidgets() {
                MGuiContainerScreen.this.clearWidgets();
            }

            @Override
            protected void closeGui() {
                MGuiContainerScreen.this.onClose();
            }
        };
    }

    @Override
    protected void init() {
        Minecraft mc = Objects.requireNonNull(minecraft);
        guiDelegate.init(mc, width, height);

        GuiShape contentShape = guiDelegate.guiContentShape;
        leftPos = (int) contentShape.x();
        topPos = (int) contentShape.y();
        imageWidth = Math.max(1, (int) contentShape.width());
        imageHeight = Math.max(1, (int) contentShape.height());
    }

    public void initGui()                                                                           { }

    protected void drawContent(GuiGraphics guiGraphics, float partialTicks, int mouseX, int mouseY) { }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        guiDelegate.drawGuiBackgroundLayer(guiGraphics, partialTick, mouseX, mouseY);
        RenderSystem.disableBlend();
    }

    @Override protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) { }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        MGuiRenderHelper.beginFrame();
        renderBackground(guiGraphics);

        RenderSystem.disableDepthTest();
        Minecraft       mc   = minecraft != null ? minecraft : Minecraft.getInstance();
        MGuiAnchorPanel root = guiDelegate.getRootPanel();
        if (root != null) root.dispatchDraw(guiGraphics, mc, mouseX, mouseY, partialTicks);
        RenderSystem.enableDepthTest();

        super.render(guiGraphics, mouseX, mouseY, partialTicks);

        PoseStack pose = guiGraphics.pose();
        pose.pushPose();
        pose.translate((float) leftPos, (float) topPos, 0.0F);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        Lighting.setupFor3DItems();
        drawContent(guiGraphics, partialTicks, mouseX, mouseY);
        pose.popPose();

        renderTooltip(guiGraphics, mouseX, mouseY);
        guiDelegate.renderDebugOverlay(guiGraphics, mc, mouseX, mouseY);
    }

    @Override
    public void containerTick() {
        super.containerTick();
        guiDelegate.tick();
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        guiDelegate.mouseMoved(mouseX, mouseY);
        super.mouseMoved(mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (guiDelegate.handleMouseClicked(mouseX, mouseY, button)) return true;
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (guiDelegate.handleMouseReleased(mouseX, mouseY, button)) return true;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (guiDelegate.mouseScrolled(mouseX, mouseY, delta)) return true;
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (guiDelegate.handleKeyPressed(keyCode, scanCode, modifiers)) return true;
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (guiDelegate.handleCharTyped(codePoint, modifiers)) return true;
        return super.charTyped(codePoint, modifiers);
    }

    protected void setBackground(ResourceLocation textures, GuiVector fullTextureSize, GuiShape backgroundShape) {
        guiDelegate.setBackground(textures, fullTextureSize, backgroundShape);
    }

    public <T extends MGuiTextField<T>> T addTextField(T field) { return guiDelegate.addTextField(field); }
    public <T extends MGuiTextField<T>> T addTextField(T field, @Nullable GuiMargin margin, @Nullable AnchorPos anchor, @Nullable GuiVector offset) {
        return guiDelegate.addTextField(field, margin, anchor, offset);
    }

    public <T extends MGuiLabel<T>> T addLabel(T label) { return guiDelegate.addLabel(label); }
    public <T extends MGuiLabel<T>> T addLabel(T label, @Nullable GuiMargin margin, @Nullable AnchorPos anchor, @Nullable GuiVector offset) {
        return guiDelegate.addLabel(label, margin, anchor, offset);
    }

    public <T extends MGuiBaseSlider<T>> T addSlider(T slider) { return guiDelegate.addSlider(slider); }
    public <T extends MGuiBaseSlider<T>> T addSlider(T slider, @Nullable GuiMargin margin, @Nullable AnchorPos anchor, @Nullable GuiVector offset) {
        return guiDelegate.addSlider(slider, margin, anchor, offset);
    }

    public <T extends MGuiButton<T>> T addButton(T button) { return guiDelegate.addButton(button); }
    public <T extends MGuiButton<T>> T addButton(T button, @Nullable GuiMargin margin, @Nullable AnchorPos anchor, @Nullable GuiVector offset) {
        return guiDelegate.addButton(button, margin, anchor, offset);
    }

    public <T extends MGuiPanel<T>> T addPanel(T panel) { return guiDelegate.addPanel(panel); }
    public <T extends MGuiPanel<T>> T addPanel(T panel, @Nullable GuiMargin margin, @Nullable AnchorPos anchor, @Nullable GuiVector offset) {
        return guiDelegate.addPanel(panel, margin, anchor, offset);
    }

    public <T extends MGuiScrollPanel<T>> T addPanel(T panel) { return guiDelegate.addPanel(panel); }
    public <T extends MGuiScrollPanel<T>> T addPanel(T panel, @Nullable GuiMargin margin, @Nullable AnchorPos anchor, @Nullable GuiVector offset) {
        return guiDelegate.addPanel(panel, margin, anchor, offset);
    }

    public <T extends MGuiElement<?>> T addChild(T element, @Nullable GuiMargin margin, @Nullable AnchorPos anchor, @Nullable GuiVector offset) {
        return guiDelegate.addChild(element, margin, anchor, offset);
    }

    @Nullable protected <T extends AbstractButton> T addButton(T button)                              { return guiDelegate.addButton(button); }
    public void addGlobalKeybind(int keyCode, Runnable action)                                        { guiDelegate.addGlobalKeybind(keyCode, action); }
    public void bake()                                                                                { guiDelegate.bake(); }

    public Font getFontRenderer()                                                                     { return guiDelegate.getFontRenderer(); }
    public FontSize getFontSize()                                                                     { return guiDelegate.getFontSize(); }
    public void setFontSize(FontSize fontSize)                                                        { guiDelegate.setFontSize(fontSize); }
    public void setFontRenderer(Font font)                                                            { guiDelegate.setFontRenderer(font); }
    public MouseLogger getLogger()                                                                    { return guiDelegate.getLogger(); }

    protected <D extends MGuiPanel<?>> GuiCacheInitiator<D> createCachedElement(String key)           { return guiDelegate.createCachedElement(key); }
    protected <D extends MGuiPanel<?>> GuiCacheInitiator<D> createCachedElement(String key, D parent) { return guiDelegate.createCachedElement(key, parent); }
}