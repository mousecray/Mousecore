/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.api.data.io;

import net.minecraft.nbt.CompoundTag;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.customtype.CustomType;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.io.IOException;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public interface MouseDataOutput {
    void writeByte(int v) throws IOException;
    void writeBoolean(boolean v) throws IOException;
    void writeShort(int v) throws IOException;
    void writeInt(int v) throws IOException;
    void writeLong(long v) throws IOException;
    void writeFloat(float v) throws IOException;
    void writeDouble(double v) throws IOException;

    void writeVarInt(int v) throws IOException;
    void writeVarLong(long v) throws IOException;

    void writeString(@Nullable String str) throws IOException;
    void writeBytes(byte[] b) throws IOException;
    void writeBytes(byte[] b, int off, int len) throws IOException;

    void writeCompoundTag(@Nullable CompoundTag tag) throws IOException;
    void writeCustomType(@Nullable CustomType<?> val) throws IOException;
}