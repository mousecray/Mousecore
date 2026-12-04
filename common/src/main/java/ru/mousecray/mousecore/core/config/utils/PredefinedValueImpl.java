/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.core.config.utils;

import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.config.utils.ConfigLang;
import ru.mousecray.mousecore.api.config.utils.PredefinedValue;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReferenceFieldUpdater;
import java.util.function.UnaryOperator;

@ParametersAreNonnullByDefault
public final class PredefinedValueImpl<T> implements PredefinedValue<T> {
    @SuppressWarnings("rawtypes")
    private static final AtomicReferenceFieldUpdater<PredefinedValueImpl, DisplayName> NAME_UPDATER =
            AtomicReferenceFieldUpdater.newUpdater(PredefinedValueImpl.class, DisplayName.class, "name");

    @Nonnull private volatile DisplayName name;
    private final             T           value;

    public PredefinedValueImpl(DisplayName name, T value) {
        this.name = Objects.requireNonNull(name);
        this.value = value;
    }

    @Override @Nonnull public DisplayName getName() { return name; }
    @Override public T getValue()                   { return value; }

    @SuppressWarnings("UnusedReturnValue")
    public DisplayName updateName(UnaryOperator<DisplayName> updater) {
        return NAME_UPDATER.updateAndGet(this, updater);
    }

    public void refreshLanguage(ConfigLang active, ConfigLang fallback) {
        NAME_UPDATER.updateAndGet(this, current -> current.forLanguage(active, fallback));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PredefinedValue<?> that)) return false;
        return name.equals(that.getName()) && Objects.equals(value, that.getValue());
    }

    @Override public int hashCode()             { return Objects.hash(name, value); }

    @Override @Nonnull public String toString() { return "PredefinedValueImpl{name=" + name + ", value=" + value + '}'; }
}