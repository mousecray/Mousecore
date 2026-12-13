/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mousecore.api.arch.content.builtin;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import ru.mousecray.mousecore.api.arch.loader.common.MouseSoundLoader;
import ru.mousecray.mousecore.api.utils.MouseStaticData;

public final class MouseSounds implements MouseSoundLoader {
    public static final SoundEvent SILENCE = SoundEvent.createVariableRangeEvent(
            ResourceLocation.fromNamespaceAndPath(MouseStaticData.MOUSECORE_MOD_ID, "silence")
    );
}