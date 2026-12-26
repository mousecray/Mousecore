/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event;

import javax.annotation.Nullable;
import java.util.*;

public final class MouseEventOrder {
    private final Rule                                   global   = new Rule();
    private final Map<Class<? extends MouseEvent>, Rule> perEvent = new HashMap<>();

    public MouseEventOrder afterMod(String... modIds) {
        global.afterMod(modIds);
        return this;
    }

    public MouseEventOrder beforeMod(String... modIds) {
        global.beforeMod(modIds);
        return this;
    }

    public MouseEventOrder afterListener(Class<?>... listenerClasses) {
        global.afterListener(listenerClasses);
        return this;
    }

    public MouseEventOrder beforeListener(Class<?>... listenerClasses) {
        global.beforeListener(listenerClasses);
        return this;
    }

    public MouseEventOrder receiveCanceled(boolean receiveCanceled) {
        global.receiveCanceled(receiveCanceled);
        return this;
    }

    public MouseEventOrder first() {
        global.first();
        return this;
    }

    public MouseEventOrder last() {
        global.last();
        return this;
    }

    public MouseEventOrder normal() {
        global.normal();
        return this;
    }

    public Rule forEvent(Class<? extends MouseEvent> eventClass) {
        return perEvent.computeIfAbsent(eventClass, k -> new Rule());
    }

    public ResolvedRule resolve(Class<? extends MouseEvent> eventClass) {
        Rule specific = perEvent.get(eventClass);
        if (specific == null) {
            return new ResolvedRule(
                    Set.copyOf(global.afterMods),
                    Set.copyOf(global.beforeMods),
                    Set.copyOf(global.afterListeners),
                    Set.copyOf(global.beforeListeners),
                    global.receiveCanceled != null && global.receiveCanceled,
                    global.anchor != null ? global.anchor : Anchor.NORMAL
            );
        }

        Set<String> afterMods = new LinkedHashSet<>(global.afterMods);
        afterMods.addAll(specific.afterMods);

        Set<String> beforeMods = new LinkedHashSet<>(global.beforeMods);
        beforeMods.addAll(specific.beforeMods);

        Set<Class<?>> afterListeners = new LinkedHashSet<>(global.afterListeners);
        afterListeners.addAll(specific.afterListeners);

        Set<Class<?>> beforeListeners = new LinkedHashSet<>(global.beforeListeners);
        beforeListeners.addAll(specific.beforeListeners);

        boolean receiveCanceled = specific.receiveCanceled != null
                ? specific.receiveCanceled
                : (global.receiveCanceled != null && global.receiveCanceled);

        Anchor anchor = specific.anchor != null
                ? specific.anchor
                : (global.anchor != null ? global.anchor : Anchor.NORMAL);

        return new ResolvedRule(
                Collections.unmodifiableSet(afterMods),
                Collections.unmodifiableSet(beforeMods),
                Collections.unmodifiableSet(afterListeners),
                Collections.unmodifiableSet(beforeListeners),
                receiveCanceled,
                anchor
        );
    }

    public static final class Rule {
        private final     Set<String>   afterMods       = new LinkedHashSet<>();
        private final     Set<String>   beforeMods      = new LinkedHashSet<>();
        private final     Set<Class<?>> afterListeners  = new LinkedHashSet<>();
        private final     Set<Class<?>> beforeListeners = new LinkedHashSet<>();
        @Nullable private Boolean       receiveCanceled;
        @Nullable private Anchor        anchor;

        public Rule afterMod(String... modIds) {
            for (String modId : modIds) {
                if (modId != null && !modId.isEmpty()) afterMods.add(modId);
            }
            return this;
        }

        public Rule beforeMod(String... modIds) {
            for (String modId : modIds) {
                if (modId != null && !modId.isEmpty()) beforeMods.add(modId);
            }
            return this;
        }

        public Rule afterListener(Class<?>... listenerClasses) {
            for (Class<?> clazz : listenerClasses) {
                if (clazz != null) afterListeners.add(clazz);
            }
            return this;
        }

        public Rule beforeListener(Class<?>... listenerClasses) {
            for (Class<?> clazz : listenerClasses) {
                if (clazz != null) beforeListeners.add(clazz);
            }
            return this;
        }

        public Rule receiveCanceled(boolean receiveCanceled) {
            this.receiveCanceled = receiveCanceled;
            return this;
        }

        public Rule first() {
            anchor = Anchor.FIRST;
            return this;
        }

        public Rule last() {
            anchor = Anchor.LAST;
            return this;
        }

        public Rule normal() {
            anchor = Anchor.NORMAL;
            return this;
        }
    }

    public record ResolvedRule(
            Set<String> afterMods,
            Set<String> beforeMods,
            Set<Class<?>> afterListeners,
            Set<Class<?>> beforeListeners,
            boolean receiveCanceled,
            Anchor anchor
    ) { }

    public enum Anchor {
        FIRST,
        NORMAL,
        LAST
    }
}