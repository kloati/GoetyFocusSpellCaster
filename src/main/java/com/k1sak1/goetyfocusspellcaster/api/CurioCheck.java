package com.k1sak1.goetyfocusspellcaster.api;

import javax.annotation.Nullable;
import java.util.function.Function;
import java.util.HashMap;
import java.util.Map;

public enum CurioCheck {
    NO_HEAD_WEAR("noHeadWear", CurioOverrides::noHeadWear),
    CAST_TIME_REDUCE("hasCastTimeReduce", CurioOverrides::hasCastTimeReduce),
    MAGIC_HAT("hasMagicHat", CurioOverrides::hasMagicHat),
    DARK_ROBE("hasDarkRobe", CurioOverrides::hasDarkRobe),
    WILD_ROBE("hasWildRobe", CurioOverrides::hasWildRobe),
    WILD_CROWN("hasWildCrown", CurioOverrides::hasWildCrown),
    WILD_SET("hasWildSet", CurioOverrides::hasWildSet),
    NEUTRAL_WILD_SET("neutralWildSet", CurioOverrides::neutralWildSet),
    VALID_WILD_MOB("validWildMob", CurioOverrides::validWildMob),
    GEO_ROBE("hasGeoRobe", CurioOverrides::hasGeoRobe),
    AMETHYST_NECKLACE("hasAmethystNecklace", CurioOverrides::hasAmethystNecklace),
    GEO_SET("hasGeoSet", CurioOverrides::hasGeoSet),
    NEUTRAL_GEO_SET("neutralGeoSet", CurioOverrides::neutralGeoSet),
    VALID_GEO_MOB("validGeoMob", CurioOverrides::validGeoMob),
    VOID_ROBE("hasVoidRobe", CurioOverrides::hasVoidRobe),
    VOID_CROWN("hasVoidCrown", CurioOverrides::hasVoidCrown),
    VOID_SET("hasVoidSet", CurioOverrides::hasVoidSet),
    NEUTRAL_VOID_SET("neutralVoidSet", CurioOverrides::neutralVoidSet),
    VALID_VOID_MOB("validVoidMob", CurioOverrides::validVoidMob),
    ILLUSION_ROBE("hasIllusionRobe", CurioOverrides::hasIllusionRobe),
    WITCH_HAT("hasWitchHat", CurioOverrides::hasWitchHat),
    WITCH_ROBE("hasWitchRobe", CurioOverrides::hasWitchRobe),
    WARLOCK_ROBE("hasWarlockRobe", CurioOverrides::hasWarlockRobe),
    NETHER_ROBE("hasNetherRobe", CurioOverrides::hasNetherRobe),
    NETHER_CROWN("hasNetherCrown", CurioOverrides::hasNetherCrown),
    NETHER_SET("hasNetherSet", CurioOverrides::hasNetherSet),
    NEUTRAL_NETHER_SET("neutralNetherSet", CurioOverrides::neutralNetherSet),
    VALID_NETHER_MOB("validNetherMob", CurioOverrides::validNetherMob),
    UNHOLY_ROBE("hasUnholyRobe", CurioOverrides::hasUnholyRobe),
    UNHOLY_HAT("hasUnholyHat", CurioOverrides::hasUnholyHat),
    UNHOLY_SET("hasUnholySet", CurioOverrides::hasUnholySet),
    IS_WITCH_FRIENDLY("isWitchFriendly", CurioOverrides::isWitchFriendly),
    WITCH_SET("hasWitchSet", CurioOverrides::hasWitchSet),
    NECRO_CROWN("hasNecroCrown", CurioOverrides::hasNecroCrown),
    NECRO_CAPE("hasNecroCape", CurioOverrides::hasNecroCape),
    NEUTRAL_NECRO_CROWN("neutralNecroCrown", CurioOverrides::neutralNecroCrown),
    NEUTRAL_NECRO_CAPE("neutralNecroCape", CurioOverrides::neutralNecroCape),
    NECRO_SET("hasNecroSet", CurioOverrides::hasNecroSet),
    NEUTRAL_NECRO_SET("neutralNecroSet", CurioOverrides::neutralNecroSet),
    VALID_NECRO_UNDEAD("validNecroUndead", CurioOverrides::validNecroUndead),
    NAMELESS_CROWN("hasNamelessCrown", CurioOverrides::hasNamelessCrown),
    NAMELESS_CAPE("hasNamelessCape", CurioOverrides::hasNamelessCape),
    NEUTRAL_NAMELESS_CROWN("neutralNamelessCrown", CurioOverrides::neutralNamelessCrown),
    NEUTRAL_NAMELESS_CAPE("neutralNamelessCape", CurioOverrides::neutralNamelessCape),
    NAMELESS_SET("hasNamelessSet", CurioOverrides::hasNamelessSet),
    NEUTRAL_NAMELESS_SET("neutralNamelessSet", CurioOverrides::neutralNamelessSet),
    VALID_NAMELESS_UNDEAD("validNamelessUndead", CurioOverrides::validNamelessUndead),
    UNDEAD_CROWN("hasUndeadCrown", CurioOverrides::hasUndeadCrown),
    UNDEAD_CAPE("hasUndeadCape", CurioOverrides::hasUndeadCape),
    UNDEAD_SET("hasUndeadSet", CurioOverrides::hasUndeadSet),
    FROST_ROBES("hasFrostRobes", CurioOverrides::hasFrostRobes),
    FROST_CROWN("hasFrostCrown", CurioOverrides::hasFrostCrown),
    FROST_SET("hasFrostSet", CurioOverrides::hasFrostSet),
    NEUTRAL_FROST_SET("neutralFrostSet", CurioOverrides::neutralFrostSet),
    VALID_FROST_MOB("validFrostMob", CurioOverrides::validFrostMob),
    WINDY_ROBES("hasWindyRobes", CurioOverrides::hasWindyRobes),
    WIND_ROBES("hasWindRobes", CurioOverrides::hasWindRobes),
    WIND_CROWN("hasWindCrown", CurioOverrides::hasWindCrown),
    WIND_SET("hasWindSet", CurioOverrides::hasWindSet),
    NEUTRAL_WIND_SET("neutralWindSet", CurioOverrides::neutralWindSet),
    VALID_WIND_MOB("validWindMob", CurioOverrides::validWindMob),
    STORM_ROBES("hasStormRobes", CurioOverrides::hasStormRobes),
    STORM_CROWN("hasStormCrown", CurioOverrides::hasStormCrown),
    STORM_SET("hasStormSet", CurioOverrides::hasStormSet),
    NEUTRAL_STORM_SET("neutralStormSet", CurioOverrides::neutralStormSet),
    VALID_STORM_MOB("validStormMob", CurioOverrides::validStormMob),
    ABYSS_CROWN("hasAbyssCrown", CurioOverrides::hasAbyssCrown),
    ABYSS_ROBES("hasAbyssRobes", CurioOverrides::hasAbyssRobes),
    ABYSS_SET("hasAbyssSet", CurioOverrides::hasAbyssSet),
    NEUTRAL_ABYSS_SET("neutralAbyssSet", CurioOverrides::neutralAbyssSet),
    VALID_ABYSS_MOB("validAbyssMob", CurioOverrides::validAbyssMob),
    WANTING("hasWanting", CurioOverrides::hasWanting);

    private static final Map<String, CurioCheck> BY_METHOD = new HashMap<>();

    static {
        for (CurioCheck check : values()) {
            BY_METHOD.put(check.method, check);
        }
    }

    private final String method;

    private final Function<CurioOverrides, Boolean> getter;

    CurioCheck(String method, Function<CurioOverrides, Boolean> getter) {
        this.method = method;
        this.getter = getter;
    }

    @Nullable
    public Boolean query(CurioOverrides overrides) {
        return getter.apply(overrides);
    }

    public String method() {
        return method;
    }

    public static CurioCheck forMethod(String method) {
        return BY_METHOD.get(method);
    }
}
