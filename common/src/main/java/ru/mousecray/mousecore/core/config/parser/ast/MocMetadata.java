/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.core.config.parser.ast;

import ru.mousecray.mousecore.api.anno.MethodReturnsNonnullByDefault;
import ru.mousecray.mousecore.api.config.utils.ConfigSide;
import ru.mousecray.mousecore.api.config.utils.ConfigState;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.*;

@ParametersAreNonnullByDefault
@MethodReturnsNonnullByDefault
public final class MocMetadata {
    private final List<String>            comments           = new ArrayList<>();
    private final Set<ConfigState>        states             = EnumSet.noneOf(ConfigState.class);
    private final List<MocConstraintNode> constraints        = new ArrayList<>();
    private final Map<String, String>     predefinedVariants = new LinkedHashMap<>();

    @Nullable private String     declaredType;
    @Nullable private String     declaredRange;
    @Nullable private String     declaredDefault;
    @Nullable private String     declaredRules;
    @Nullable private ConfigSide declaredSide;

    public List<String> getComments()                              { return Collections.unmodifiableList(comments); }
    public void addComment(String comment)                         { comments.add(Objects.requireNonNull(comment)); }
    public Set<ConfigState> getStates()                            { return Collections.unmodifiableSet(states); }
    public void addState(ConfigState state)                        { states.add(Objects.requireNonNull(state)); }
    public List<MocConstraintNode> getConstraints()                { return Collections.unmodifiableList(constraints); }
    public void addConstraint(MocConstraintNode constraint)        { constraints.add(Objects.requireNonNull(constraint)); }
    public Map<String, String> getPredefinedVariants()             { return Collections.unmodifiableMap(predefinedVariants); }
    public void addPredefinedVariant(String name, String value)    { predefinedVariants.put(Objects.requireNonNull(name), Objects.requireNonNull(value)); }

    @Nullable public String getDeclaredType()                      { return declaredType; }
    public void setDeclaredType(@Nullable String declaredType)     { this.declaredType = declaredType; }

    @Nullable public String getDeclaredRange()                     { return declaredRange; }
    public void setDeclaredRange(@Nullable String declaredRange)   { this.declaredRange = declaredRange; }

    @Nullable public String getDeclaredDefault()                   { return declaredDefault; }
    public void setDeclaredDefault(@Nullable String def)           { declaredDefault = def; }

    @Nullable public String getDeclaredRules()                     { return declaredRules; }
    public void setDeclaredRules(@Nullable String declaredRules)   { this.declaredRules = declaredRules; }

    @Nullable public ConfigSide getDeclaredSide()                  { return declaredSide; }
    public void setDeclaredSide(@Nullable ConfigSide declaredSide) { this.declaredSide = declaredSide; }

    public boolean isEmpty() {
        return comments.isEmpty() && states.isEmpty() && constraints.isEmpty()
                && predefinedVariants.isEmpty() && declaredType == null
                && declaredRange == null && declaredDefault == null
                && declaredRules == null && declaredSide == null;
    }
}