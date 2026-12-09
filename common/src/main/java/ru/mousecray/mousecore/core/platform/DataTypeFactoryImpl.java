/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.core.platform;

import net.minecraft.network.FriendlyByteBuf;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.data.MouseData;
import ru.mousecray.mousecore.api.data.MouseDataSect;
import ru.mousecray.mousecore.api.data.MouseDataVal;
import ru.mousecray.mousecore.api.data.io.MouseDataOptions;
import ru.mousecray.mousecore.api.platform.DataTypeFactory;
import ru.mousecray.mousecore.core.data.MouseDataImpl;
import ru.mousecray.mousecore.core.data.MouseDataSectImpl;
import ru.mousecray.mousecore.core.data.MouseDataValImpl;
import ru.mousecray.mousecore.core.data.io.MouseDataIO;

import javax.annotation.ParametersAreNonnullByDefault;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Path;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public class DataTypeFactoryImpl extends DataTypeFactory {
    public DataTypeFactoryImpl()                                               { }

    @Override public MouseData createData(boolean threadSafe)                  { return new MouseDataImpl(threadSafe); }
    @Override public MouseDataSect createSect(String name, boolean threadSafe) { return new MouseDataSectImpl(name, threadSafe); }
    @Override public MouseDataVal createVal(String name, CustomType<?> value)  { return new MouseDataValImpl(name, value); }

    @Override
    public void writeData(MouseData data, OutputStream out, MouseDataOptions options) throws IOException { MouseDataIO.writeDocument(data, out, options); }

    @Override
    public void writeData(MouseData data, Path path, MouseDataOptions options) throws IOException { MouseDataIO.writeFile(data, path, options); }

    @Override
    public void writeData(MouseData data, FriendlyByteBuf buf, MouseDataOptions options) throws IOException { MouseDataIO.writeBuf(data, buf, options); }

    @Override
    public byte[] writeDataToBytes(MouseData data, MouseDataOptions options) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        writeData(data, baos, options);
        return baos.toByteArray();
    }

    @Override public MouseData readData(InputStream in, boolean threadSafe) throws IOException      { return MouseDataIO.readDocument(in, threadSafe); }
    @Override public MouseData readData(Path path, boolean threadSafe) throws IOException           { return MouseDataIO.readFile(path, threadSafe); }
    @Override public MouseData readData(FriendlyByteBuf buf, boolean threadSafe) throws IOException { return MouseDataIO.readBuf(buf, threadSafe); }
    @Override public MouseData readData(byte[] bytes, boolean threadSafe) throws IOException        { return MouseDataIO.readBytes(bytes, threadSafe); }
}