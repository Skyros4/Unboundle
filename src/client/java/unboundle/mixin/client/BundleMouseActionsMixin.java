package unboundle.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import unboundle.BundleTooltipContext;
import net.minecraft.core.component.DataComponents;
import net.minecraft.client.gui.BundleMouseActions;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import org.spongepowered.asm.mixin.*;

@Mixin(BundleMouseActions.class)
public class BundleMouseActionsMixin {
    // General rule of thumb: Recompute values whenever you can, as @Local values are unstable.
    // Only use @Local variables if you have no other way of obtaining them.

    // Removes the vanilla cap of amountOfShownItems that selectedItem can scroll to, now it can scroll past the initial window.
    @ModifyArg(
            method = "onMouseScrolled(DDILnet/minecraft/world/item/ItemStack;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/ScrollWheelHandler;getNextScrollWheelSelection(DII)I"),
            index = 2
    )
    private int removeVanillaScrollLimit(int limit, @Local(argsOnly = true) ItemStack itemStack) {
        BundleContents bundleContents = itemStack.get(DataComponents.BUNDLE_CONTENTS);
        return (bundleContents == null || bundleContents.isEmpty()) ? limit : bundleContents.size();
    }

    // Checking if a window would be stepped over while scrolling.
    // If yes, adjust said window.
    @Inject(
            method = "onMouseScrolled(DDILnet/minecraft/world/item/ItemStack;)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/ScrollWheelHandler;getNextScrollWheelSelection(DII)I")
    )
    private void unboundle$nextSelection(double scrollX, double scrollY, int slotIndex, ItemStack itemStack, CallbackInfoReturnable<Boolean> cir,
                                         @Local(ordinal = 2) int scrollDirection,
                                         @Local(ordinal = 3) int currentlySelected) {
        BundleContents bundleContents = itemStack.get(DataComponents.BUNDLE_CONTENTS);
        if (bundleContents == null || bundleContents.isEmpty()) return;

        int totalItems = bundleContents.size();
        int maxRowOffset = BundleTooltipContext.getMaxRowOffset(totalItems);
        int currentItemsToShowStart = BundleTooltipContext.getItemsToShowStart(totalItems);
        int currentItemsToShowEnd = BundleTooltipContext.getItemsToShowEnd(totalItems, bundleContents.getNumberOfItemsToShow());

        // at the very last item, scrolling one further
        if (currentlySelected == totalItems - 1 && scrollDirection < 0) {
            BundleTooltipContext.rowOffset = 0;
        }
        // at the very first item, scrolling one back
        else if (currentlySelected <= 0 && scrollDirection > 0) {
            BundleTooltipContext.rowOffset = maxRowOffset;
        }
        // at the last item in the current window, scrolling one further
        else if (currentlySelected == currentItemsToShowEnd && scrollDirection < 0) {
            BundleTooltipContext.rowOffset++;
        }
        // at the first item in the current window, scrolling one back
        else if (currentlySelected == currentItemsToShowStart && scrollDirection > 0) {
            BundleTooltipContext.rowOffset--;
        }
    }

    // Resets rowOffset to 0 when you stop hovering so that the initial window for items is the topmost one
    @Inject(
        method = "onStopHovering(Lnet/minecraft/world/inventory/Slot;)V",
        at = @At(value = "HEAD")
    )
    public void onStopHovering$resetRowOffset(Slot slot, CallbackInfo cir) {
        BundleTooltipContext.rowOffset = 0;
    }

    // Resets rowOffset to 0 when you shift-click or move with keybinds so that the initial window for items is the topmost one
    @Inject(
        method = "onSlotClicked(Lnet/minecraft/world/inventory/Slot;Lnet/minecraft/world/inventory/ClickType;)V",
        at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/client/gui/BundleMouseActions;unselectedBundleItem(Lnet/minecraft/world/item/ItemStack;I)V"
        )
    )
    public void onSlotClicked$resetRowOffset(Slot slot, ClickType clickType, CallbackInfo ci) {
        BundleTooltipContext.rowOffset = 0;
    }

    // Vanilla assumes that only items on the initial window can be toggled, which no longer holds with this mod.
    @ModifyExpressionValue(
            method = "toggleSelectedBundleItem(Lnet/minecraft/world/item/ItemStack;II)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/BundleItem;getNumberOfItemsToShow(Lnet/minecraft/world/item/ItemStack;)I"
            )
    )
    private int removeVanillaToggleLimit(int original, @Local(argsOnly = true) ItemStack itemStack) {
        BundleContents bundleContents = itemStack.get(DataComponents.BUNDLE_CONTENTS);
        return (bundleContents == null || bundleContents.isEmpty()) ? original : bundleContents.size();
    }

}