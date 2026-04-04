package com.github.postyizhan.customnpcs_sortplus.mixins;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import noppes.npcs.containers.ContainerNPCBankInterface;

@Mixin(value = ContainerNPCBankInterface.class, remap = false)
public abstract class MixinContainerNPCBankInterface extends Container {

    @Shadow
    public abstract int getRowNumber();

    @Shadow
    public noppes.npcs.containers.SlotNpcBankCurrency currency;

    /**
     * @author postyizhan
     * @reason Implement shift-click to move items between bank and player inventory
     */
    @Overwrite
    public ItemStack transferStackInSlot(EntityPlayer player, int slotIndex) {
        @SuppressWarnings("unchecked")
        List<Slot> slots = this.inventorySlots;

        Slot slot = slots.get(slotIndex);
        if (slot == null || !slot.getHasStack()) return null;

        ItemStack stack = slot.getStack();
        if (stack == null) return null;

        // Determine slot ranges
        // If currency slot exists, it occupies index 0; bank starts at 1
        int bankStart = (this.currency != null) ? 1 : 0;
        int bankSlots = getRowNumber() * 9;
        int bankEnd = bankStart + bankSlots; // exclusive
        int playerInvStart = bankEnd;
        int playerInvEnd = playerInvStart + 27; // 3 rows player inv
        int hotbarStart = playerInvEnd;
        int hotbarEnd = hotbarStart + 9; // hotbar

        ItemStack copy = stack.copy();

        if (slotIndex >= bankStart && slotIndex < bankEnd) {
            // Bank slot → player inventory (try main inv first, then hotbar)
            if (!this.mergeItemStack(stack, playerInvStart, hotbarEnd, true)) {
                return null;
            }
        } else if (slotIndex >= playerInvStart && slotIndex < hotbarEnd) {
            // Player inventory/hotbar → bank
            if (!this.mergeItemStack(stack, bankStart, bankEnd, false)) {
                return null;
            }
        } else {
            // Currency slot or unknown — do nothing
            return null;
        }

        if (stack.stackSize == 0) {
            slot.putStack(null);
        } else {
            // Do not call putStack again — the reference is unchanged;
            // only notify the inventory that something changed.
            slot.onSlotChanged();
        }

        return copy;
    }
}
