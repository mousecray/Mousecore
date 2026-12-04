/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mousecore.api.container;

import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.config.utils.ConfigLang;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

@SuppressWarnings({ "ClassEscapesDefinedScope" })
@ParametersAreNonnullByDefault
public class ImmutableDisplayNameMap<V> implements Iterable<ImmutableDisplayNameMap.Entry<V>> {
    static final int   DEFAULT_INITIAL_CAPACITY = 4;
    static final int   MAXIMUM_CAPACITY         = 1 << 30;
    static final float DEFAULT_LOAD_FACTOR      = 0.75f;

    @Nullable protected Node<V> head, tail;
    @Nullable protected Node<V>[]                table;
    protected           int                      size;
    protected           int                      threshold;
    protected final     int                      initialCapacity;
    @Nullable protected DisplayNameCollection<V> values;

    @SuppressWarnings({ "unchecked", "CopyConstructorMissesField" })
    public ImmutableDisplayNameMap(ImmutableDisplayNameMap<V> other) {
        initialCapacity = other.initialCapacity;
        if (other.size > 0 && other.table != null) {
            int cap = other.table.length;
            table = (Node<V>[]) new Node[cap];
            threshold = other.threshold;
            int mask = cap - 1;

            for (Node<V> e = other.head; e != null; e = e.next) {
                Node<V> copy = new Node<>(e.hash, e.key, e.value);
                linkLast(copy);
                int idx = e.hash & mask;
                copy.bucketNext = table[idx];
                table[idx] = copy;
                ++size;
            }
        }
    }

    @SuppressWarnings("unchecked")
    public ImmutableDisplayNameMap(DisplayName name, V value) {
        this(DEFAULT_INITIAL_CAPACITY);
        Objects.requireNonNull(name);
        int       cap = initialCapacity;
        Node<V>[] tab = (Node<V>[]) new Node[cap];
        table = tab;
        threshold = cap >= MAXIMUM_CAPACITY ? Integer.MAX_VALUE : (int) (cap * DEFAULT_LOAD_FACTOR);
        int     hash = hashInternalName(name.getInternalName());
        Node<V> node = new Node<>(hash, name, value);
        linkLast(node);
        tab[hash & (cap - 1)] = node;
        size = 1;
    }

    public ImmutableDisplayNameMap(int initialCapacity) {
        this.initialCapacity = initialCapacity > 0 ? tableSizeFor(initialCapacity) : DEFAULT_INITIAL_CAPACITY;
    }

    public ImmutableDisplayNameMap() {
        initialCapacity = DEFAULT_INITIAL_CAPACITY;
    }

    protected static int hashInternalName(String internalName) {
        int h = internalName.hashCode();
        return h ^ (h >>> 16);
    }

    protected static int tableSizeFor(int cap) {
        int n = -1 >>> Integer.numberOfLeadingZeros(cap - 1);
        return (n < 0) ? 1 : (n >= MAXIMUM_CAPACITY) ? MAXIMUM_CAPACITY : n + 1;
    }

    protected void linkLast(Node<V> node) {
        Node<V> t = tail;
        node.prev = t;
        tail = node;
        if (t == null) head = node;
        else t.next = node;
    }

    protected void unlink(Node<V> node) {
        Node<V> p = node.prev;
        Node<V> n = node.next;
        if (p == null) head = n;
        else {
            p.next = n;
            node.prev = null;
        }
        if (n == null) tail = p;
        else {
            n.prev = p;
            node.next = null;
        }
    }

    public boolean isEmpty() { return size <= 0; }

    protected boolean equalsInternalName(Node<V> node, DisplayName name) {
        return node.key.getInternalName().equals(name.getInternalName());
    }

    protected boolean equalsDisplayName(Node<V> node, DisplayName name) {
        return node.key.matchesDisplayName(name.getDisplayName())
                || node.key.matchesDisplayName(name.getDefaultDisplayName());
    }

    @Nullable public V getFirst() { return head != null ? head.value : null; }
    @Nullable public V getLast()  { return tail != null ? tail.value : null; }

    protected static final class Node<NodeV> {
        int hash;
        @Nullable Node<NodeV> prev, next;
        @Nullable Node<NodeV> bucketNext;
        @Nonnull  DisplayName key;
        NodeV value;

