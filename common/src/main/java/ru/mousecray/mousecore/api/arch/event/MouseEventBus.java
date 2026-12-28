/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.event;

import org.apache.logging.log4j.LogManager;
import ru.mousecray.mousecore.api.log.ConsoleColor;
import ru.mousecray.mousecore.api.log.LogPrefixes;
import ru.mousecray.mousecore.api.log.MouseLogger;
import ru.mousecray.mousecore.api.platform.PlatformHelper;
import ru.mousecray.mousecore.api.utils.MouseReflection;
import ru.mousecray.mousecore.api.utils.MouseSide;

import javax.annotation.Nullable;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

public final class MouseEventBus {
    private static final Map<Class<? extends MouseEvent>, List<RegisteredListener>> RAW           = new ConcurrentHashMap<>();
    private static final Map<Class<? extends MouseEvent>, RegisteredListener[]>     COMPILED      = new ConcurrentHashMap<>();
    private static final AtomicInteger                                              ORDER_COUNTER = new AtomicInteger();
    private static final MouseLogger                                                LOGGER        = new MouseLogger(LogManager.getLogger("MouseEvents"), "[${value}]", ConsoleColor.BLUE);

    private MouseEventBus() { }

    public static synchronized <L extends MouseEventListener> void register(
            String modId, MouseSide side, Class<L> listenerInterface,
            L listener, @Nullable Consumer<MouseEventOrder> orderConfigurer
    ) {
        List<MouseReflection.ConsumerBinding<MouseEvent>> bindings = MouseReflection.scanOverriddenConsumers(
                listenerInterface,
                listener,
                MouseEvent.class,
                MouseEventListener.class,
                LOGGER
        );
        if (bindings.isEmpty()) return;

        MouseEventOrder order = new MouseEventOrder();
        listener.configureOrder(order);
        if (orderConfigurer != null) orderConfigurer.accept(order);

        Class<?> listenerClass = listener.getClass();
        for (MouseReflection.ConsumerBinding<MouseEvent> binding : bindings) {
            Class<? extends MouseEvent>  eventClass = binding.argType();
            MouseEventOrder.ResolvedRule rule       = order.resolve(eventClass);
            RegisteredListener entry = new RegisteredListener(
                    modId,
                    listenerClass,
                    side,
                    binding.invoker(),
                    rule,
                    ORDER_COUNTER.getAndIncrement()
            );
            List<RegisteredListener> list = RAW.computeIfAbsent(eventClass, k -> new ArrayList<>());
            list.add(entry);
            COMPILED.put(eventClass, sortListeners(eventClass, list, LOGGER));
        }
    }

    public static boolean hasListeners(Class<? extends MouseEvent> eventClass) {
        RegisteredListener[] arr = COMPILED.get(eventClass);
        return arr != null && arr.length > 0;
    }

    public static <T extends MouseEvent> T post(T event) {
        MouseSide eventSide = event.getSide();
        boolean   isClient  = PlatformHelper.getInstance().isClientSide();
        if (eventSide == MouseSide.CLIENT && !isClient) {
            throw new IllegalStateException("Client-only event posted on dedicated server: " + event.getClass().getName());
        }

        RegisteredListener[] arr = COMPILED.get(event.getClass());
        if (arr == null || arr.length == 0) return event;

        boolean cancelable = event.isCancelable();
        for (RegisteredListener entry : arr) {
            if (entry.side == MouseSide.CLIENT && !isClient) continue;
            if (cancelable && event.isCanceled() && !entry.rule.receiveCanceled()) continue;
            entry.invoker.accept(event);
        }
        return event;
    }

    private static RegisteredListener[] sortListeners(Class<? extends MouseEvent> eventClass, List<RegisteredListener> raw, MouseLogger logger) {
        int n = raw.size();
        if (n <= 1) return raw.toArray(new RegisteredListener[0]);

        List<Set<Integer>> adj      = new ArrayList<>(n);
        int[]              inDegree = new int[n];
        for (int i = 0; i < n; ++i) adj.add(new LinkedHashSet<>());

        for (int i = 0; i < n; ++i) {
            RegisteredListener           current = raw.get(i);
            MouseEventOrder.ResolvedRule rule    = current.rule;
            for (int j = 0; j < n; ++j) {
                if (i == j) continue;
                RegisteredListener other = raw.get(j);

                boolean mustRunAfterOther = rule.afterMods().contains(other.modId)
                        || matchesAnyClass(rule.afterListeners(), other.listenerClass);
                if (mustRunAfterOther && adj.get(j).add(i)) {
                    inDegree[i]++;
                }

                boolean mustRunBeforeOther = rule.beforeMods().contains(other.modId)
                        || matchesAnyClass(rule.beforeListeners(), other.listenerClass);
                if (mustRunBeforeOther && adj.get(i).add(j)) {
                    inDegree[j]++;
                }
            }
        }

        PriorityQueue<Integer> queue = new PriorityQueue<>((a, b) -> {
            RegisteredListener la  = raw.get(a);
            RegisteredListener lb  = raw.get(b);
            int                cmp = Integer.compare(la.rule.anchor().ordinal(), lb.rule.anchor().ordinal());
            if (cmp != 0) return cmp;
            return Integer.compare(la.index, lb.index);
        });

        for (int i = 0; i < n; ++i) {
            if (inDegree[i] == 0) queue.add(i);
        }

        RegisteredListener[] sorted = new RegisteredListener[n];
        int                  outIdx = 0;
        while (!queue.isEmpty()) {
            int idx = queue.poll();
            sorted[outIdx++] = raw.get(idx);
            for (int next : adj.get(idx)) {
                inDegree[next]--;
                if (inDegree[next] == 0) queue.add(next);
            }
        }

        if (outIdx != n) {
            logger.atError()
                    .withPrefix(LogPrefixes.INIT)
                    .log("Cyclic event ordering dependency detected for event '{0}', falling back to anchor/registration order", eventClass.getName());
            RegisteredListener[] fallback = raw.toArray(new RegisteredListener[0]);
            Arrays.sort(fallback, Comparator.comparingInt((RegisteredListener a) ->
                    a.rule.anchor().ordinal()).thenComparingInt(a -> a.index));
            return fallback;
        }
        return sorted;
    }

    private static boolean matchesAnyClass(Set<Class<?>> targets, Class<?> candidate) {
        if (targets.isEmpty()) return false;
        for (Class<?> target : targets) {
            if (target.isAssignableFrom(candidate)) return true;
        }
        return false;
    }

    private record RegisteredListener(
            String modId,
            Class<?> listenerClass,
            MouseSide side,
            Consumer<MouseEvent> invoker,
            MouseEventOrder.ResolvedRule rule,
            int index
    ) { }
}