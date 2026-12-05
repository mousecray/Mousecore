/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.parser.ast;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.core.config.parser.lexer.SourcePosition;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public final class MocDocumentNode implements MocNode {
    private final List<MocNode> children       = new ArrayList<>();
    private final List<String>  headerComments = new ArrayList<>();

    @Nullable private Integer schemaVersion;
    @Nullable private String  languageCode;

    @Override public SourcePosition position()              { return SourcePosition.UNKNOWN; }
    @Override public int depth()                            { return 0; }

    public List<MocNode> getChildren()                      { return Collections.unmodifiableList(children); }
    public void addChild(MocNode child)                     { children.add(Objects.requireNonNull(child)); }

    public List<String> getHeaderComments()                 { return Collections.unmodifiableList(headerComments); }
    public void addHeaderComment(String c)                  { headerComments.add(Objects.requireNonNull(c)); }

    @Nullable public Integer getSchemaVersion()             { return schemaVersion; }
    public void setSchemaVersion(@Nullable Integer version) { schemaVersion = version; }

    @Nullable public String getLanguageCode()               { return languageCode; }
    public void setLanguageCode(@Nullable String langCode)  { languageCode = langCode; }
}