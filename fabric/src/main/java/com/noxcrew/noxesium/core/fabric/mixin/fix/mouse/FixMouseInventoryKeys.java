package com.noxcrew.noxesium.core.fabric.mixin.fix.mouse;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.ContainerInput;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Fixes MC-577 by making inventory closing and drop item work when bound to mouse buttons.
 */
@Mixin(AbstractContainerScreen.class)
public abstract class FixMouseInventoryKeys {

    @Shadow
    public abstract void onClose();

    @Shadow
    protected abstract @Nullable SlotWidget getHoveredSlot();

    @Shadow
    protected abstract void slotClicked(@Nullable SlotWidget slotWidget, int slotId, int buttonNum, ContainerInput containerInput);

    @Inject(
            method = "mouseClicked",
            at =
            @At(
                    value = "INVOKE",
                    target =
                            "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;getHoveredSlot()Lnet/minecraft/client/gui/components/inventory/SlotWidget;",
                    shift = At.Shift.BEFORE),
            cancellable = true)
    public void onClickMouse(MouseButtonEvent mouseButtonEvent, boolean bl, CallbackInfoReturnable<Boolean> cir) {
        var minecraft = Minecraft.getInstance();
        if (minecraft.options.keyInventory.matchesMouse(mouseButtonEvent)) {
            onClose();
            cir.setReturnValue(true);
            return;
        }

        var hoveredSlot = getHoveredSlot();
        if (hoveredSlot != null
                && hoveredSlot.slot().hasItem()
                && minecraft.options.keyDrop.matchesMouse(mouseButtonEvent)) {
            slotClicked(
                    hoveredSlot,
                    hoveredSlot.slot().index,
                    mouseButtonEvent.hasControlDown() ? 1 : 0,
                    ContainerInput.THROW);
            cir.setReturnValue(false);
        }
    }
}
