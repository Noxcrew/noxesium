package com.noxcrew.noxesium.core.fabric.mixin.feature.scale;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.noxcrew.noxesium.core.fabric.feature.ScalingExtension;
import com.noxcrew.noxesium.core.feature.GuiElement;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(PlayerTabOverlay.class)
public class TabListMixin {
    @WrapMethod(method = "extractRenderState")
    public void wrapTabListRender(
            GuiGraphicsExtractor graphics, Operation<Void> original) {
        ((ScalingExtension) graphics).noxesium$whileRescaled(GuiElement.TAB_LIST, () -> {
            original.call(graphics);
        });
    }
}
