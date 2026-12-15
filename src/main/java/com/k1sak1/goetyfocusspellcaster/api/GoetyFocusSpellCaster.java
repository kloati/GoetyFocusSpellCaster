package com.k1sak1.goetyfocusspellcaster.api;

import net.minecraft.world.entity.Mob;

public interface GoetyFocusSpellCaster extends CurioOverrides {
    FocusSpellData getSpellData();

    default Mob casterMob() {
        return (Mob) this;
    }

    default boolean isCastingFocus() {
        return getSpellData().castingTime > 0;
    }

    default void setFocusCasting(boolean casting) {}

    default String getCurrentSpellName() {
        return getSpellData().currentSpellName;
    }

    default void setCurrentSpellName(String name) {
        getSpellData().currentSpellName = name;
    }
}
