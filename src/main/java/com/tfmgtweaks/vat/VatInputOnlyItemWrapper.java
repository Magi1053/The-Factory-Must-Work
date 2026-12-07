package com.tfmgtweaks.vat;

import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Vat item handler that rejects insertion into output slots. */
public class VatInputOnlyItemWrapper implements IItemHandlerModifiable {
    private final IItemHandlerModifiable input;
    private final CombinedInvWrapper combined;
    private final int inputSlots;

    public VatInputOnlyItemWrapper(IItemHandlerModifiable input, IItemHandlerModifiable output) {
        this.input = input;
        this.combined = new CombinedInvWrapper(input, output);
        this.inputSlots = input.getSlots();
    }

    @Override
    public int getSlots() {
        return combined.getSlots();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return combined.getStackInSlot(slot);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (slot < inputSlots) {
            return combined.insertItem(slot, stack, simulate);
        }
        return stack;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return combined.extractItem(slot, amount, simulate);
    }

    @Override
    public int getSlotLimit(int slot) {
        return combined.getSlotLimit(slot);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        if (slot < inputSlots) {
            return combined.isItemValid(slot, stack);
        }
        return false;
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        combined.setStackInSlot(slot, stack);
    }

    /** Plan the whole package against input slots before changing the vat. */
    public boolean unpack(List<ItemStack> items, boolean simulate) {
        ItemStack[] contents = new ItemStack[inputSlots];
        for (int slot = 0; slot < inputSlots; slot++) {
            contents[slot] = input.getStackInSlot(slot).copy();
        }
        for (ItemStack item : items) {
            int target = -1;
            for (int slot = 0; slot < inputSlots; slot++) {
                if (ItemStack.isSameItemSameComponents(contents[slot], item)) {
                    target = slot;
                    break;
                }
                if (target == -1 && contents[slot].isEmpty()) {
                    target = slot;
                }
            }
            if (target == -1 || !input.isItemValid(target, item)) {
                return false;
            }
            int count = contents[target].getCount();
            if (item.getCount() > Math.min(input.getSlotLimit(target), item.getMaxStackSize()) - count) {
                return false;
            }
            contents[target] = item.copyWithCount(count + item.getCount());
        }
        if (!simulate) {
            for (int slot = 0; slot < inputSlots; slot++) {
                if (!ItemStack.matches(input.getStackInSlot(slot), contents[slot])) {
                    input.setStackInSlot(slot, contents[slot]);
                }
            }
        }
        return true;
    }
}
