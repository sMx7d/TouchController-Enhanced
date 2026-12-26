/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.mixin.v1_21_1;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.fifthlight.touchcontroller.common.config.data.StatusConfig;
import top.fifthlight.touchcontroller.common.config.holder.GlobalConfigHolder;

import java.util.ArrayList;
import java.util.List;

@Mixin(Screen.class)
public abstract class ScreenCloseButtonMixin {
    @Shadow
    public int width;

    @Shadow
    public int height;

    @Shadow
    protected abstract <T extends GuiEventListener & Renderable & NarratableEntry> T addRenderableWidget(T widget);

    @Shadow
    public abstract List<? extends GuiEventListener> children();

    @Shadow
    public abstract boolean shouldCloseOnEsc();

    @Unique
    private static final int TOUCHCONTROLLER_BUTTON_SIZE = 20;

    @Unique
    private static final int TOUCHCONTROLLER_MARGIN = 4;

    @Unique
    private Button touchcontroller$closeButton;

    @Inject(method = "init(Lnet/minecraft/client/Minecraft;II)V", at = @At("TAIL"))
    private void touchcontroller$onInit(Minecraft minecraft, int width, int height, CallbackInfo ci) {
        touchcontroller$attachCloseButton();
    }

    @Inject(method = "rebuildWidgets", at = @At("TAIL"))
    private void touchcontroller$onRebuildWidgets(CallbackInfo ci) {
        touchcontroller$attachCloseButton();
    }

    @Unique
    private void touchcontroller$attachCloseButton() {
        var config = GlobalConfigHolder.INSTANCE.getConfig().getValue();
        if (config.getStatus().getStatus() == StatusConfig.Status.DISABLED) {
            return;
        }
        if (!config.getRegular().getShowMenuCloseButton()) {
            return;
        }

        Screen self = (Screen) (Object) this;
        if (!shouldCloseOnEsc()) {
            return;
        }
        if (self instanceof TitleScreen
                || self instanceof GenericMessageScreen
                || self instanceof ReceivingLevelScreen
                || self instanceof ProgressScreen) {
            return;
        }
        if (self.getClass().getName().startsWith("top.fifthlight.combine.")) {
            return;
        }

        if (touchcontroller$closeButton != null && children().contains(touchcontroller$closeButton)) {
            return;
        }

        int[] pos = touchcontroller$findNonOverlappingPosition(self);
        touchcontroller$closeButton = Button.builder(Component.literal("X"), btn -> {
            Minecraft client = Minecraft.getInstance();
            if (!self.keyPressed(GLFW.GLFW_KEY_ESCAPE, 0, 0) && client.screen == self) {
                self.onClose();
            }
        }).bounds(pos[0], pos[1], TOUCHCONTROLLER_BUTTON_SIZE, TOUCHCONTROLLER_BUTTON_SIZE).build();

        addRenderableWidget(touchcontroller$closeButton);
    }

    @Unique
    private int[] touchcontroller$findNonOverlappingPosition(Screen self) {
        int size = TOUCHCONTROLLER_BUTTON_SIZE;
        int margin = TOUCHCONTROLLER_MARGIN;
        List<int[]> candidates = new ArrayList<>();

        if (self instanceof AbstractContainerScreen<?> container) {
            AbstractContainerScreenAccessor accessor = (AbstractContainerScreenAccessor) container;
            int leftPos = accessor.touchcontroller$getLeftPos();
            int topPos = accessor.touchcontroller$getTopPos();
            int imageWidth = accessor.touchcontroller$getImageWidth();

            // Prefer placing outside the container GUI box so slots and modded tabs are never overlapped
            candidates.add(new int[]{leftPos + imageWidth + margin, topPos});
            candidates.add(new int[]{leftPos + imageWidth - size, topPos - size - margin});
            candidates.add(new int[]{leftPos - size - margin, topPos});
        }

        candidates.add(new int[]{width - size - margin, margin});
        candidates.add(new int[]{margin, margin});
        candidates.add(new int[]{width - size - margin, margin + size + margin});
        candidates.add(new int[]{width - size - margin, height - size - margin});
        candidates.add(new int[]{margin, height - size - margin});

        for (int[] candidate : candidates) {
            int cx = candidate[0];
            int cy = candidate[1];
            if (cx < 2 || cy < 2 || cx + size > width - 2 || cy + size > height - 2) {
                continue;
            }
            if (!touchcontroller$overlapsAnyWidget(cx, cy, size)) {
                return candidate;
            }
        }

        return new int[]{Math.max(2, width - size - margin), margin};
    }

    @Unique
    private boolean touchcontroller$overlapsAnyWidget(int x, int y, int size) {
        return touchcontroller$overlapsAnyInList(children(), x, y, size);
    }

    @Unique
    private boolean touchcontroller$overlapsAnyInList(List<? extends GuiEventListener> listeners, int x, int y, int size) {
        int pad = 2;
        for (GuiEventListener listener : listeners) {
            if (listener instanceof AbstractWidget widget && widget.visible) {
                int wx = widget.getX();
                int wy = widget.getY();
                int ww = widget.getWidth();
                int wh = widget.getHeight();
                if (x < wx + ww + pad && x + size + pad > wx && y < wy + wh + pad && y + size + pad > wy) {
                    return true;
                }
            } else if (listener instanceof ContainerEventHandler container) {
                if (touchcontroller$overlapsAnyInList(container.children(), x, y, size)) {
                    return true;
                }
            }
        }
        return false;
    }
}
