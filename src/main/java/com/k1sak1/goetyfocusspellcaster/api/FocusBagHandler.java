package com.k1sak1.goetyfocusspellcaster.api;

import com.Polarice3.Goety.api.items.magic.IFocus;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;

import java.util.Objects;
import java.util.function.Predicate;

public class FocusBagHandler extends ItemStackHandler {
    public static final int DEFAULT_SLOTS = 10;
    public static final int LARGE_SLOTS = 20;

    private final Predicate<ItemStack> filter;
    private int activeSlots;

    public FocusBagHandler() {
        this(DEFAULT_SLOTS);
    }

    public FocusBagHandler(int size) {
        this(size, stack -> stack.getItem() instanceof IFocus);
    }

    public FocusBagHandler(int size, Predicate<ItemStack> filter) {
        super(Math.max(LARGE_SLOTS, size));
        this.activeSlots = Math.max(DEFAULT_SLOTS, size);
        this.filter = Objects.requireNonNull(filter);
    }

    // 缩容只隐藏物品，存档保留所有槽位。 Shrinking hides slots without discarding their contents.
    public void resize(int size) {
        int requested = Math.max(DEFAULT_SLOTS, size);
        if (requested > stacks.size()) {
            NonNullList<ItemStack> larger = NonNullList.withSize(requested, ItemStack.EMPTY);
            for (int i = 0; i < stacks.size(); ++i) {
                larger.set(i, stacks.get(i));
            }
            stacks = larger;
        }
        activeSlots = requested;
    }

    public int getActiveSlots() {
        return activeSlots;
    }

    public int getStoredSlots() {
        return stacks.size();
    }

    public ItemStack getStoredStackInSlot(int slot) {
        return stacks.get(slot);
    }

    public void clearAll() {
        for (int i = 0; i < stacks.size(); ++i) {
            if (!stacks.get(i).isEmpty()) {
                stacks.set(i, ItemStack.EMPTY);
                onContentsChanged(i);
            }
        }
    }

    @Override
    public int getSlots() {
        return activeSlots;
    }

    @Override
    protected void validateSlotIndex(int slot) {
        Objects.checkIndex(slot, activeSlots);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return slot >= 0 && slot < activeSlots && filter.test(stack);
    }

    @Override
    public int getSlotLimit(int slot) {
        return 1;
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        CompoundTag copy = nbt.copy();
        copy.putInt("Size", Math.max(Math.max(LARGE_SLOTS, activeSlots), nbt.getInt("Size")));
        super.deserializeNBT(copy);
    }
}
