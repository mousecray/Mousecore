/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.api.data;

import net.minecraft.network.FriendlyByteBuf;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.data.io.MouseDataOptions;
import ru.mousecray.mousecore.api.platform.DataTypeFactory;

import javax.annotation.ParametersAreNonnullByDefault;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Path;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public interface MouseData {
    MouseDataSect getRoot();
    boolean isThreadSafe();

    static MouseData create()                                                              { return DataTypeFactory.getInstance().createData(false); }
    static MouseData createThreadSafe()                                                    { return DataTypeFactory.getInstance().createData(true); }

    default void writeTo(OutputStream out, MouseDataOptions options) throws IOException    { DataTypeFactory.getInstance().writeData(this, out, options); }
    default void writeTo(OutputStream out) throws IOException                              { writeTo(out, MouseDataOptions.DEFAULT); }
    default void writeTo(Path path, MouseDataOptions options) throws IOException           { DataTypeFactory.getInstance().writeData(this, path, options); }
    default void writeTo(Path path) throws IOException                                     { writeTo(path, MouseDataOptions.DEFAULT); }
    default void writeTo(File file, MouseDataOptions options) throws IOException           { writeTo(file.toPath(), options); }
    default void writeTo(File file) throws IOException                                     { writeTo(file.toPath(), MouseDataOptions.DEFAULT); }
    default void writeTo(FriendlyByteBuf buf, MouseDataOptions options) throws IOException { DataTypeFactory.getInstance().writeData(this, buf, options); }
    default void writeTo(FriendlyByteBuf buf) throws IOException                           { writeTo(buf, MouseDataOptions.DEFAULT); }

    default byte[] toByteArray(MouseDataOptions options) throws IOException                { return DataTypeFactory.getInstance().writeDataToBytes(this, options); }
    default byte[] toByteArray() throws IOException                                        { return toByteArray(MouseDataOptions.DEFAULT); }

    static MouseData readFrom(InputStream in, boolean threadSafe) throws IOException       { return DataTypeFactory.getInstance().readData(in, threadSafe); }
    static MouseData readFrom(InputStream in) throws IOException                           { return readFrom(in, false); }
    static MouseData readFrom(Path path, boolean threadSafe) throws IOException            { return DataTypeFactory.getInstance().readData(path, threadSafe); }
    static MouseData readFrom(Path path) throws IOException                                { return readFrom(path, false); }
    static MouseData readFrom(File file, boolean threadSafe) throws IOException            { return readFrom(file.toPath(), threadSafe); }
    static MouseData readFrom(File file) throws IOException                                { return readFrom(file.toPath(), false); }

    static MouseData readFrom(FriendlyByteBuf buf, boolean threadSafe) throws IOException  { return DataTypeFactory.getInstance().readData(buf, threadSafe); }
    static MouseData readFrom(FriendlyByteBuf buf) throws IOException                      { return readFrom(buf, false); }
    static MouseData readFrom(byte[] bytes, boolean threadSafe) throws IOException         { return DataTypeFactory.getInstance().readData(bytes, threadSafe); }
    static MouseData readFrom(byte[] bytes) throws IOException                             { return readFrom(bytes, false); }
}