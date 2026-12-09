/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.api.platform;

import net.minecraft.network.FriendlyByteBuf;
import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.data.MouseData;
import ru.mousecray.mousecore.api.data.MouseDataSect;
import ru.mousecray.mousecore.api.data.MouseDataVal;
import ru.mousecray.mousecore.api.data.io.MouseDataOptions;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Path;
import java.util.ServiceLoader;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public abstract class DataTypeFactory {
    @Nullable
    private static final DataTypeFactory INSTANCE = ServiceLoader
            .load(DataTypeFactory.class, DataTypeFactory.class.getClassLoader())
            .findFirst()
            .orElse(null);

    protected DataTypeFactory() { }

    public static DataTypeFactory getInstance() {
        if (INSTANCE == null) {
            throw new IllegalStateException(
                    """
                            ===============================================================
                            [Mousecore API] Critical error: DataTypeFactory implementation is missing!
                            The core mod ('mousecore-common') is not loaded or bootstrap failed.
                            Please, verify your mod installation or contact the author.
                            ==============================================================="""
            );
        }
        return INSTANCE;
    }

    public abstract MouseData createData(boolean threadSafe);
    public abstract MouseDataSect createSect(String name, boolean threadSafe);
    public abstract MouseDataVal createVal(String name, CustomType<?> value);

    public abstract void writeData(MouseData data, OutputStream out, MouseDataOptions options) throws IOException;
    public abstract void writeData(MouseData data, Path path, MouseDataOptions options) throws IOException;
    public abstract void writeData(MouseData data, FriendlyByteBuf buf, MouseDataOptions options) throws IOException;
    public abstract byte[] writeDataToBytes(MouseData data, MouseDataOptions options) throws IOException;

    public abstract MouseData readData(InputStream in, boolean threadSafe) throws IOException;
    public abstract MouseData readData(Path path, boolean threadSafe) throws IOException;
    public abstract MouseData readData(FriendlyByteBuf buf, boolean threadSafe) throws IOException;
    public abstract MouseData readData(byte[] bytes, boolean threadSafe) throws IOException;
}