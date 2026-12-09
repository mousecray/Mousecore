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
public interface MouseDataInput {
    byte readByte() throws IOException;
    boolean readBoolean() throws IOException;
    short readShort() throws IOException;
    int readInt() throws IOException;
    long readLong() throws IOException;
    float readFloat() throws IOException;
    double readDouble() throws IOException;

    int readVarInt() throws IOException;
    long readVarLong() throws IOException;

    String readString() throws IOException;
    @Nullable String readNullableString() throws IOException;
    void readBytes(byte[] b) throws IOException;
    byte[] readByteArray() throws IOException;

    @Nullable CompoundTag readCompoundTag() throws IOException;
    @Nullable <T extends CustomType<?>> T readCustomType(Class<T> clazz) throws IOException;
    @Nullable CustomType<?> readCustomType() throws IOException;
}