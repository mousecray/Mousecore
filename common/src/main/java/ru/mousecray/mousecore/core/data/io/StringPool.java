/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.core.data.io;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public final class StringPool {
    private StringPool() { }

    public static final class Writer {
        private final Map<String, Integer> stringToId = new HashMap<>();
        private final List<String>         idToString = new ArrayList<>();

        public int getOrAdd(@Nullable String str) {
            if (str == null) return -1;
            Integer existing = stringToId.get(str);
            if (existing != null) return existing;

            int id = idToString.size();
            stringToId.put(str, id);
            idToString.add(str);
            return id;
        }

        public void writeTo(DataOutput out) throws IOException {
            MouseDataOutputStream.writeVarIntStatic(out, idToString.size());
            for (String s : idToString) {
                byte[] bytes = s.getBytes(StandardCharsets.UTF_8);
                MouseDataOutputStream.writeVarIntStatic(out, bytes.length);
                out.write(bytes);
            }
        }

        public int size() {
            return idToString.size();
        }
    }

    public static final class Reader {
        private final String[] pool;

        private Reader(String[] pool) {
            this.pool = pool;
        }

        public static Reader readFrom(DataInput in) throws IOException {
            int count = MouseDataInputStream.readVarIntStatic(in);
            if (count < 0 || count > 1_000_000) {
                throw new IOException("Corrupted StringPool size: " + count);
            }
            String[] pool = new String[count];
            for (int i = 0; i < count; i++) {
                int    len   = MouseDataInputStream.readVarIntStatic(in);
                byte[] bytes = new byte[len];
                in.readFully(bytes);
                pool[i] = new String(bytes, StandardCharsets.UTF_8);
            }
            return new Reader(pool);
        }

        @Nullable
        public String get(int id) {
            if (id < 0 || id >= pool.length) return null;
            return pool[id];
        }

        public int size() {
            return pool.length;
        }
    }
}