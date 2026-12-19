package dev.kwak0.toggle_keybinds.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import dev.kwak0.toggle_keybinds.ToggleKey;
import dev.kwak0.toggle_keybinds.ToggleKeys;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class HandleScreenMixin<T extends AbstractContainerMenu> {

    @Shadow
    protected abstract SlotWidget getSlotWidgetToMove();
    @Final @Shadow
    protected T menu;
    @Shadow
    protected abstract void slotClicked(final SlotWidget slotWidget, int slotId, final int buttonNum, final ContainerInput containerInput);

    @Inject(method = "checkHotbarKeyPressed", at = @At("TAIL"), cancellable = true)
    private void handleHotbarKeyPressed(CallbackInfoReturnable<Boolean> cir, @Local(argsOnly = true, name = "event") KeyEvent event) {
        cir.setReturnValue(checkHotbar(event));
    }

    @Inject(method = "mouseClicked", at = @At(value = "INVOKE", target = "checkHotbarSwap"), cancellable = true)
    private void checkHotbarMouseClicked(CallbackInfoReturnable<Boolean> cir, @Local(argsOnly = true, name = "event") MouseButtonEvent event) {
        cir.setReturnValue(checkHotbar(event));
    }

    @Unique
    private boolean checkHotbar(InputWithModifiers event) {
        if (!this.menu.getCarried().isEmpty()) {
            return false;
        }

        SlotWidget hoveredSlotWidget = this.getSlotWidgetToMove();
        if (hoveredSlotWidget == null) {
            return false;
        }

        Slot hoveredSlot = hoveredSlotWidget.slot();
        ToggleKey toggleKey = ToggleKeys.getSavedKeys().stream().filter(k -> k.isValid() && k.getKeyCode() == event.input()).findFirst().orElse(null);
        if (toggleKey == null) {
            return false;
        }
        this.slotClicked(
                hoveredSlotWidget, hoveredSlot.index,
                hoveredSlot.index - 36 != toggleKey.getSlot1() ? toggleKey.getSlot1() : toggleKey.getSlot2(), //hoveredSlot.index 36-44 correspond to hotbar slots 0-8
                ContainerInput.SWAP);
        return true;
    }
}
