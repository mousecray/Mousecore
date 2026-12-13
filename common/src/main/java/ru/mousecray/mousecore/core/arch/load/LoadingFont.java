/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.core.arch.load;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.IoSupplier;
import org.joml.Matrix4f;
import org.lwjgl.stb.STBTTFontinfo;
import org.lwjgl.stb.STBTruetype;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import ru.mousecray.mousecore.api.utils.MouseStaticData;

import javax.annotation.Nullable;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;

public final class LoadingFont {
    private static final String CUSTOM_TTF_PATH = "/assets/" + MouseStaticData.MOUSECORE_MOD_ID + "/font/loading.ttf";

    private static final Int2ObjectMap<Glyph> GLYPHS      = new Int2ObjectOpenHashMap<>();
    private static       DynamicTexture       texture;
    private static       boolean              initialized = false;

    private record Glyph(float u0, float v0, float u1, float v1, float w, float h, float xOff, float yOff, float advance) { }

    private LoadingFont() { }

    public static void ensureInit() {
        if (!initialized) {
            initialized = true;
            if (!tryLoadCustomTtf()) {
                tryLoadVanillaAscii();
            }
        }
    }

    public static void dispose() {
        if (texture != null) {
            texture.close();
            texture = null;
        }
        GLYPHS.clear();
        initialized = false;
    }

    public static float width(@Nullable String text) {
        ensureInit();
        if (text == null || text.isEmpty()) return 0.0F;
        float w = 0.0F;
        for (int i = 0; i < text.length(); i++) {
            Glyph g = GLYPHS.get(text.charAt(i));
            if (g == null) g = GLYPHS.get('?');
            w += (g != null ? g.advance : 4.0F);
        }
        return w;
    }

