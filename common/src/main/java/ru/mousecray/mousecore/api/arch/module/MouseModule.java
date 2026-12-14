/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.module;

import ru.mousecray.mousecore.api.arch.proxy.MouseProxy;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

public abstract class MouseModule {
    private final String          id;
    private final Set<String>     packages = new HashSet<>();
    private       ModuleCondition condition;
    private       MouseProxy      proxy;

    protected MouseModule(String id)                        { this.id = id; }

    public String getId()                                   { return id; }

    protected ModuleCondition createCondition()             { return ModuleCondition.always(); }

    @Nullable protected abstract MouseProxy createProxy();

    protected void setupPackages(Consumer<String> consumer) { }

    public void init() {
        condition = createCondition();
        setupPackages(packages::add);
    }

    public boolean isEnabled()       { return condition != null ? condition.test() : createCondition().test(); }

    public Set<String> getPackages() { return Collections.unmodifiableSet(packages); }

    @Nullable
    public MouseProxy getProxy() {
        if (proxy == null && isEnabled()) proxy = createProxy();
        return proxy;
    }
}