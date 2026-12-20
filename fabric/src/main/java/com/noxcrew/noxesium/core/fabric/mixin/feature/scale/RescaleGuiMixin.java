package com.noxcrew.noxesium.core.fabric.mixin.feature.scale;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.noxcrew.noxesium.core.fabric.feature.ScalingExtension;
import com.noxcrew.noxesium.core.feature.GuiElement;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Hud.class)
public class RescaleGuiMixin {
    @WrapMethod(method = "extractOverlayMessage")
    public void wrapActionBarRender(
            GuiGraphicsExtractor graphics, Operation<Void> original) {
        ((ScalingExtension) graphics).noxesium$whileRescaled(GuiElement.ACTION_BAR, () -> {
            original.call(graphics);
        });
    }

    @WrapMethod(method = "extractEffects")
    public void wrapEffectsRender(
            GuiGraphicsExtractor graphics, Operation<Void> original) {
        ((ScalingExtension) graphics).noxesium$whileRescaled(GuiElement.ACTIVE_EFFECTS, () -> {
            original.call(graphics);
        });
    }

    @WrapMethod(method = "extractTitle")
    public void wrapTitleRender(GuiGraphicsExtractor graphics, Operation<Void> original) {
        ((ScalingExtension) graphics).noxesium$whileRescaled(GuiElement.TITLE, () -> {
            original.call(graphics);
        });
    }

    @WrapMethod(method = "extractHotbarAndDecorations")
    public void wrapHotbarRender(
            GuiGraphicsExtractor graphics, Operation<Void> original) {
        ((ScalingExtension) graphics).noxesium$whileRescaled(GuiElement.HOTBAR, () -> {
            original.call(graphics);
        });
    }
}
