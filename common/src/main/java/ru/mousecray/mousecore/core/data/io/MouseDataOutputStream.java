/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.core.data.io;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.customtype.type.IValType;
import ru.mousecray.mousecore.api.customtype.type.ValType;
import ru.mousecray.mousecore.api.data.io.MouseDataOutput;
import ru.mousecray.mousecore.api.error.UnsupportedValException;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public class MouseDataOutputStream implements MouseDataOutput {
    private final           DataOutputStream  out;
    @Nullable private final StringPool.Writer poolWriter;

    public MouseDataOutputStream(OutputStream out, @Nullable StringPool.Writer poolWriter) {
        this.out = out instanceof DataOutputStream dos ? dos : new DataOutputStream(out);
        this.poolWriter = poolWriter;
    }

    public MouseDataOutputStream(OutputStream out) {
        this(out, null);
    }

    public DataOutputStream getRawOutput() {
        return out;
    }

    @Nullable
    public StringPool.Writer getPoolWriter() {
        return poolWriter;
    }

    @Override public void writeByte(int v) throws IOException        { out.writeByte(v); }
    @Override public void writeBoolean(boolean v) throws IOException { out.writeBoolean(v); }
    @Override public void writeShort(int v) throws IOException       { out.writeShort(v); }
    @Override public void writeInt(int v) throws IOException         { out.writeInt(v); }
    @Override public void writeLong(long v) throws IOException       { out.writeLong(v); }
    @Override public void writeFloat(float v) throws IOException     { out.writeFloat(v); }
    @Override public void writeDouble(double v) throws IOException   { out.writeDouble(v); }

    @Override
    public void writeVarInt(int value) throws IOException {
        writeVarIntStatic(out, value);
    }

    @Override
    public void writeVarLong(long value) throws IOException {
        writeVarLongStatic(out, value);
    }

    @Override
    public void writeString(@Nullable String str) throws IOException {
        if (str == null) {
            writeVarInt(0);
            return;
        }
        if (poolWriter != null) {
            int id = poolWriter.getOrAdd(str);
            /* 0 reserved for null */
            writeVarInt(id + 1);
        } else {
            byte[] bytes = str.getBytes(StandardCharsets.UTF_8);
            writeVarInt(bytes.length + 1);
            out.write(bytes);
        }
    }

    @Override
    public void writeBytes(byte[] b) throws IOException {
        out.write(b);
    }

    @Override
    public void writeBytes(byte[] b, int off, int len) throws IOException {
        out.write(b, off, len);
    }

    @Override
    public void writeCompoundTag(@Nullable CompoundTag tag) throws IOException {
        if (tag == null) out.writeBoolean(false);
        else {
            out.writeBoolean(true);
            NbtIo.write(tag, out);
        }
    }

    @Override
    public void writeCustomType(@Nullable CustomType<?> val) throws IOException {
        if (val == null) {
            writeByte(0);
            return;
        }
        if (val.getValType() == ValType.SIMPLE_CONDITION) {
            throw new UnsupportedValException("ConditionType cannot be serialized to binary (contains predicate lambda)");
        }
        IValType type = val.getValType();
        if (type instanceof ValType vt && vt != ValType.UNDEFINED && vt.getTypeClass() == val.getClass()) writeByte(vt.ordinal() + 1);
        else {
            writeByte(-1);
            writeString(val.getClass().getName());
        }
        val.writeBinary(this);
    }

    public static void writeVarIntStatic(java.io.DataOutput out, int value) throws IOException {
        while ((value & ~0x7F) != 0) {
            out.writeByte((value & 0x7F) | 0x80);
            value >>>= 7;
        }
        out.writeByte(value);
    }

    public static void writeVarLongStatic(java.io.DataOutput out, long value) throws IOException {
        while ((value & ~0x7FL) != 0L) {
            out.writeByte((int) ((value & 0x7FL) | 0x80L));
            value >>>= 7;
        }
        out.writeByte((int) value);
    }

    public static int encodeZigZag32(int n)   { return (n << 1) ^ (n >> 31); }
    public static long encodeZigZag64(long n) { return (n << 1) ^ (n >> 63); }
}