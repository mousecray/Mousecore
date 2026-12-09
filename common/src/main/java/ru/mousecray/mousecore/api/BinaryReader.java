package ru.mousecray.mousecore.api;

import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.data.io.MouseDataInput;

import java.io.IOException;

@FunctionalInterface
public interface BinaryReader<R extends CustomType<?>> {
    R read(MouseDataInput in) throws IOException;
}
