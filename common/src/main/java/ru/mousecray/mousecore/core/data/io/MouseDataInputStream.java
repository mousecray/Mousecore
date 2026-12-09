/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.core.data.io;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.customtype.type.ValType;
import ru.mousecray.mousecore.api.data.io.MouseDataInput;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public class MouseDataInputStream implements MouseDataInput {
    private final           DataInputStream   in;
    @Nullable private final StringPool.Reader poolReader;

    public MouseDataInputStream(InputStream in, @Nullable StringPool.Reader poolReader) {
        this.in = in instanceof DataInputStream dis ? dis : new DataInputStream(in);
        this.poolReader = poolReader;
    }

    public MouseDataInputStream(InputStream in) {
        this(in, null);
    }

    public DataInputStream getRawInput() {
        return in;
    }

    @Nullable
    public StringPool.Reader getPoolReader() {
        return poolReader;
    }

    @Override public byte readByte() throws IOException       { return in.readByte(); }
    @Override public boolean readBoolean() throws IOException { return in.readBoolean(); }
    @Override public short readShort() throws IOException     { return in.readShort(); }
    @Override public int readInt() throws IOException         { return in.readInt(); }
    @Override public long readLong() throws IOException       { return in.readLong(); }
    @Override public float readFloat() throws IOException     { return in.readFloat(); }
    @Override public double readDouble() throws IOException   { return in.readDouble(); }

    @Override
    public int readVarInt() throws IOException {
        return readVarIntStatic(in);
    }

    @Override
    public long readVarLong() throws IOException {
        return readVarLongStatic(in);
    }

    @Nullable @Override
    public String readNullableString() throws IOException {
        int marker = readVarInt();
        if (marker == 0) return null;

        if (poolReader != null) {
            int id = marker - 1;
            return poolReader.get(id);
        } else {
            int    len   = marker - 1;
            byte[] bytes = new byte[len];
            in.readFully(bytes);
            return new String(bytes, StandardCharsets.UTF_8);
        }
    }

    @Override
    public String readString() throws IOException {
        String str = readNullableString();
        if (str == null) throw new IOException("Unexpected null string in binary stream");
        return str;
    }

    @Override
    public void readBytes(byte[] b) throws IOException {
        in.readFully(b);
    }

    @Override
    public byte[] readByteArray() throws IOException {
        int    len   = readVarInt();
        byte[] bytes = new byte[len];
        in.readFully(bytes);
        return bytes;
    }

    @Nullable @Override
    public CompoundTag readCompoundTag() throws IOException {
        boolean present = in.readBoolean();
        if (!present) return null;
        return NbtIo.read(in, NbtAccounter.UNLIMITED);
    }

    @Nullable @Override
    public <T extends CustomType<?>> T readCustomType(Class<T> clazz) throws IOException {
        return CustomType.parseBinary(clazz, this);
    }

    @Nullable
    @Override
    public CustomType<?> readCustomType() throws IOException {
        byte tag = readByte();
        if (tag == 0) return null;

        Class<? extends CustomType<?>> clazz;
        if (tag > 0 && tag <= ValType.values().length) {
            ValType vt = ValType.values()[tag - 1];
            //noinspection unchecked
            clazz = (Class<? extends CustomType<?>>) vt.getTypeClass();
            if (clazz == null) throw new IOException("ValType " + vt + " has no associated class");
        } else if (tag == -1) {
            String className = readString();
            try {
                //noinspection unchecked
                clazz = (Class<? extends CustomType<?>>) Class.forName(className);
            } catch (ClassNotFoundException e) { throw new IOException("CustomType class not found: " + className, e); }
        } else throw new IOException("Corrupted CustomType tag: " + tag);
        return CustomType.parseBinary(clazz, this);
    }

    public static int readVarIntStatic(java.io.DataInput in) throws IOException {
        int  numRead = 0;
        int  result  = 0;
        byte read;
        do {
            read = in.readByte();
            int value = (read & 0x7F);
            result |= (value << (7 * numRead));
            numRead++;
            if (numRead > 5) {
                throw new IOException("VarInt is too big");
            }
        } while ((read & 0x80) != 0);
        return result;
    }

    public static long readVarLongStatic(java.io.DataInput in) throws IOException {
        int  numRead = 0;
        long result  = 0;
        byte read;
        do {
            read = in.readByte();
            long value = (read & 0x7F);
            result |= (value << (7 * numRead));
            numRead++;
            if (numRead > 10) {
                throw new IOException("VarLong is too big");
            }
        } while ((read & 0x80) != 0);
        return result;
    }

    public static int decodeZigZag32(int n) {
        return (n >>> 1) ^ -(n & 1);
    }

    public static long decodeZigZag64(long n) {
        return (n >>> 1) ^ -(n & 1L);
    }
}