    public static void draw(GuiGraphics graphics, @Nullable String text, float x, float y, float scale, int argbColor) {
        ensureInit();
        if (texture == null || text == null || text.isEmpty()) return;

        float a = ((argbColor >> 24) & 0xFF) / 255.0F;
        float r = ((argbColor >> 16) & 0xFF) / 255.0F;
        float g = ((argbColor >> 8) & 0xFF) / 255.0F;
        float b = (argbColor & 0xFF) / 255.0F;

        Matrix4f matrix = graphics.pose().last().pose();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, texture.getId());
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        BufferBuilder bb = Tesselator.getInstance().getBuilder();
        bb.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);

        float cursorX = x;
        for (int i = 0; i < text.length(); i++) {
            Glyph glyph = GLYPHS.get(text.charAt(i));
            if (glyph == null) glyph = GLYPHS.get('?');
            if (glyph == null) {
                cursorX += 4.0F * scale;
                continue;
            }
            if (glyph.w > 0.0F && glyph.h > 0.0F) {
                float x0 = cursorX + glyph.xOff * scale;
                float y0 = y + glyph.yOff * scale;
                float x1 = x0 + glyph.w * scale;
                float y1 = y0 + glyph.h * scale;

                bb.vertex(matrix, x0, y1, 0.0F).uv(glyph.u0, glyph.v1).color(r, g, b, a).endVertex();
                bb.vertex(matrix, x1, y1, 0.0F).uv(glyph.u1, glyph.v1).color(r, g, b, a).endVertex();
                bb.vertex(matrix, x1, y0, 0.0F).uv(glyph.u1, glyph.v0).color(r, g, b, a).endVertex();
                bb.vertex(matrix, x0, y0, 0.0F).uv(glyph.u0, glyph.v0).color(r, g, b, a).endVertex();
            }
            cursorX += glyph.advance * scale;
        }

        BufferUploader.drawWithShader(bb.end());
    }

    private static boolean tryLoadCustomTtf() {
        ByteBuffer    buf  = null;
        STBTTFontinfo info = null;
        try (InputStream is = LoadingFont.class.getResourceAsStream(CUSTOM_TTF_PATH)) {
            if (is == null) return false;

            byte[] bytes = is.readAllBytes();
            buf = MemoryUtil.memAlloc(bytes.length);
            buf.put(bytes);
            buf.flip();

            info = STBTTFontinfo.malloc();
            if (!STBTruetype.stbtt_InitFont(info, buf)) {
                return false;
            }

            final int   atlasSize  = 256;
            final float oversample = 2.0F;
            final float pixelH     = 8.0F * oversample;

            NativeImage image = new NativeImage(NativeImage.Format.RGBA, atlasSize, atlasSize, true);
            float       scale = STBTruetype.stbtt_ScaleForPixelHeight(info, pixelH);

            try (MemoryStack stack = MemoryStack.stackPush()) {
                IntBuffer pAscent  = stack.mallocInt(1);
                IntBuffer pDescent = stack.mallocInt(1);
                IntBuffer pGap     = stack.mallocInt(1);
                STBTruetype.stbtt_GetFontVMetrics(info, pAscent, pDescent, pGap);
                float ascentPx = pAscent.get(0) * scale;

                IntBuffer pAdv = stack.mallocInt(1);
                IntBuffer pLsb = stack.mallocInt(1);
                IntBuffer px0  = stack.mallocInt(1);
                IntBuffer py0  = stack.mallocInt(1);
                IntBuffer px1  = stack.mallocInt(1);
                IntBuffer py1  = stack.mallocInt(1);

                int penX = 1;
                int penY = 1;
                int rowH = 0;

                for (int code = 32; code <= 0x0451; code++) {
                    if (code > 126 && code < 0x0401) continue;
                    if (code > 0x0401 && code < 0x0410) continue;
                    if (code > 0x044F && code < 0x0451) continue;

                    STBTruetype.stbtt_GetCodepointHMetrics(info, code, pAdv, pLsb);
                    float advance = (pAdv.get(0) * scale) / oversample;

                    STBTruetype.stbtt_GetCodepointBitmapBox(info, code, scale, scale, px0, py0, px1, py1);
                    int gw = px1.get(0) - px0.get(0);
                    int gh = py1.get(0) - py0.get(0);

                    if (gw <= 0 || gh <= 0) {
                        GLYPHS.put(code, new Glyph(0, 0, 0, 0, 0, 0, 0, 0, advance));
                        continue;
                    }

                    if (penX + gw + 1 >= atlasSize) {
                        penX = 1;
                        penY += rowH + 1;
                        rowH = 0;
                    }
                    if (penY + gh + 1 >= atlasSize) break;

                    ByteBuffer bmp = MemoryUtil.memAlloc(gw * gh);
                    try {
                        STBTruetype.stbtt_MakeCodepointBitmap(info, bmp, gw, gh, gw, scale, scale, code);
                        for (int py = 0; py < gh; py++) {
                            for (int px = 0; px < gw; px++) {
                                int a = bmp.get(py * gw + px) & 0xFF;
                                if (a > 0) {
                                    image.setPixelRGBA(penX + px, penY + py, (a << 24) | 0x00FFFFFF);
                                }
                            }
                        }
                    } finally {
                        MemoryUtil.memFree(bmp);
                    }

                    float u0   = (float) penX / atlasSize;
                    float v0   = (float) penY / atlasSize;
                    float u1   = (float) (penX + gw) / atlasSize;
                    float v1   = (float) (penY + gh) / atlasSize;
                    float xOff = px0.get(0) / oversample;
                    float yOff = (ascentPx + py0.get(0)) / oversample;

                    GLYPHS.put(code, new Glyph(u0, v0, u1, v1, gw / oversample, gh / oversample, xOff, yOff, advance));

                    penX += gw + 1;
                    if (gh > rowH) rowH = gh;
                }
            }

            texture = new DynamicTexture(image);
            texture.setFilter(true, false);
            return true;
        } catch (Throwable ignored) {
            return false;
        } finally {
            if (info != null) info.free();
            if (buf != null) MemoryUtil.memFree(buf);
        }
    }

    private static void tryLoadVanillaAscii() {
        try {
            Minecraft mc = Minecraft.getInstance();
            IoSupplier<InputStream> supplier = mc.getVanillaPackResources()
                    .getResource(PackType.CLIENT_RESOURCES, ResourceLocation.parse("textures/font/ascii.png"));
            if (supplier == null) return;

            try (InputStream is = supplier.get()) {
                NativeImage image = NativeImage.read(is);
                int         texW  = image.getWidth();
                int         texH  = image.getHeight();
                int         cellW = texW / 16;
                int         cellH = texH / 16;

                GLYPHS.put(' ', new Glyph(0, 0, 0, 0, 0, 0, 0, 0, 4.0F));

                for (int code = 33; code <= 126; code++) {
                    int   col     = code % 16;
                    int   row     = code / 16;
                    int   srcX    = col * cellW;
                    int   srcY    = row * cellH;
                    int   actualW = measureWidth(image, srcX, srcY, cellW, cellH);
                    float advance = actualW + 1.0F;

                    float u0 = (float) srcX / texW;
                    float v0 = (float) srcY / texH;
                    float u1 = (float) (srcX + cellW) / texW;
                    float v1 = (float) (srcY + cellH) / texH;

                    GLYPHS.put(code, new Glyph(u0, v0, u1, v1, cellW, cellH, 0.0F, 0.0F, advance));
                }

                texture = new DynamicTexture(image);
                texture.setFilter(false, false);
            }
        } catch (Throwable ignored) { }
    }

    private static int measureWidth(NativeImage img, int srcX, int srcY, int w, int h) {
        for (int x = w - 1; x >= 0; x--) {
            for (int y = 0; y < h; y++) {
                if ((img.getPixelRGBA(srcX + x, srcY + y) & 0xFF000000) != 0) {
                    return x + 1;
                }
            }
        }
        return 0;
    }
}