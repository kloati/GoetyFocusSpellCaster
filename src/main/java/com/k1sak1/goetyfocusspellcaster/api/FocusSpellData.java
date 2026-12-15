package com.k1sak1.goetyfocusspellcaster.api;

import net.minecraft.world.item.ItemStack;

public class FocusSpellData {
    private final FocusCastState focusState;
    public ItemStack virtualWand = ItemStack.EMPTY;
    public int castingTime;
    public int spellUseTimeRemaining;
    public String currentSpellName = "";

    public FocusSpellData() {
        this(new FocusCastState());
    }

    protected FocusSpellData(FocusCastState focusState) {
        this.focusState = focusState;
    }

    public FocusCastState focusState() {
        return focusState;
    }

    public void beginCast(ItemStack wand, int ticks) {
        virtualWand = wand;
        setRemaining(ticks);
    }

    public void setRemaining(int ticks) {
        castingTime = spellUseTimeRemaining = Math.max(0, ticks);
    }

    public void clearCast() {
        virtualWand = ItemStack.EMPTY;
        setRemaining(0);
    }
}
