/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.module;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

public class MouseModule {
    private final String                               id;
    private final ModuleCondition                      condition;
    private final Supplier<? extends MouseModuleProxy> proxySupplier;
    private final Set<String>                          packagePrefixes;
    private       MouseModuleProxy                     proxy;

    public MouseModule(String id, ModuleCondition condition, Supplier<? extends MouseModuleProxy> proxySupplier, Set<String> packagePrefixes) {
        this.id = id;
        this.condition = condition;
        this.proxySupplier = proxySupplier;
        this.packagePrefixes = Set.copyOf(packagePrefixes);
    }

    public MouseModule(String id, ModuleCondition condition, Supplier<? extends MouseModuleProxy> proxySupplier, String packagePrefix) {
        this(id, condition, proxySupplier, Collections.singleton(packagePrefix));
    }

    public MouseModule(String id, ModuleCondition condition, Supplier<? extends MouseModuleProxy> proxySupplier) {
        this(id, condition, proxySupplier, Collections.emptySet());
    }

    public String getId() {
        return id;
    }

    public boolean isEnabled() {
        return condition.test();
    }

    public ModuleCondition getCondition() {
        return condition;
    }

    public Set<String> getPackagePrefixes() {
        return packagePrefixes;
    }

    @Nullable
    public MouseModuleProxy getProxy() {
        if (proxy == null && proxySupplier != null) {
            proxy = proxySupplier.get();
        }
        return proxy;
    }

    public static Builder builder(String id) {
        return new Builder(id);
    }

    public static class Builder {
        private final String                               id;
        private       ModuleCondition                      condition = ModuleCondition.always();
        private       Supplier<? extends MouseModuleProxy> proxySupplier;
        private final Set<String>                          packages  = new HashSet<>();

        public Builder(String id) {
            this.id = id;
        }

        public Builder condition(ModuleCondition condition) {
            this.condition = condition;
            return this;
        }

        public Builder proxy(Supplier<? extends MouseModuleProxy> proxySupplier) {
            this.proxySupplier = proxySupplier;
            return this;
        }

        public Builder packages(String... packagePrefixes) {
            Collections.addAll(packages, packagePrefixes);
            return this;
        }

        public MouseModule build() {
            return new MouseModule(id, condition, proxySupplier, packages);
        }
    }
}