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
import ru.mousecray.mousecore.api.arch.loader.common.*;
import ru.mousecray.mousecore.api.arch.loader.server.MouseCommandLoader;
import ru.mousecray.mousecore.api.arch.loader.server.MouseServerLifecycleLoader;
import ru.mousecray.mousecore.api.utils.MouseSide;

public interface MouseProxy {
    @MouseSideTarget(MouseSide.BOTH) default MouseBlockLoader createBlockLoader()                       { return null; }
    @MouseSideTarget(MouseSide.BOTH) default MouseItemLoader createItemLoader()                         { return null; }
    @MouseSideTarget(MouseSide.BOTH) default MouseEntityLoader createEntityLoader()                     { return null; }
    @MouseSideTarget(MouseSide.BOTH) default MousePacketLoader createPacketLoader()                     { return null; }
    @MouseSideTarget(MouseSide.BOTH) default MouseSoundLoader createSoundLoader()                       { return null; }
    @MouseSideTarget(MouseSide.BOTH) default MouseEffectLoader createEffectLoader()                     { return null; }
    @MouseSideTarget(MouseSide.BOTH) default MouseCreativeTabLoader createCreativeTabLoader()           { return null; }
    @MouseSideTarget(MouseSide.BOTH) default MouseMenuLoader createMenuLoader()                         { return null; }
    @MouseSideTarget(MouseSide.BOTH) default MouseDamageLoader createDamageLoader()                     { return null; }
    @MouseSideTarget(MouseSide.BOTH) default MouseTriggerLoader createTriggerLoader()                   { return null; }
    @MouseSideTarget(MouseSide.BOTH) default MouseEventLoader createEventLoader()                       { return null; }

    @MouseSideTarget(MouseSide.CLIENT) default MouseRendererLoader createRendererLoader()               { return null; }
    @MouseSideTarget(MouseSide.CLIENT) default MouseScreenLoader createScreenLoader()                   { return null; }
    @MouseSideTarget(MouseSide.CLIENT) default MouseParticleLoader createParticleLoader()               { return null; }

    @MouseSideTarget(MouseSide.SERVER) default MouseCommandLoader createCommandLoader()                 { return null; }
    @MouseSideTarget(MouseSide.SERVER) default MouseServerLifecycleLoader createServerLifecycleLoader() { return null; }
}