        public Node(int hash, DisplayName key, NodeV value) {
            this.hash = hash;
            this.key = key;
            this.value = value;
        }
    }

    public record Entry<EntryV>(DisplayName key, EntryV value) { }

    @Nullable @SuppressWarnings({ "UnusedReturnValue" })
    public Entry<V> put(DisplayName key, V value) {
        throw new UnsupportedOperationException();
    }

    @Nullable @SuppressWarnings({ "UnusedReturnValue" })
    public Entry<V> remove(DisplayName key) {
        throw new UnsupportedOperationException();
    }

    @Nullable
    protected Node<V> getNodeByInternalName(String internalName) {
        if (size == 0 || table == null) return null;
        int hash = hashInternalName(internalName);
        int idx  = (table.length - 1) & hash;
        for (Node<V> e = table[idx]; e != null; e = e.bucketNext) {
            if (e.hash == hash && e.key.getInternalName().equals(internalName)) {
                return e;
            }
        }
        return null;
    }

    @Nullable
    public V get(DisplayName name) {
        Node<V> node = getNodeByInternalName(name.getInternalName());
        if (node != null) return node.value;
        for (Node<V> e = head; e != null; e = e.next) {
            if (e.key.equals(name)) return e.value;
        }
        return null;
    }

    @Nullable
    public V getByInternalName(String name) {
        Node<V> node = getNodeByInternalName(name);
        return node != null ? node.value : null;
    }

    @Nullable
    public V getByDisplayName(String name) {
        for (Node<V> e = head; e != null; e = e.next) {
            if (e.key.matchesDisplayName(name)) return e.value;
        }
        return null;
    }

    public boolean contains(DisplayName name) {
        if (getNodeByInternalName(name.getInternalName()) != null) return true;
        for (Node<V> e = head; e != null; e = e.next) {
            if (e.key.equals(name)) return true;
        }
        return false;
    }

    public boolean containsByInternalName(String name) {
        return getNodeByInternalName(name) != null;
    }

    public boolean containsByDisplayName(String name) {
        for (Node<V> e = head; e != null; e = e.next) {
            if (e.key.matchesDisplayName(name)) return true;
        }
        return false;
    }

    public DisplayNameCollection<V> values() {
        DisplayNameCollection<V> vs = values;
        if (vs == null) {
            vs = new ImmutableValues();
            values = vs;
        }
        return vs;
    }

    @Nonnull @Override @SuppressWarnings("ClassEscapesDefinedScope")
    public ImmutableEntryIterator iterator() { return new ImmutableEntryIterator(); }

    @Override
    public Spliterator<Entry<V>> spliterator() {
        return Spliterators.spliterator(iterator(), size, Spliterator.SIZED | Spliterator.ORDERED | Spliterator.DISTINCT);
    }

    @Override @SuppressWarnings({ "ConstantConditions" })
    public void forEach(Consumer<? super Entry<V>> action) {
        if (action == null) throw new NullPointerException();
        int mc = size;
        for (Node<V> e = head; e != null; e = e.next) action.accept(new Entry<>(e.key, e.value));
        if (size != mc) throw new ConcurrentModificationException();
    }

    @SuppressWarnings({ "ConstantConditions" })
    public void forEach(BiConsumer<DisplayName, ? super V> action) {
        if (action == null) throw new NullPointerException();
        int mc = size;
        for (Node<V> e = head; e != null; e = e.next) action.accept(e.key, e.value);
        if (size != mc) throw new ConcurrentModificationException();
    }

    public int getSize() { return size; }

    abstract class ImmutableMapIterator {
        @Nullable Node<V> next;
        @Nullable Node<V> current;
        int expectedSize;

        ImmutableMapIterator() {
            next = head;
            expectedSize = size;
            current = null;
        }

        public final boolean hasNext() { return next != null; }

        @Nonnull final Entry<V> nextNode() {
            Node<V> e = next;
            if (size != expectedSize) throw new ConcurrentModificationException();
            if (e == null) throw new NoSuchElementException();
            current = e;
            next = e.next;
            return new Entry<>(e.key, e.value);
        }

        public void remove() {
            throw new UnsupportedOperationException();
        }
    }

    class ImmutableEntryIterator extends ImmutableMapIterator implements Iterator<Entry<V>> {
        @Override @Nonnull public Entry<V> next() { return nextNode(); }
    }

