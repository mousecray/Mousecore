/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.parser;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.utils.PredefinedValue;
import ru.mousecray.mousecore.api.customtype.CustomType;
import ru.mousecray.mousecore.api.customtype.TupleType;
import ru.mousecray.mousecore.api.customtype.type.IValType;
import ru.mousecray.mousecore.api.customtype.values.collection.SimpleListType;
import ru.mousecray.mousecore.api.customtype.values.collection.SimpleMatrixType;
import ru.mousecray.mousecore.api.customtype.values.collection.SimpleTableType;
import ru.mousecray.mousecore.api.customtype.values.collection.SimpleTupleType;
import ru.mousecray.mousecore.api.customtype.values.logic.ConditionalValType;
import ru.mousecray.mousecore.api.utils.MouseStrings;
import ru.mousecray.mousecore.core.config.val.ConfigValImpl;
import ru.mousecray.mousecore.core.config.val.base.ConfigValSimpleListImpl;
import ru.mousecray.mousecore.core.config.val.container.ConfigValMapImpl;
import ru.mousecray.mousecore.core.config.val.container.ConfigValMatrixImpl;
import ru.mousecray.mousecore.core.config.val.container.ConfigValTableImpl;
import ru.mousecray.mousecore.core.config.val.container.ConfigValTupleImpl;
import ru.mousecray.mousecore.core.config.val.minecraft.ConfigValTagImpl;
import ru.mousecray.mousecore.core.config.val.other.ConfigValExpressionImpl;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public final class MocValueFormatter {

    private MocValueFormatter() { }

    /**
     * Converts a ConfigVal value into .moc strings (single-line and multi-line output are supported).
     * The first line goes immediately after '→ ', subsequent lines are output with '│' indents.
     *
     * @param configVal    the ConfigVal to format
     * @param maxLineWidth the maximum line width
     * @return a list of formatted lines
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static List<String> formatValueForFile(ConfigValImpl configVal, int maxLineWidth) {
        // 1. If the value matches a predefined alias, output its name
        CustomType<?>      rawVal = (CustomType<?>) configVal.value;
        PredefinedValue<?> pv     = configVal.getCurrConfigureFromValue(rawVal);
        if (pv != null) {
            return List.of(pv.getName().getDisplayName());
        }

        IValType type = configVal.getType();

        // 2. Map: ◫ ⸨ key ⋙ val ⸩
        if (configVal instanceof ConfigValMapImpl mapVal) {
            Map<?, ?> map = ((ru.mousecray.mousecore.api.customtype.MapType<?, ?, ?>) rawVal).asMap();
            return formatMap(map, maxLineWidth);
        }

        // 3. Table or Matrix: ▦ 【 ⟦ col1 ∥ col2 ⟧ 】
        if (configVal instanceof ConfigValTableImpl) {
            List<? extends TupleType<?>> rows = ((SimpleTableType) rawVal).asRows();
            return formatTableRows(rows, maxLineWidth);
        }
        if (configVal instanceof ConfigValMatrixImpl) {
            List<? extends TupleType<?>> rows = ((SimpleMatrixType) rawVal).asRows();
            return formatTableRows(rows, maxLineWidth);
        }

        // 4. Tuple: ⧉ ⟦ el1 ∥ el2 ⟧
        if (configVal instanceof ConfigValTupleImpl) {
            List<CustomType<?>> elements = ((SimpleTupleType) rawVal).asList();
            return List.of(ConfigParser.tupleStart + " " + formatTupleRow(elements));
        }

        // 5. Expression: ⅀ formula
        if (configVal instanceof ConfigValExpressionImpl) {
            return List.of(ConfigParser.exprStart + " " + rawVal.toString());
        }

        // 6. Tag: #namespace:path
        if (configVal instanceof ConfigValTagImpl) {
            String s = rawVal.toString();
            return List.of(s.startsWith(ConfigParser.tagStart) ? s : ConfigParser.tagStart + s);
        }

        // 7. Simple list: v1, v2, !v3 (with line breaks if long)
        if (configVal instanceof ConfigValSimpleListImpl listVal) {
            SimpleListType<?> list = (SimpleListType<?>) rawVal;
            return formatSimpleList(list, maxLineWidth);
        }

        // 8. Regular or single-line types (including NBT, Vector3, Range, Color, etc.)
        String str = rawVal.toString();
        if (str.contains("\n")) {
            return List.of(str.split("\r?\n"));
        }
        return List.of(str);
    }

    private static List<String> formatMap(Map<?, ?> map, int maxLineWidth) {
        if (map.isEmpty()) {
            return List.of(ConfigParser.mapStart + " " + ConfigParser.mapOpen + ConfigParser.mapClose);
        }

        List<String> entries  = new ArrayList<>(map.size());
        int          totalLen = 0;
        for (Map.Entry<?, ?> e : map.entrySet()) {
            String entryStr = e.getKey() + " " + ConfigParser.mapArrow + " " + e.getValue();
            entries.add(entryStr);
            totalLen += entryStr.length() + 2;
        }

        if (entries.size() <= 3 && totalLen <= maxLineWidth) {
            return List.of(ConfigParser.mapStart + " " + ConfigParser.mapOpen + " "
                    + String.join(", ", entries) + " " + ConfigParser.mapClose);
        }

        List<String> lines = new ArrayList<>(entries.size() + 2);
        lines.add(ConfigParser.mapStart + " " + ConfigParser.mapOpen);
        for (int i = 0; i < entries.size(); i++) {
            lines.add(entries.get(i) + (i < entries.size() - 1 ? "," : ""));
        }
        lines.add(ConfigParser.mapClose);
        return lines;
    }

    private static List<String> formatTableRows(List<? extends TupleType<?>> rows, int maxLineWidth) {
        if (rows.isEmpty()) {
            return List.of(ConfigParser.tableStart + " " + ConfigParser.tableOpen + ConfigParser.tableClose);
        }

        List<String> formattedRows = new ArrayList<>(rows.size());
        int          totalLen      = 0;
        for (TupleType<?> row : rows) {
            String rStr = formatTupleRow(row.asList());
            formattedRows.add(rStr);
            totalLen += rStr.length() + 1;
        }

        if (rows.size() == 1 && totalLen <= maxLineWidth) {
            return List.of(ConfigParser.tableStart + " " + ConfigParser.tableOpen + " "
                    + formattedRows.get(0) + " " + ConfigParser.tableClose);
        }

        List<String> lines = new ArrayList<>(formattedRows.size() + 2);
        lines.add(ConfigParser.tableStart + " " + ConfigParser.tableOpen);
        lines.addAll(formattedRows);
        lines.add(ConfigParser.tableClose);
        return lines;
    }

    private static String formatTupleRow(List<CustomType<?>> elements) {
        StringBuilder sb = new StringBuilder(ConfigParser.rowOpen).append(' ');
        for (int i = 0; i < elements.size(); i++) {
            if (i > 0) sb.append(' ').append(ConfigParser.columnSep).append(' ');
            sb.append(elements.get(i).toString());
        }
        return sb.append(' ').append(ConfigParser.rowClose).toString();
    }

    private static List<String> formatSimpleList(SimpleListType<?> list, int maxLineWidth) {
        List<? extends ConditionalValType<?>> items = list.asList();
        if (items.isEmpty()) return List.of("");

        List<String> strItems = new ArrayList<>(items.size());
        for (ConditionalValType<?> item : items) {
            String prefix = item.isAnti().isTrue() ? "!" : "";
            strItems.add(prefix + item.getValue().toString());
        }

        String singleLine = String.join(", ", strItems);
        if (singleLine.length() <= maxLineWidth) {
            return List.of(singleLine);
        }

        List<String>  lines = new ArrayList<>();
        StringBuilder cur   = new StringBuilder();
        for (int i = 0; i < strItems.size(); i++) {
            String token = strItems.get(i) + (i < strItems.size() - 1 ? "," : "");
            if (!cur.isEmpty() && cur.length() + 1 + token.length() > maxLineWidth) {
                lines.add(cur.toString());
                cur.setLength(0);
            }
            if (!cur.isEmpty()) cur.append(' ');
            cur.append(token);
        }
        if (!cur.isEmpty()) lines.add(cur.toString());
        return lines;
    }

    // ==================== Normalizing read values for CustomType ====================

    /**
     * Converts a pretty .moc string into the classic format understood by CustomType.parse / fromString.
     * Also supports the case when the user entered the value with regular ASCII characters.
     *
     * @param configVal the ConfigVal for which the value is being normalized
     * @param raw       the raw string value
     * @return the normalized string
     */
    public static String normalizeRawValueForType(ConfigValImpl<?> configVal, String raw) {
        String clean = MouseStrings.trimWith(raw, true, '\t');
        if (clean == null || clean.isEmpty()) return "";

        // If this is a predefined name (alias), return it as is for matching in setValueRaw
        if (configVal.canBeConfigured()) {
            for (PredefinedValue<?> pv : configVal.getConfigureValues()) {
                if (pv.getName().matches(clean)) return clean;
            }
        }

        // Map: ◫ ⸨ k ⋙ v ⸩ -> { k -> v }
        if (configVal instanceof ConfigValMapImpl) {
            String s = stripPrefix(clean, ConfigParser.mapStart);
            s = s.replace(ConfigParser.mapOpen, "{")
                    .replace(ConfigParser.mapClose, "}")
                    .replace(ConfigParser.mapArrow, "->")
                    .replace("\r\n", " ")
                    .replace("\n", " ");
            return s.trim();
        }

        // Table / Matrix: ▦ 【 ⟦ a ∥ b ⟧ ⟦ c ∥ d ⟧ 】 -> [(a, b); (c, d)]
        if (configVal instanceof ConfigValTableImpl || configVal instanceof ConfigValMatrixImpl) {
            String s = stripPrefix(clean, ConfigParser.tableStart);
            s = s.replace(ConfigParser.tableOpen, "[")
                    .replace(ConfigParser.tableClose, "]")
                    .replace("\r\n", " ")
                    .replace("\n", " ");
            // Insert ';' between adjacent rows ⟧ ⟦ if they are on the same line
            s = s.replaceAll(ConfigParser.rowClose + "\\s*" + ConfigParser.rowOpen, "); (");
            s = s.replace(ConfigParser.rowOpen, "(")
                    .replace(ConfigParser.rowClose, ")")
                    .replace(ConfigParser.columnSep, ",");
            return s.trim();
        }

        // Tuple: ⧉ ⟦ a ∥ b ⟧ -> (a, b)
        if (configVal instanceof ConfigValTupleImpl) {
            String s = stripPrefix(clean, ConfigParser.tupleStart);
            s = s.replace(ConfigParser.rowOpen, "(")
                    .replace(ConfigParser.rowClose, ")")
                    .replace(ConfigParser.columnSep, ",")
                    .replace("\r\n", " ")
                    .replace("\n", " ");
            return s.trim();
        }

        // Expression: ⅀ expr -> expr
        if (configVal instanceof ConfigValExpressionImpl) {
            return stripPrefix(clean, ConfigParser.exprStart).trim();
        }

        // SimpleList: remove line breaks after multi-line reading so that trimWith in SimpleListType does not stumble on \n
        if (configVal instanceof ConfigValSimpleListImpl) {
            return clean.replace("\r\n", " ").replace("\n", " ").trim();
        }

        return clean;
    }

    private static String stripPrefix(String input, String prefix) {
        String trimmed = input.trim();
        if (trimmed.startsWith(prefix)) {
            return trimmed.substring(prefix.length()).trim();
        }
        return trimmed;
    }
}