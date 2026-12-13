/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.arch.load;

import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.blaze3d.font.SheetGlyphInfo;
import com.mojang.blaze3d.font.TrueTypeGlyphProvider;
import com.mojang.blaze3d.platform.NativeImage;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.IoSupplier;
import org.lwjgl.stb.STBTTFontinfo;
import org.lwjgl.stb.STBTruetype;
import org.lwjgl.system.MemoryUtil;
import ru.mousecray.mousecore.api.utils.MouseStaticData;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.function.Function;

public final class LoadingFont {
    private static final String CUSTOM_TTF_PATH = "/assets/" + MouseStaticData.MOUSECORE_MOD_ID + "/font/loading.ttf";

    private static Font    font;
    private static FontSet fontSet;
    private static boolean initialized = false;

    private LoadingFont() { }

    public static Font getFont() {
        if (!initialized) {
            initialized = true;
            init();
        }
        return font != null ? font : Minecraft.getInstance().font;
    }

    public static void dispose() {
        if (fontSet != null) {
            fontSet.close();
            fontSet = null;
        }
        font = null;
        initialized = false;
    }

    private static void init() {
        Minecraft     mc       = Minecraft.getInstance();
        GlyphProvider provider = tryLoadCustomTtf();
        if (provider == null) {
            provider = tryLoadVanillaAscii(mc);
        }
        if (provider == null) {
            return;
        }

        fontSet = new FontSet(mc.getTextureManager(), ResourceLocation.fromNamespaceAndPath(MouseStaticData.MOUSECORE_MOD_ID, "loading"));
        fontSet.reload(List.of(provider));
        font = new Font(rl -> fontSet, false);
    }

    @Nullable
    private static GlyphProvider tryLoadCustomTtf() {
        try (InputStream is = LoadingFont.class.getResourceAsStream(CUSTOM_TTF_PATH)) {
            if (is == null) return null;

            byte[]     bytes = is.readAllBytes();
            ByteBuffer buf   = MemoryUtil.memAlloc(bytes.length);
            buf.put(bytes);
            buf.flip();

            STBTTFontinfo info = STBTTFontinfo.malloc();
            if (!STBTruetype.stbtt_InitFont(info, buf)) {
                info.free();
                MemoryUtil.memFree(buf);
                return null;
            }

            return new TrueTypeGlyphProvider(buf, info, 11.0F, 2.0F, 0.0F, 0.0F, "");
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Nullable
    private static GlyphProvider tryLoadVanillaAscii(Minecraft mc) {
        try {
            IoSupplier<InputStream> supplier = mc.getVanillaPackResources()
                    .getResource(PackType.CLIENT_RESOURCES, ResourceLocation.parse("textures/font/ascii.png"));
            if (supplier == null) return null;

            try (InputStream is = supplier.get()) {
                NativeImage image = NativeImage.read(is);
                return new VanillaAsciiGlyphProvider(image);
            }
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static final class VanillaAsciiGlyphProvider implements GlyphProvider {
        private final NativeImage              image;
        private final Int2ObjectMap<GlyphInfo> glyphs = new Int2ObjectOpenHashMap<>();

        VanillaAsciiGlyphProvider(NativeImage image) {
            this.image = image;
            int cellW = image.getWidth() / 16;
            int cellH = image.getHeight() / 16;

            glyphs.put(' ', (GlyphInfo.SpaceGlyphInfo) () -> 4.0F);

            for (int code = 33; code <= 126; code++) {
                int col  = code % 16;
                int row  = code / 16;
                int srcX = col * cellW;
                int srcY = row * cellH;

                int   actualW = measureWidth(image, srcX, srcY, cellW, cellH);
                float advance = actualW + 1.0F;

                glyphs.put(code, new GlyphInfo() {
                    @Override public float getAdvance() { return advance; }

                    @Nonnull @Override
                    public BakedGlyph bake(@Nonnull Function<SheetGlyphInfo, BakedGlyph> sheetProcessor) {
                        return sheetProcessor.apply(new SheetGlyphInfo() {
                            @Override public int getPixelWidth()   { return cellW; }
                            @Override public int getPixelHeight()  { return cellH; }
                            @Override public float getOversample() { return 1.0F; }
                            @Override public boolean isColored()   { return false; }

                            @Override
                            public void upload(int xOffset, int yOffset) {
                                image.upload(0, xOffset, yOffset, srcX, srcY, cellW, cellH, false, false, false, false);
                            }
                        });
                    }
                });
            }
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

        @Override public GlyphInfo getGlyph(int codePoint)    { return glyphs.get(codePoint); }
        @Nonnull @Override public IntSet getSupportedGlyphs() { return glyphs.keySet(); }
        @Override public void close()                         { image.close(); }
    }
}