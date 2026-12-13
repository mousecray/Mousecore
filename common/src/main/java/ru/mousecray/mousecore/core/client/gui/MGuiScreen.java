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
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.glfw.GLFW;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.log.ConsoleColor;
import ru.mousecray.mousecore.api.log.LogPrefixes;
import ru.mousecray.mousecore.api.log.MouseLogger;
import ru.mousecray.mousecore.core.client.gui.component.MGuiDebugRenderer;
import ru.mousecray.mousecore.core.client.gui.component.MGuiRenderHelper;
import ru.mousecray.mousecore.core.client.gui.component.state.MGuiElementState;
import ru.mousecray.mousecore.core.client.gui.container.MGuiAnchorPanel;
import ru.mousecray.mousecore.core.client.gui.control.base.MGuiBaseSlider;
import ru.mousecray.mousecore.core.client.gui.dim.GuiShape;
import ru.mousecray.mousecore.core.client.gui.dim.GuiVector;
import ru.mousecray.mousecore.core.client.gui.dim.layout.AnchorPos;
import ru.mousecray.mousecore.core.client.gui.dim.layout.GuiMargin;
import ru.mousecray.mousecore.core.client.gui.dim.layout.GuiScaleRules;
import ru.mousecray.mousecore.core.client.gui.dim.layout.GuiScaleType;
import ru.mousecray.mousecore.core.client.gui.misc.FontSize;
import ru.mousecray.mousecore.core.client.gui.misc.cache.GuiCacheBuilder;
import ru.mousecray.mousecore.core.client.gui.misc.cache.GuiCacheInitiator;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public abstract class MGuiScreen extends Screen {
    @Nullable protected ResourceLocation TEXTURES;
    @Nullable protected GuiVector        FULL_TEXTURE_SIZE;
    @Nullable protected GuiShape         BACKGROUND_SHAPE;
    private             int              currentElementID = 0;

    protected final List<AbstractButton>   buttonList     = new ObjectArrayList<>();
    protected final List<StringWidget>     labelList      = new ObjectArrayList<>();
    protected final List<EditBox>          textFieldList  = new ObjectArrayList<>();
    protected final List<MGuiElement<?>>   focusOrderList = new ObjectArrayList<>();
    private final   Map<Integer, Runnable> globalKeybinds = new HashMap<>();

    private int guiLeft, guiTop;
    protected     GuiShape  guiShape        = GuiShape.ZERO;
    protected     GuiShape  guiContentShape = GuiShape.ZERO;
    protected     GuiVector guiBound        = GuiVector.ZERO;
    private final String    screenName;
    protected     GuiVector guiDefaultSize, guiDefaultBound;

    @Nullable private MGuiAnchorPanel rootPanel;
    private           int             currentFocusIndex = -1;
    private           boolean         handledPress      = false;

    protected     FontSize          fontSize      = FontSize.NORMAL;
    private final MouseLogger       logger;
    private final MGuiDebugRenderer debugRenderer = new MGuiDebugRenderer();

    protected MGuiScreen(String screenName, GuiVector guiDefaultSize, GuiVector guiDefaultBound, MouseLogger logger) {
        this(Component.literal(screenName), screenName, guiDefaultSize, guiDefaultBound, logger);
    }

    protected MGuiScreen(Component title, String screenName, GuiVector guiDefaultSize, GuiVector guiDefaultBound, MouseLogger logger) {
        super(title);
        this.screenName = screenName;
        this.guiDefaultSize = guiDefaultSize;
        this.guiDefaultBound = guiDefaultBound;
        this.logger = logger;
    }

    public List<AbstractButton> getButtonList()    { return buttonList; }
    public List<StringWidget> getLabelList()       { return labelList; }
    public List<EditBox> getFieldsList()           { return textFieldList; }
    public String getScreenName()                  { return screenName; }
    public Font getFontRenderer()                  { return font != null ? font : Minecraft.getInstance().font; }
    public FontSize getFontSize()                  { return fontSize; }
    public void setFontSize(FontSize fontSize)     { this.fontSize = Objects.requireNonNull(fontSize); }
    public void setFontRenderer(Font fontRenderer) { font = Objects.requireNonNull(fontRenderer); }
    public int genNextElementID()                  { return ++currentElementID; }

    protected void recalculateScreenBounds() {
        int newSizeY = (int) (height / 1.15D);
        int newSizeX = (int) Math.min(width, height / 0.8D);
        guiShape = new GuiShape((width - newSizeX) / 2f, (height - newSizeY - 20) / 2f, newSizeX, newSizeY);
        guiBound = GuiVector.of(
                guiShape.width() * guiDefaultBound.x() / guiDefaultSize.x(),
                guiShape.height() * guiDefaultBound.y() / guiDefaultSize.y());
        guiContentShape = new GuiShape(
                guiShape.x() + guiBound.x(), guiShape.y() + guiBound.y(),
                guiShape.width() - guiBound.x() * 2, guiShape.height() - guiBound.y() * 2
        );
    }

    @Override
    protected void init() {
        super.init();
        recalculateScreenBounds();
        resetGui();
        initGui();
        bake();
    }

    public void initGui() {
        guiLeft = (int) guiContentShape.x();
        guiTop = (int) guiContentShape.y();
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        MGuiRenderHelper.beginFrame();

        int i = guiLeft;
        int j = guiTop;
        renderBackground(guiGraphics);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        drawGuiBackgroundLayer(guiGraphics, partialTicks, mouseX, mouseY);
        RenderSystem.disableBlend();
        RenderSystem.disableDepthTest();

        Minecraft mc = minecraft != null ? minecraft : Minecraft.getInstance();
        if (rootPanel != null) rootPanel.dispatchDraw(guiGraphics, mc, mouseX, mouseY, partialTicks);

        PoseStack pose = guiGraphics.pose();
        pose.pushPose();
        pose.translate((float) i, (float) j, 0.0F);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        Lighting.setupFor3DItems();
        drawContent(guiGraphics, partialTicks, mouseX, mouseY);
        pose.popPose();
        RenderSystem.enableDepthTest();

        debugRenderer.renderDebug(guiGraphics, mc, rootPanel, guiDefaultSize, guiShape, guiContentShape, mouseX, mouseY);
    }

    protected void setBackground(ResourceLocation textures, GuiVector fullTextureSize, GuiShape backgroundShape) {
        TEXTURES = textures;
        FULL_TEXTURE_SIZE = fullTextureSize;
        BACKGROUND_SHAPE = backgroundShape;
        logger.atDebug()
                .withPrefix(LogPrefixes.GUI_RENDER)
                .log("Screen {0} background set: {1}, textureSize={2}, bgShape={3}",
                        screenName, textures, fullTextureSize, backgroundShape);
    }

    protected void drawGuiBackgroundLayer(GuiGraphics guiGraphics, float partialTicks, int mouseX, int mouseY) {
        if (TEXTURES != null && FULL_TEXTURE_SIZE != null && BACKGROUND_SHAPE != null) {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.setShaderTexture(0, TEXTURES);
            MGuiRenderHelper.drawTexture(
                    guiGraphics,
                    guiShape.x(), guiShape.y(),
                    BACKGROUND_SHAPE.x(), BACKGROUND_SHAPE.y(), BACKGROUND_SHAPE.width(), BACKGROUND_SHAPE.height(),
                    guiShape.width(), guiShape.height(),
                    FULL_TEXTURE_SIZE.x(), FULL_TEXTURE_SIZE.y()
            );
        }
    }

    protected void closeGui() {
        onClose();
    }

    protected void drawContent(GuiGraphics guiGraphics, float partialTicks, int mouseX, int mouseY) { }

    public <T extends MGuiTextField<T>> T addTextField(T field)                                     { return addTextField(field, null, null, null); }
    public <T extends MGuiTextField<T>> T addTextField(T field, @Nullable GuiMargin margin, @Nullable AnchorPos anchor, @Nullable GuiVector offset) {
        Objects.requireNonNull(rootPanel).addChild(field, margin, anchor, offset);
        return field;
    }

    public <T extends MGuiLabel<T>> T addLabel(T label) { return addLabel(label, null, null, null); }
    public <T extends MGuiLabel<T>> T addLabel(T label, @Nullable GuiMargin margin, @Nullable AnchorPos anchor, @Nullable GuiVector offset) {
        Objects.requireNonNull(rootPanel).addChild(label, margin, anchor, offset);
        return label;
    }

    public <T extends MGuiBaseSlider<T>> T addSlider(T slider) { return addSlider(slider, null, null, null); }
    public <T extends MGuiBaseSlider<T>> T addSlider(T slider, @Nullable GuiMargin margin, @Nullable AnchorPos anchor, @Nullable GuiVector offset) {
        Objects.requireNonNull(rootPanel).addChild(slider, margin, anchor, offset);
        return slider;
    }

    public <T extends MGuiButton<T>> T addButton(T button) { return addButton(button, null, null, null); }
    public <T extends MGuiButton<T>> T addButton(T button, @Nullable GuiMargin margin, @Nullable AnchorPos anchor, @Nullable GuiVector offset) {
        Objects.requireNonNull(rootPanel).addChild(button, margin, anchor, offset);
        return button;
    }

    public <T extends MGuiPanel<T>> T addPanel(T panel) { return addPanel(panel, null, null, null); }
    public <T extends MGuiPanel<T>> T addPanel(T panel, @Nullable GuiMargin margin, @Nullable AnchorPos anchor, @Nullable GuiVector offset) {
        Objects.requireNonNull(rootPanel).addChild(panel, margin, anchor, offset);
        return panel;
    }

    public <T extends MGuiScrollPanel<T>> T addPanel(T panel) { return addPanel(panel, null, null, null); }
    public <T extends MGuiScrollPanel<T>> T addPanel(T panel, @Nullable GuiMargin margin, @Nullable AnchorPos anchor, @Nullable GuiVector offset) {
        Objects.requireNonNull(rootPanel).addChild(panel, margin, anchor, offset);
        return panel;
    }

    public <T extends MGuiElement<?>> T addChild(T element, @Nullable GuiMargin margin, @Nullable AnchorPos anchor, @Nullable GuiVector offset) {
        Objects.requireNonNull(rootPanel).addChild(element, margin, anchor, offset);
        return element;
    }

    @SuppressWarnings({ "unchecked", "rawtypes" }) @Nullable
    protected <T extends AbstractButton> T addButton(T button) {
        if (button instanceof MGuiButton) return (T) addButton(((MGuiButton) button), null, null, null);
        logger.atWarn()
                .withPrefix(LogPrefixes.GUI)
                .withStyle(ConsoleColor.YELLOW_BG)
                .log("Button {0} isn't MGuiButton. In will be skipped.", button.getClass());
        return null;
    }

    void registerChildWidget(AbstractWidget widget) {
        addRenderableWidget(widget);
    }

    protected void resetGui() {
        currentElementID = 0;
        handledPress = false;
        rootPanel = new MGuiAnchorPanel(new GuiShape(0, 0, guiDefaultSize.x(), guiDefaultSize.y()));
        rootPanel.setScreen(this);
        rootPanel.setScaleRules(new GuiScaleRules(GuiScaleType.FLOW));
        clearWidgets();
        buttonList.clear();
        labelList.clear();
        textFieldList.clear();
    }

    public void addGlobalKeybind(int keyCode, Runnable action) {
        if (globalKeybinds.containsKey(keyCode)) {
            logger.atWarn()
                    .withPrefix(LogPrefixes.GUI_INPUT)
                    .withStyle(ConsoleColor.YELLOW)
                    .log("Global keybind {0} on screen {1} overwritten", keyCode, screenName);
        }
        globalKeybinds.put(keyCode, action);
    }

    public void bake() {
        if (rootPanel != null) {
            rootPanel.calculate(guiDefaultSize, guiContentShape.size(), guiContentShape);

            clearWidgets();
            buttonList.clear();
            labelList.clear();
            textFieldList.clear();
            focusOrderList.clear();
            currentFocusIndex = -1;

            rootPanel.collectElements();
            collectFocusableElements(rootPanel);

            logger.atDebug()
                    .withPrefix(LogPrefixes.GUI_LAYOUT)
                    .log("Baked screen {0}: contentShape={1}, focusable={2}, buttons={3}, labels={4}, fields={5}",
                            screenName, guiContentShape, focusOrderList.size(),
                            buttonList.size(), labelList.size(), textFieldList.size());
        }
    }

    private void collectFocusableElements(MGuiPanel<?> panel) {
        for (MGuiElement<?> child : panel.getChildren()) {
            if (!child.getStateManager().isForbidden(MGuiElementState.FOCUSED)) focusOrderList.add(child);
            if (child instanceof MGuiPanel) collectFocusableElements((MGuiPanel<?>) child);
            else if (child instanceof MGuiScrollPanel) {
                MGuiPanel<?> content = ((MGuiScrollPanel<?>) child).getContent();
                if (content != null) collectFocusableElements(content);
            }
        }
    }

    private int getScaledMouseX(Minecraft mc) {
        return (int) (mc.mouseHandler.xpos() * (double) mc.getWindow().getGuiScaledWidth() / (double) mc.getWindow().getScreenWidth());
    }

    private int getScaledMouseY(Minecraft mc) {
        return (int) (mc.mouseHandler.ypos() * (double) mc.getWindow().getGuiScaledHeight() / (double) mc.getWindow().getScreenHeight());
    }

    @Override
    public void tick() {
        super.tick();
        if (rootPanel != null) {
            Minecraft mc     = minecraft != null ? minecraft : Minecraft.getInstance();
            int       mouseX = getScaledMouseX(mc);
            int       mouseY = getScaledMouseY(mc);

            rootPanel.dispatchProcessHover(mc, mouseX, mouseY);
            rootPanel.dispatchUpdate(mc, mouseX, mouseY, mc.getFrameTime());
        }
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        if (rootPanel != null) {
            Minecraft mc = minecraft != null ? minecraft : Minecraft.getInstance();
            rootPanel.dispatchProcessHover(mc, (int) mouseX, (int) mouseY);
        }
        super.mouseMoved(mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int mouseButton) {
        boolean   handled = false;
        Minecraft mc      = minecraft != null ? minecraft : Minecraft.getInstance();
        int       mx      = (int) mouseX;
        int       my      = (int) mouseY;

        if (rootPanel != null) {
            handled = rootPanel.dispatchMousePressed(mc, mx, my, mouseButton);

            if (handled) {
                MGuiElement<?> clicked = rootPanel.getLastSelectedElementRecursively();
                logger.atDebug()
                        .withPrefix(LogPrefixes.GUI_INPUT)
                        .log("Mouse press ({0}, {1}, btn={2}) handled; selected={3}",
                                mx, my, mouseButton, clicked != null ? clicked.getClass().getSimpleName() : "none");
                if (clicked != null && !clicked.getStateManager().isForbidden(MGuiElementState.FOCUSED)) {
                    setFocusTo(clicked);
                } else clearFocus();
            } else clearFocus();
        }

        handledPress = handled;
        if (!handled) return super.mouseClicked(mouseX, mouseY, mouseButton);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int state) {
        if (handledPress) {
            handledPress = false;
            setDragging(false);
            if (rootPanel != null) {
                Minecraft mc = minecraft != null ? minecraft : Minecraft.getInstance();
                rootPanel.dispatchMouseReleased(mc, (int) mouseX, (int) mouseY, state);
            }
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, state);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (delta != 0 && rootPanel != null) {
            Minecraft mc     = minecraft != null ? minecraft : Minecraft.getInstance();
            int       scroll = (int) Math.round(delta * 120.0D);
            if (scroll != 0 && rootPanel.dispatchMouseScrolled(mc, (int) mouseX, (int) mouseY, scroll)) {
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (globalKeybinds.containsKey(keyCode)) {
            logger.atDebug()
                    .withPrefix(LogPrefixes.GUI_INPUT)
                    .log("Triggered global keybind {0} on screen {1}", keyCode, screenName);
            globalKeybinds.get(keyCode).run();
            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_TAB && !focusOrderList.isEmpty()) {
            boolean shift = hasShiftDown();

            if (currentFocusIndex >= 0 && currentFocusIndex < focusOrderList.size()) {
                focusOrderList.get(currentFocusIndex).getStateManager().remove(MGuiElementState.FOCUSED);
            }

            if (shift) {
                currentFocusIndex = currentFocusIndex - 1 < 0 ? focusOrderList.size() - 1 : currentFocusIndex - 1;
            } else {
                currentFocusIndex = (currentFocusIndex + 1) % focusOrderList.size();
            }

            MGuiElement<?> focusedElement = focusOrderList.get(currentFocusIndex);
            logger.atDebug()
                    .withPrefix(LogPrefixes.GUI_INPUT)
                    .log("Tab focus cycled ({0}) to {1} (index {2}/{3})",
                            shift ? "prev" : "next", focusedElement.getClass().getSimpleName(),
                            currentFocusIndex, focusOrderList.size());
            focusedElement.getStateManager().add(MGuiElementState.FOCUSED);
            super.setFocused(focusedElement instanceof GuiEventListener ? (GuiEventListener) focusedElement : null);
            return true;
        }

        boolean handled = false;
        if (rootPanel != null) {
            Minecraft mc     = minecraft != null ? minecraft : Minecraft.getInstance();
            int       mouseX = getScaledMouseX(mc);
            int       mouseY = getScaledMouseY(mc);
            handled = rootPanel.dispatchKeyPressed(mc, mouseX, mouseY, keyCode, scanCode, modifiers);
        }

        if (!handled) return super.keyPressed(keyCode, scanCode, modifiers);
        return true;
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        boolean handled = false;
        if (rootPanel != null) {
            Minecraft mc     = minecraft != null ? minecraft : Minecraft.getInstance();
            int       mouseX = getScaledMouseX(mc);
            int       mouseY = getScaledMouseY(mc);
            handled = rootPanel.dispatchCharTyped(mc, mouseX, mouseY, codePoint, modifiers);
        }

        if (!handled) return super.charTyped(codePoint, modifiers);
        return true;
    }

    public void clearFocus() {
        if (currentFocusIndex >= 0 && currentFocusIndex < focusOrderList.size()) {
            focusOrderList.get(currentFocusIndex).getStateManager().remove(MGuiElementState.FOCUSED);
        }
        currentFocusIndex = -1;
        super.setFocused(null);
    }

    public void rebuildFocusList() {
        focusOrderList.clear();
        currentFocusIndex = -1;
        if (rootPanel != null) collectFocusableElements(rootPanel);
    }

    private void setFocusTo(MGuiElement<?> element) {
        if (element.getStateManager().isForbidden(MGuiElementState.FOCUSED)) {
            logger.atDebug()
                    .withPrefix(LogPrefixes.GUI_INPUT)
                    .log("Focus skipped for {0} (id={1}): FOCUSED is forbidden",
                            element.getClass().getSimpleName(), element.getId());
            return;
        }

        if (currentFocusIndex >= 0 && currentFocusIndex < focusOrderList.size()) {
            focusOrderList.get(currentFocusIndex).getStateManager().remove(MGuiElementState.FOCUSED);
        }

        int index = focusOrderList.indexOf(element);
        if (index != -1) {
            currentFocusIndex = index;
            element.getStateManager().add(MGuiElementState.FOCUSED);
            super.setFocused(element instanceof GuiEventListener ? (GuiEventListener) element : null);
        } else {
            logger.atWarn()
                    .withPrefix(LogPrefixes.GUI_INPUT)
                    .withStyle(ConsoleColor.YELLOW)
                    .log("Cannot focus {0} (id={1}): not found in focusOrderList (forgot bake/rebuildFocusList?)",
                            element.getClass().getSimpleName(), element.getId());
        }
    }

    boolean handleMouseClicked(double mouseX, double mouseY, int mouseButton) {
        boolean   handled = false;
        Minecraft mc      = minecraft != null ? minecraft : Minecraft.getInstance();
        int       mx      = (int) mouseX;
        int       my      = (int) mouseY;

        if (rootPanel != null) {
            handled = rootPanel.dispatchMousePressed(mc, mx, my, mouseButton);
            if (handled) {
                MGuiElement<?> clicked = rootPanel.getLastSelectedElementRecursively();
                if (clicked != null && !clicked.getStateManager().isForbidden(MGuiElementState.FOCUSED)) {
                    setFocusTo(clicked);
                } else clearFocus();
            } else clearFocus();
        }
        handledPress = handled;
        return handled;
    }

    boolean handleMouseReleased(double mouseX, double mouseY, int state) {
        if (handledPress) {
            handledPress = false;
            setDragging(false);
            if (rootPanel != null) {
                Minecraft mc = minecraft != null ? minecraft : Minecraft.getInstance();
                rootPanel.dispatchMouseReleased(mc, (int) mouseX, (int) mouseY, state);
            }
            return true;
        }
        return false;
    }

    boolean handleKeyPressed(int keyCode, int scanCode, int modifiers) {
        if (globalKeybinds.containsKey(keyCode)) {
            globalKeybinds.get(keyCode).run();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_TAB && !focusOrderList.isEmpty()) {
            boolean shift = hasShiftDown();
            if (currentFocusIndex >= 0 && currentFocusIndex < focusOrderList.size()) {
                focusOrderList.get(currentFocusIndex).getStateManager().remove(MGuiElementState.FOCUSED);
            }
            currentFocusIndex = shift
                    ? (currentFocusIndex - 1 < 0 ? focusOrderList.size() - 1 : currentFocusIndex - 1)
                    : ((currentFocusIndex + 1) % focusOrderList.size());
            MGuiElement<?> focusedElement = focusOrderList.get(currentFocusIndex);
            focusedElement.getStateManager().add(MGuiElementState.FOCUSED);
            super.setFocused(focusedElement instanceof GuiEventListener ? (GuiEventListener) focusedElement : null);
            return true;
        }
        if (rootPanel != null) {
            Minecraft mc = minecraft != null ? minecraft : Minecraft.getInstance();
            return rootPanel.dispatchKeyPressed(mc, getScaledMouseX(mc), getScaledMouseY(mc), keyCode, scanCode, modifiers);
        }
        return false;
    }

    boolean handleCharTyped(char codePoint, int modifiers) {
        if (rootPanel != null) {
            Minecraft mc = minecraft != null ? minecraft : Minecraft.getInstance();
            return rootPanel.dispatchCharTyped(mc, getScaledMouseX(mc), getScaledMouseY(mc), codePoint, modifiers);
        }
        return false;
    }

    @Override public void removed()                         { super.removed(); }

    protected void onClickButton(MGuiButton<?> button)      { }
    protected void onClickTextField(MGuiTextField<?> field) { }
    protected void onClickLabel(MGuiLabel<?> label)         { }

    @Nullable MGuiAnchorPanel getRootPanel()                { return rootPanel; }

    void renderDebugOverlay(GuiGraphics guiGraphics, Minecraft mc, int mouseX, int mouseY) {
        debugRenderer.renderDebug(guiGraphics, mc, rootPanel, guiDefaultSize, guiShape, guiContentShape, mouseX, mouseY);
    }

    @SuppressWarnings("unchecked")
    protected <D extends MGuiPanel<?>> GuiCacheInitiator<D> createCachedElement(String key) {
        return (GuiCacheInitiator<D>) GuiCacheBuilder.create(key).setScreen(this);
    }

    protected <D extends MGuiPanel<?>> GuiCacheInitiator<D> createCachedElement(String key, D parent) {
        return GuiCacheBuilder.<D>create(key).setScreen(this).setParent(parent);
    }

    public MouseLogger getLogger() { return logger; }
}