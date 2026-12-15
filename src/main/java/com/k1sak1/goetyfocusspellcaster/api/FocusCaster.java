package com.k1sak1.goetyfocusspellcaster.api;

import com.Polarice3.Goety.api.items.magic.IFocus;
import net.minecraft.world.item.ItemStack;

public interface FocusCaster extends GoetyFocusSpellCaster, FocusBagHolder {
    default FocusCastState getFocusCastState() {
        return getSpellData().focusState();
    }

    default boolean isFocusCastingEnabled() {
        return true;
    }

    default boolean isFocusCastBlocked() {
        return isCastingFocus() || casterMob().isUsingItem();
    }

    default boolean isFocusAllowed(ItemStack stack) {
        return stack.getItem() instanceof IFocus;
    }
}
