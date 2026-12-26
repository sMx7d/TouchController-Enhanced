/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.mixin.v1_21_1;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
    @Accessor("leftPos")
    int touchcontroller$getLeftPos();

    @Accessor("topPos")
    int touchcontroller$getTopPos();

    @Accessor("imageWidth")
    int touchcontroller$getImageWidth();

    @Accessor("imageHeight")
    int touchcontroller$getImageHeight();
}