    class ImmutableValueIterator extends ImmutableMapIterator implements Iterator<V> {
        @Override @Nonnull public V next() { return nextNode().value(); }
    }

    final class EntryIterator extends ImmutableEntryIterator {
        @Override
        public void remove() {
            Node<V> p = current;
            if (p == null) throw new IllegalStateException();
            if (size != expectedSize) throw new ConcurrentModificationException();
            current = null;
            DisplayName key = p.key;
            ImmutableDisplayNameMap.this.remove(key);
            expectedSize = size;
        }
    }

    final class ValueIterator extends ImmutableValueIterator {
        @Override
        public void remove() {
            Node<V> p = current;
            if (p == null) throw new IllegalStateException();
            if (size != expectedSize) throw new ConcurrentModificationException();
            current = null;
            DisplayName key = p.key;
            ImmutableDisplayNameMap.this.remove(key);
            expectedSize = size;
        }
    }

    public interface DisplayNameCollection<V1> extends Iterable<V1> {
        int size();

        @Nonnull @Override Iterator<V1> iterator();

        @Override
        default Spliterator<V1> spliterator() {
            return Spliterators.spliterator(iterator(), size(), Spliterator.SIZED | Spliterator.ORDERED);
        }

        <O> ArrayList<O> toList();

        default Stream<V1> stream() { return StreamSupport.stream(spliterator(), false); }

        @Nullable
        V1 findAny(@Nullable Predicate<? super V1> action);
    }

    class ImmutableValues implements DisplayNameCollection<V> {
        @Override public final int size()                      { return size; }
        @Override @Nonnull public final Iterator<V> iterator() { return new ImmutableValueIterator(); }

        @Override @SuppressWarnings({ "ConstantConditions" })
        public final void forEach(Consumer<? super V> action) {
            if (action == null) throw new NullPointerException();
            int mc = size;
            for (Node<V> e = head; e != null; e = e.next) action.accept(e.value);
            if (size != mc) throw new ConcurrentModificationException();
        }

        @Override @SuppressWarnings({ "ConstantConditions" }) @Nullable
        public final V findAny(@Nullable Predicate<? super V> action) {
            int mc = size;
            for (Node<V> e = head; e != null; e = e.next) {
                if (action == null || action.test(e.value)) return e.value;
            }
            if (size != mc) throw new ConcurrentModificationException();
            return null;
        }

        @Override @SuppressWarnings("unchecked")
        public <O> ArrayList<O> toList() {
            ArrayList<O> list = new ArrayList<>(size);
            for (Node<V> e = head; e != null; e = e.next) list.add((O) e.value);
            return list;
        }
    }

    class Values implements DisplayNameCollection<V> {
        @Override public final int size()                      { return size; }
        @Override @Nonnull public final Iterator<V> iterator() { return new ValueIterator(); }

        @Override @SuppressWarnings({ "ConstantConditions" })
        public final void forEach(Consumer<? super V> action) {
            if (action == null) throw new NullPointerException();
            int mc = size;
            for (Node<V> e = head; e != null; e = e.next) action.accept(e.value);
            if (size != mc) throw new ConcurrentModificationException();
        }

        @Override @SuppressWarnings({ "ConstantConditions" }) @Nullable
        public final V findAny(@Nullable Predicate<? super V> action) {
            int mc = size;
            for (Node<V> e = head; e != null; e = e.next) {
                if (action == null || action.test(e.value)) return e.value;
            }
            if (size != mc) throw new ConcurrentModificationException();
            return null;
        }

        @Override @SuppressWarnings("unchecked")
        public <O> ArrayList<O> toList() {
            ArrayList<O> list = new ArrayList<>(size);
            for (Node<V> e = head; e != null; e = e.next) list.add((O) e.value);
            return list;
        }
    }

    public static class Mutable<T> extends ImmutableDisplayNameMap<T> {
        public Mutable(ImmutableDisplayNameMap<T> values) { super(values); }
        public Mutable(DisplayName name, T value)         { super(name, value); }
        public Mutable(int initialCapacity)               { super(initialCapacity); }
        public Mutable()                                  { super(); }

        public void updateKey(DisplayName newKey) {
            Objects.requireNonNull(newKey);
            Node<T> node = getNodeByInternalName(newKey.getInternalName());
            if (node != null) {
                node.key = newKey;
            }
        }

