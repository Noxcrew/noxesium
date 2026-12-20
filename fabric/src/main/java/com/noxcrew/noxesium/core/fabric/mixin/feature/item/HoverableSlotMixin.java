package com.noxcrew.noxesium.core.fabric.mixin.feature.item;

import com.noxcrew.noxesium.core.feature.item.Hoverable;
import com.noxcrew.noxesium.core.registry.CommonItemComponentTypes;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(SlotWidget.class)
public abstract class HoverableSlotMixin {

    @Shadow
    public abstract Slot slot();

    @ModifyArg(
            method = "extractWidgetRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/inventory/SlotWidget;extractSlotHighlight(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/resources/Identifier;)V",
                    ordinal = 0
            )
    )
    public Identifier modifyHighlightBackSprite(Identifier highlightSprite) {
        Hoverable hoverable = this.slot().getItem().noxesium$getComponent(CommonItemComponentTypes.HOVERABLE);
        if (hoverable != null) {
            return hoverable
                    .backSprite()
                    .map(it -> Identifier.parse(it.asString()))
                    .orElse(highlightSprite);
        }

        return highlightSprite;
    }

    @ModifyArg(
            method = "extractWidgetRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/inventory/SlotWidget;extractSlotHighlight(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/resources/Identifier;)V",
                    ordinal = 1
            )
    )
    public Identifier modifyHighlightFrontSprite(Identifier highlightSprite) {
        Hoverable hoverable = this.slot().getItem().noxesium$getComponent(CommonItemComponentTypes.HOVERABLE);
        if (hoverable != null) {
            return hoverable
                    .frontSprite()
                    .map(it -> Identifier.parse(it.asString()))
                    .orElse(highlightSprite);
        }

        return highlightSprite;
    }
}
