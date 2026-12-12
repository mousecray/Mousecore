/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.proxy;

import ru.mousecray.mousecore.api.anno.MouseSideTarget;
import ru.mousecray.mousecore.api.arch.loader.client.MouseParticleLoader;
import ru.mousecray.mousecore.api.arch.loader.client.MouseRendererLoader;
import ru.mousecray.mousecore.api.arch.loader.client.MouseScreenLoader;
import ru.mousecray.mousecore.api.arch.loader.common.MouseBlockLoader;
import ru.mousecray.mousecore.api.arch.loader.common.MouseEntityLoader;
import ru.mousecray.mousecore.api.arch.loader.common.MouseItemLoader;
import ru.mousecray.mousecore.api.arch.loader.server.MouseCommandLoader;
import ru.mousecray.mousecore.api.arch.loader.server.MousePacketLoader;
import ru.mousecray.mousecore.api.arch.loader.server.MouseServerLifecycleLoader;
import ru.mousecray.mousecore.api.utils.MouseSide;

public interface MouseProxy {
    @MouseSideTarget(MouseSide.BOTH) default MouseBlockLoader createBlockLoader()                       { return null; }
    @MouseSideTarget(MouseSide.BOTH) default MouseItemLoader createItemLoader()                         { return null; }
    @MouseSideTarget(MouseSide.BOTH) default MouseEntityLoader createEntityLoader()                     { return null; }
    @MouseSideTarget(MouseSide.BOTH) default MousePacketLoader createPacketLoader()                     { return null; }

    @MouseSideTarget(MouseSide.CLIENT) default MouseRendererLoader createRendererLoader()               { return null; }
    @MouseSideTarget(MouseSide.CLIENT) default MouseScreenLoader createScreenLoader()                   { return null; }
    @MouseSideTarget(MouseSide.CLIENT) default MouseParticleLoader createParticleLoader()               { return null; }

    @MouseSideTarget(MouseSide.SERVER) default MouseCommandLoader createCommandLoader()                 { return null; }
    @MouseSideTarget(MouseSide.SERVER) default MouseServerLifecycleLoader createServerLifecycleLoader() { return null; }
}