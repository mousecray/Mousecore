/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.core.data.io;

import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.ByteBufOutputStream;
import net.minecraft.network.FriendlyByteBuf;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.data.MouseData;
import ru.mousecray.mousecore.api.data.MouseDataSect;
import ru.mousecray.mousecore.api.data.MouseDataVal;
import ru.mousecray.mousecore.api.data.io.MouseDataOptions;
import ru.mousecray.mousecore.api.platform.DataTypeFactory;

import javax.annotation.ParametersAreNonnullByDefault;
import java.io.*;
import java.nio.file.*;
import java.util.Collection;
import java.util.Objects;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public final class MouseDataIO {
    public static final byte[] MAGIC   = new byte[]{ 'M', 'D', 'A', 'T' };
    public static final byte   VERSION = 1;

    public static final int FLAG_GZIP        = 0x01;
    public static final int FLAG_STRING_POOL = 0x02;

    private MouseDataIO() { }


    public static void writeDocument(MouseData data, OutputStream out, MouseDataOptions options) throws IOException {
        Objects.requireNonNull(data, "MouseData cannot be null");
        Objects.requireNonNull(out, "OutputStream cannot be null");
        Objects.requireNonNull(options, "MouseDataOptions cannot be null");

        DataOutputStream dos = out instanceof DataOutputStream d ? d : new DataOutputStream(out);

        /* Magic & Version */
        dos.write(MAGIC);
        dos.writeByte(VERSION);

        /* Flags */
        int flags = 0;
        if (options.useGzip()) flags |= FLAG_GZIP;
        if (options.useStringPool()) flags |= FLAG_STRING_POOL;
        dos.writeByte(flags);

        /* Payload stream (GZIP or raw) */
        OutputStream     payloadStream = out;
        GZIPOutputStream gzipOut       = null;
        if (options.useGzip()) {
            gzipOut = new GZIPOutputStream(out);
            payloadStream = gzipOut;
        }

        DataOutputStream payloadDos = new DataOutputStream(payloadStream);

        /* String Pool (if enabled — auto-step 1 for collect all strings) */
        StringPool.Writer poolWriter = null;
        if (options.useStringPool()) {
            poolWriter = new StringPool.Writer();
            MouseDataOutputStream collectOut = new MouseDataOutputStream(OutputStream.nullOutputStream(), poolWriter);
            writeSectionPayload(collectOut, data.getRoot());
            poolWriter.writeTo(payloadDos);
        }

        /* Step 2: write data */
        MouseDataOutputStream actualOut = new MouseDataOutputStream(payloadDos, poolWriter);
        writeSectionPayload(actualOut, data.getRoot());
        payloadDos.flush();

        if (gzipOut != null) {
            gzipOut.finish();
            gzipOut.flush();
        }
    }

    public static void writeFile(MouseData data, Path path, MouseDataOptions options) throws IOException {
        Path parent = path.getParent();
        if (parent != null && !Files.exists(parent)) Files.createDirectories(parent);
        Path tempFile = path.resolveSibling(path.getFileName().toString() + "~");

        try (OutputStream fos = Files.newOutputStream(tempFile, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE)) {
            writeDocument(data, fos, options);
        }

        try {
            Files.move(tempFile, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) { Files.move(tempFile, path, StandardCopyOption.REPLACE_EXISTING); }
    }

    public static void writeBuf(MouseData data, FriendlyByteBuf buf, MouseDataOptions options) throws IOException {
        ByteBufOutputStream bbos = new ByteBufOutputStream(buf);
        writeDocument(data, bbos, options);
    }

    public static byte[] writeBytes(MouseData data, MouseDataOptions options) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        writeDocument(data, baos, options);
        return baos.toByteArray();
    }

    private static void writeSectionPayload(MouseDataOutputStream out, MouseDataSect sect) throws IOException {
        /* Write section values */
        Collection<MouseDataVal> vals = sect.getValues();
        out.writeVarInt(vals.size());
        for (MouseDataVal val : vals) {
            out.writeString(val.getName());
            out.writeCustomType(val.getValue());
        }

        /* Write child sections (recursive) */
        Collection<MouseDataSect> subSects = sect.getSects();
        out.writeVarInt(subSects.size());
        for (MouseDataSect sub : subSects) {
            out.writeString(sub.getName());
            writeSectionPayload(out, sub);
        }
    }

    public static MouseData readDocument(InputStream in, boolean threadSafe) throws IOException {
        Objects.requireNonNull(in, "InputStream cannot be null");
        DataInputStream dis = in instanceof DataInputStream d ? d : new DataInputStream(in);

        /* Magic */
        byte[] magic = new byte[4];
        dis.readFully(magic);
        if (magic[0] != MAGIC[0] || magic[1] != MAGIC[1] || magic[2] != MAGIC[2] || magic[3] != MAGIC[3]) {
            throw new IOException("Invalid MouseData header: not an MDAT stream");
        }

        /* Version */
        int version = dis.readByte() & 0xFF;
        if (version != VERSION) throw new IOException("Unsupported MouseData format version: " + version + " (expected " + VERSION + ")");

        /* Flags */
        int     flags         = dis.readByte() & 0xFF;
        boolean useGzip       = (flags & FLAG_GZIP) != 0;
        boolean useStringPool = (flags & FLAG_STRING_POOL) != 0;

        InputStream payloadStream = in;
        if (useGzip) payloadStream = new GZIPInputStream(in);

        DataInputStream payloadDis = new DataInputStream(payloadStream);

        /* String Pool */
        StringPool.Reader poolReader = null;
        if (useStringPool) poolReader = StringPool.Reader.readFrom(payloadDis);

        /* Root Section Payload */
        MouseDataInputStream dataIn = new MouseDataInputStream(payloadDis, poolReader);
        MouseData            data   = DataTypeFactory.getInstance().createData(threadSafe);
        readSectionPayload(dataIn, data.getRoot(), threadSafe);

        return data;
    }

    public static MouseData readFile(Path path, boolean threadSafe) throws IOException {
        try (InputStream fis = Files.newInputStream(path, StandardOpenOption.READ)) { return readDocument(fis, threadSafe); }
    }

    public static MouseData readBuf(FriendlyByteBuf buf, boolean threadSafe) throws IOException {
        ByteBufInputStream bbis = new ByteBufInputStream(buf);
        return readDocument(bbis, threadSafe);
    }

    public static MouseData readBytes(byte[] bytes, boolean threadSafe) throws IOException {
        ByteArrayInputStream bais = new ByteArrayInputStream(bytes);
        return readDocument(bais, threadSafe);
    }

    private static void readSectionPayload(MouseDataInputStream in, MouseDataSect sect, boolean threadSafe) throws IOException {
        /* Read sections values */
        int valCount = in.readVarInt();
        for (int i = 0; i < valCount; i++) {
            String        name = in.readString();
            CustomType<?> val  = in.readCustomType();
            if (val != null) {
                sect.put(name, val);
            }
        }

        /* Read child sections (recursive) */
        int sectCount = in.readVarInt();
        for (int i = 0; i < sectCount; i++) {
            String        name = in.readString();
            MouseDataSect sub  = sect.getOrCreateSect(name);
            readSectionPayload(in, sub, threadSafe);
        }
    }
}