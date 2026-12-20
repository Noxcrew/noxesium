package com.noxcrew.noxesium.core.fabric.mixin.feature.item;

import com.noxcrew.noxesium.core.feature.item.HoverSound;
import com.noxcrew.noxesium.core.registry.CommonItemComponentTypes;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class HoverSoundMixin {

    @Shadow
    @Final
    private List<SlotGroup> slotGroups;

    @Unique
    private static final Random noxesium$random = new Random();

    @Unique
    @Nullable
    private Slot noxesium$lastHoveredSlot;

    @Inject(method = "extractSlots", at = @At("TAIL"))
    private void noxesium$updateHoveredSlot(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        Slot oldSlot = this.noxesium$lastHoveredSlot;
        Slot newSlot = null;
        for (SlotGroup group : this.slotGroups) {
            for (SlotWidget slotWidget : group.children()) {
                if (slotWidget.isHovered()) {
                    newSlot = slotWidget.slot();
                    break;
                }
            }
        }
        this.noxesium$lastHoveredSlot = newSlot;
        if (oldSlot == null || oldSlot == newSlot) return;

        ItemStack previousStack = oldSlot.getItem();
        ItemStack currentStack = newSlot != null ? newSlot.getItem() : ItemStack.EMPTY;

        // Ignore if no change was made to the hovered item type
        if (ItemStack.matches(previousStack, currentStack)) return;

        // Hover off sound for the previous item
        noxesium$tryPlaySound(previousStack, HoverSound::hoverOff);

        // Hover on sound for current item
        noxesium$tryPlaySound(currentStack, HoverSound::hoverOn);
    }

    @Unique
    private void noxesium$tryPlaySound(ItemStack stack, Function<HoverSound, Optional<HoverSound.Sound>> sound) {
        // Ignore empty stacks
        if (stack.isEmpty()) return;

        // Read the hover sound data
        var data = stack.noxesium$getComponent(CommonItemComponentTypes.HOVER_SOUND);
        if (data == null) return;

        // If this sound should not play we ignore it
        if (!noxesium$shouldPlaySound(data)) return;

        // Play the sound effect
        var optional = sound.apply(data);
        if (optional.isEmpty()) return;
        noxesium$playSound(optional.get());
    }

    @Unique
    private void noxesium$playSound(HoverSound.Sound sound) {
        var soundEvent =
                BuiltInRegistries.SOUND_EVENT.get(Identifier.parse(sound.sound().asString()));
        if (soundEvent.isEmpty()) return;
        var pitch = sound.pitchMax() <= sound.pitchMin()
                ? Math.max(sound.pitchMin(), sound.pitchMax())
                : noxesium$random.nextFloat(sound.pitchMin(), sound.pitchMax());

        Minecraft.getInstance()
                .getSoundManager()
                .play(SimpleSoundInstance.forUI(soundEvent.orElseThrow(), pitch, sound.volume()));
    }

    /**
     * Determines whether the given sound should be played in the current screen.
     */
    @Unique
    private boolean noxesium$shouldPlaySound(HoverSound tag) {
        if (tag.onlyPlayInNonPlayerInventories()) {
            var currentScreen = (AbstractContainerScreen) (Object) this;
            return !(currentScreen instanceof InventoryScreen || currentScreen instanceof CreativeModeInventoryScreen);
        }
        return true;
    }
}