        public void refreshKeysForLanguage(ConfigLang active, ConfigLang fallback) {
            Objects.requireNonNull(active);
            Objects.requireNonNull(fallback);
            for (Node<T> e = head; e != null; e = e.next) {
                e.key = e.key.forLanguage(active, fallback);
            }
        }

        @SuppressWarnings("unchecked")
        private Node<T>[] resize() {
            Node<T>[] oldTab = table;
            int       oldCap = oldTab == null ? 0 : oldTab.length;
            int       newCap;
            if (oldCap > 0) {
                if (oldCap >= MAXIMUM_CAPACITY) {
                    threshold = Integer.MAX_VALUE;
                    return oldTab;
                }
                newCap = oldCap << 1;
            } else {
                newCap = initialCapacity;
            }
            threshold = newCap >= MAXIMUM_CAPACITY ? Integer.MAX_VALUE : (int) (newCap * DEFAULT_LOAD_FACTOR);
            Node<T>[] newTab = (Node<T>[]) new Node[newCap];
            int       mask   = newCap - 1;

            if (oldTab != null) {
                for (Node<T> e = head; e != null; e = e.next) {
                    int idx = e.hash & mask;
                    e.bucketNext = newTab[idx];
                    newTab[idx] = e;
                }
            }
            table = newTab;
            return newTab;
        }

        private void removeFromBucket(Node<T> target) {
            if (table == null) return;
            int     idx  = (table.length - 1) & target.hash;
            Node<T> prev = null;
            for (Node<T> e = table[idx]; e != null; prev = e, e = e.bucketNext) {
                if (e == target) {
                    if (prev == null) table[idx] = e.bucketNext;
                    else prev.bucketNext = e.bucketNext;
                    e.bucketNext = null;
                    return;
                }
            }
        }

        @Override @Nullable @SuppressWarnings({ "UnusedReturnValue" })
        public Entry<T> put(DisplayName key, T value) {
            Objects.requireNonNull(key);
            int hash = hashInternalName(key.getInternalName());

            if (size > 0 && table != null) {
                Node<T> existing = getNodeByInternalName(key.getInternalName());
                if (existing == null) {
                    for (Node<T> e = head; e != null; e = e.next) {
                        if (e.key.equals(key) || equalsDisplayName(e, key)) {
                            existing = e;
                            break;
                        }
                    }
                }
                if (existing != null) {
                    Entry<T> prev = new Entry<>(existing.key, existing.value);
                    if (existing.hash != hash) {
                        removeFromBucket(existing);
                        existing.hash = hash;
                        int idx = (table.length - 1) & hash;
                        existing.bucketNext = table[idx];
                        table[idx] = existing;
                    }
                    existing.key = key;
                    existing.value = value;
                    return prev;
                }
            }

            Node<T>[] tab = table;
            if (tab == null || size >= threshold) {
                tab = resize();
            }

            Node<T> node = new Node<>(hash, key, value);
            linkLast(node);
            int idx = (tab.length - 1) & hash;
            node.bucketNext = tab[idx];
            tab[idx] = node;
            ++size;

            return null;
        }

        @Override @Nullable @SuppressWarnings({ "UnusedReturnValue" })
        public Entry<T> remove(DisplayName key) {
            Objects.requireNonNull(key);
            if (size == 0 || table == null) return null;

            Node<T> target = getNodeByInternalName(key.getInternalName());
            if (target == null) {
                for (Node<T> e = head; e != null; e = e.next) {
                    if (e.key.equals(key) || equalsDisplayName(e, key)) {
                        target = e;
                        break;
                    }
                }
            }

            if (target != null) {
                removeFromBucket(target);
                unlink(target);
                --size;
                return new Entry<>(target.key, target.value);
            }
            return null;
        }

        @Override public DisplayNameCollection<T> values() {
            DisplayNameCollection<T> vs = values;
            if (vs == null) {
                vs = new Values();
                values = vs;
            }
            return vs;
        }

        @Nonnull @Override @SuppressWarnings("ClassEscapesDefinedScope")
        public ImmutableEntryIterator iterator() { return new EntryIterator(); }

        @Override
        public Spliterator<Entry<T>> spliterator() {
            return Spliterators.spliterator(iterator(), size, Spliterator.SIZED | Spliterator.ORDERED | Spliterator.DISTINCT);
        }
    }
}