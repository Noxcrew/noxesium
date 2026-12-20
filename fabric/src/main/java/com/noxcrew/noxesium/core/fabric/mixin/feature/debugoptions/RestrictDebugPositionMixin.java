package com.noxcrew.noxesium.core.fabric.mixin.feature.debugoptions;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.noxcrew.noxesium.api.component.GameComponents;
import com.noxcrew.noxesium.core.registry.CommonGameComponentTypes;
import net.minecraft.client.gui.components.debug.DebugEntryPosition;
import net.minecraft.client.gui.components.debug.DebugFact;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DebugEntryPosition.class)
public class RestrictDebugPositionMixin {
    @WrapOperation(
            method = "lambda$display$3",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/debug/DebugFact;formattedValue(Ljava/lang/String;[Ljava/lang/Object;)Lnet/minecraft/client/gui/components/debug/DebugFact;",
                    ordinal = 0
            )
    )
    private static DebugFact wrapYaw(DebugFact instance, String format, Object[] args, Operation<DebugFact> original) {
        if (GameComponents.getInstance().noxesium$hasComponent(CommonGameComponentTypes.DEBUG_POSITION_HIDE_YAW)) {
            return instance.text("<hidden>");
        }
        return original.call(instance, format, args);
    }

    @WrapOperation(
            method = "lambda$display$3",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/debug/DebugFact;formattedValue(Ljava/lang/String;[Ljava/lang/Object;)Lnet/minecraft/client/gui/components/debug/DebugFact;",
                    ordinal = 1
            )
    )
    private static DebugFact wrapPitch(DebugFact instance, String format, Object[] args, Operation<DebugFact> original) {
        if (GameComponents.getInstance().noxesium$hasComponent(CommonGameComponentTypes.DEBUG_POSITION_HIDE_PITCH)) {
            return instance.text("<hidden>");
        }
        return original.call(instance, format, args);
    }
}
