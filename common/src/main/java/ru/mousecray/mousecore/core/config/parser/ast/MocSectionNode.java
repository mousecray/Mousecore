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
public final class MocSectionNode implements MocNode {
    private final     String          name;
    private final     int             depth;
    private final     MocMetadata     metadata;
    private final     SourcePosition  position;
    private final     List<MocNode>   children = new ArrayList<>();
    @Nullable private MocDisablerNode disabler;
    private           boolean         isClosed = false; // is closed by symbol '└'

    public MocSectionNode(String name, int depth, MocMetadata metadata, SourcePosition position) {
        this.name = Objects.requireNonNull(name);
        this.depth = depth;
        this.metadata = Objects.requireNonNull(metadata);
        this.position = Objects.requireNonNull(position);
    }

    public String getName()                                     { return name; }
    @Override public int depth()                                { return depth; }
    public MocMetadata getMetadata()                            { return metadata; }
    @Override public SourcePosition position()                  { return position; }

    @Nullable public MocDisablerNode getDisabler()              { return disabler; }
    public void setDisabler(@Nullable MocDisablerNode disabler) { this.disabler = disabler; }

    public List<MocNode> getChildren()                          { return Collections.unmodifiableList(children); }
    public void addChild(MocNode child)                         { children.add(Objects.requireNonNull(child)); }

    public boolean isClosed()                                   { return isClosed; }
    public void setClosed(boolean closed)                       { isClosed = closed; }

    public void replaceLastChild(MocNode newNode) {
        Objects.requireNonNull(newNode);
        if (!children.isEmpty()) children.set(children.size() - 1, newNode);
    }
}