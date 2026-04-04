package com.github.postyizhan.customnpcs_sortplus.network;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import noppes.npcs.containers.ContainerNPCBankInterface;

public class SortBankHandler implements IMessageHandler<SortBankMessage, IMessage> {

    @Override
    public IMessage onMessage(SortBankMessage message, MessageContext ctx) {
        final EntityPlayerMP player = ctx.getServerHandler().playerEntity;
        doSort(player);
        return null;
    }

    private void doSort(EntityPlayerMP player) {
        Container container = player.openContainer;
        if (!(container instanceof ContainerNPCBankInterface)) return;

        ContainerNPCBankInterface bankContainer = (ContainerNPCBankInterface) container;
        // Server-side guard: only sort if bank is available and has slots
        if (!bankContainer.isAvailable()) return;
        int bankSlots = bankContainer.getRowNumber() * 9;
        if (bankSlots == 0) return;

        // Determine bank slot start (currency slot occupies index 0 when present)
        int bankStart = (bankContainer.currency != null) ? 1 : 0;

        @SuppressWarnings("unchecked")
        List<Slot> slots = container.inventorySlots;

        // Collect all items from bank slots
        List<ItemStack> items = new ArrayList<>();
        for (int i = bankStart; i < bankStart + bankSlots; i++) {
            Slot slot = slots.get(i);
            ItemStack stack = slot.getStack();
            if (stack != null) {
                items.add(stack.copy());
                slot.putStack(null);
            }
        }

        // Sort first by registry name then metadata — O(n log n),
        // ensures identical items are adjacent for the linear merge below.
        items.sort(
            Comparator.comparing((ItemStack s) -> {
                Object name = Item.itemRegistry.getNameForObject(s.getItem());
                return name != null ? name.toString() : "";
            }).thenComparingInt(s -> s.getItemDamage()));

        // Linear merge: same-type items are now adjacent, so one forward pass suffices — O(n).
        List<ItemStack> merged = new ArrayList<>();
        for (ItemStack stack : items) {
            if (stack.stackSize <= 0) continue;
            // Fill existing tail stacks of the same type as much as possible.
            while (stack.stackSize > 0 && !merged.isEmpty()) {
                ItemStack last = merged.get(merged.size() - 1);
                if (!isSameItem(last, stack) || last.stackSize >= last.getMaxStackSize()) break;
                int space = last.getMaxStackSize() - last.stackSize;
                int transfer = Math.min(space, stack.stackSize);
                last.stackSize += transfer;
                stack.stackSize -= transfer;
            }
            if (stack.stackSize > 0) {
                merged.add(stack);
            }
        }

        // Write sorted items back to bank slots
        for (int i = 0; i < Math.min(merged.size(), bankSlots); i++) {
            slots.get(bankStart + i)
                .putStack(merged.get(i));
        }

        // Mark inventory dirty and sync to client
        if (!slots.isEmpty()) {
            Slot firstSlot = slots.get(bankStart);
            if (firstSlot.inventory != null) {
                firstSlot.inventory.markDirty();
            }
        }
        bankContainer.detectAndSendChanges();
    }

    private boolean isSameItem(ItemStack a, ItemStack b) {
        if (a.getItem() != b.getItem()) return false;
        if (a.getItemDamage() != b.getItemDamage()) return false;
        if (a.hasTagCompound() != b.hasTagCompound()) return false;
        if (a.hasTagCompound() && !a.getTagCompound()
            .equals(b.getTagCompound())) return false;
        return true;
    }
}
