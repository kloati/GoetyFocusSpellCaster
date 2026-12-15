package com.k1sak1.goetyfocusspellcaster.api;

import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.function.Predicate;

public interface CurioOverrides {
    // true / false 覆盖判定，null 交回 Goety。 Return null to preserve the original Goety check.
    @Nullable
    default Boolean checkCurio(CurioCheck check) {
        return check.query(this);
    }

    @Nullable
    default ItemStack findFocusCurio(Predicate<ItemStack> filter) {
        return null;
    }

    @Nullable
    default Boolean noHeadWear() { return null; }

    @Nullable
    default Boolean hasCastTimeReduce() { return null; }

    @Nullable
    default Boolean hasMagicHat() { return null; }

    @Nullable
    default Boolean hasDarkRobe() { return null; }

    @Nullable
    default Boolean hasWildRobe() { return null; }

    @Nullable
    default Boolean hasWildCrown() { return null; }

    @Nullable
    default Boolean hasWildSet() { return null; }

    @Nullable
    default Boolean neutralWildSet() { return null; }

    @Nullable
    default Boolean validWildMob() { return null; }

    @Nullable
    default Boolean hasGeoRobe() { return null; }

    @Nullable
    default Boolean hasAmethystNecklace() { return null; }

    @Nullable
    default Boolean hasGeoSet() { return null; }

    @Nullable
    default Boolean neutralGeoSet() { return null; }

    @Nullable
    default Boolean validGeoMob() { return null; }

    @Nullable
    default Boolean hasVoidRobe() { return null; }

    @Nullable
    default Boolean hasVoidCrown() { return null; }

    @Nullable
    default Boolean hasVoidSet() { return null; }

    @Nullable
    default Boolean neutralVoidSet() { return null; }

    @Nullable
    default Boolean validVoidMob() { return null; }

    @Nullable
    default Boolean hasIllusionRobe() { return null; }

    @Nullable
    default Boolean hasWitchHat() { return null; }

    @Nullable
    default Boolean hasWitchRobe() { return null; }

    @Nullable
    default Boolean hasWarlockRobe() { return null; }

    @Nullable
    default Boolean hasNetherRobe() { return null; }

    @Nullable
    default Boolean hasNetherCrown() { return null; }

    @Nullable
    default Boolean hasNetherSet() { return null; }

    @Nullable
    default Boolean neutralNetherSet() { return null; }

    @Nullable
    default Boolean validNetherMob() { return null; }

    @Nullable
    default Boolean hasUnholyRobe() { return null; }

    @Nullable
    default Boolean hasUnholyHat() { return null; }

    @Nullable
    default Boolean hasUnholySet() { return null; }

    @Nullable
    default Boolean isWitchFriendly() { return null; }

    @Nullable
    default Boolean hasWitchSet() { return null; }

    @Nullable
    default Boolean hasNecroCrown() { return null; }

    @Nullable
    default Boolean hasNecroCape() { return null; }

    @Nullable
    default Boolean neutralNecroCrown() { return null; }

    @Nullable
    default Boolean neutralNecroCape() { return null; }

    @Nullable
    default Boolean hasNecroSet() { return null; }

    @Nullable
    default Boolean neutralNecroSet() { return null; }

    @Nullable
    default Boolean validNecroUndead() { return null; }

    @Nullable
    default Boolean hasNamelessCrown() { return null; }

    @Nullable
    default Boolean hasNamelessCape() { return null; }

    @Nullable
    default Boolean neutralNamelessCrown() { return null; }

    @Nullable
    default Boolean neutralNamelessCape() { return null; }

    @Nullable
    default Boolean hasNamelessSet() { return null; }

    @Nullable
    default Boolean neutralNamelessSet() { return null; }

    @Nullable
    default Boolean validNamelessUndead() { return null; }

    @Nullable
    default Boolean hasUndeadCrown() { return null; }

    @Nullable
    default Boolean hasUndeadCape() { return null; }

    @Nullable
    default Boolean hasUndeadSet() { return null; }

    @Nullable
    default Boolean hasFrostRobes() { return null; }

    @Nullable
    default Boolean hasFrostCrown() { return null; }

    @Nullable
    default Boolean hasFrostSet() { return null; }

    @Nullable
    default Boolean neutralFrostSet() { return null; }

    @Nullable
    default Boolean validFrostMob() { return null; }

    @Nullable
    default Boolean hasWindyRobes() { return null; }

    @Nullable
    default Boolean hasWindRobes() { return null; }

    @Nullable
    default Boolean hasWindCrown() { return null; }

    @Nullable
    default Boolean hasWindSet() { return null; }

    @Nullable
    default Boolean neutralWindSet() { return null; }

    @Nullable
    default Boolean validWindMob() { return null; }

    @Nullable
    default Boolean hasStormRobes() { return null; }

    @Nullable
    default Boolean hasStormCrown() { return null; }

    @Nullable
    default Boolean hasStormSet() { return null; }

    @Nullable
    default Boolean neutralStormSet() { return null; }

    @Nullable
    default Boolean validStormMob() { return null; }

    @Nullable
    default Boolean hasAbyssCrown() { return null; }

    @Nullable
    default Boolean hasAbyssRobes() { return null; }

    @Nullable
    default Boolean hasAbyssSet() { return null; }

    @Nullable
    default Boolean neutralAbyssSet() { return null; }

    @Nullable
    default Boolean validAbyssMob() { return null; }

    @Nullable
    default Boolean hasWanting() { return null; }
}
