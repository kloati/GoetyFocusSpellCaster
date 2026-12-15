package com.k1sak1.goetyfocusspellcaster.goal;

import com.Polarice3.Goety.api.magic.IChargingSpell;
import com.Polarice3.Goety.api.magic.ISpell;
import com.k1sak1.goetyfocusspellcaster.api.FocusCast;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.item.ItemStack;

import java.util.EnumSet;
import java.util.Objects;
import java.util.function.Supplier;

public final class FocusCastSettings {
    private int channelTicks = FocusCast.DEFAULT_CHANNEL_TICKS;
    private int postCastCooldown = 20;
    private int maxShots = Integer.MAX_VALUE;
    // 未指定时沿用聚晶自己的时序。 Unset values follow the selected spell.
    private int castTicks = -1;
    private int releaseTick = -1;
    private int chargeWarmup = -1;
    private int shotInterval = -1;
    private int focusCooldown = -1;
    private double minRange;
    private double maxRange = Double.POSITIVE_INFINITY;
    private boolean requiresLineOfSight = true;
    private boolean trackTarget = true;
    private boolean particles = true;
    private float volume = 1.0F;
    private float pitch = 1.0F;
    private EnumSet<Flag> flags = EnumSet.of(Flag.MOVE, Flag.LOOK);
    private Supplier<ItemStack> staff;

    public FocusCastSettings channelTicks(int ticks) {
        channelTicks = positive("channelTicks", ticks);
        return this;
    }

    public FocusCastSettings castTicks(int ticks) {
        castTicks = positive("castTicks", ticks);
        return this;
    }

    public FocusCastSettings releaseTick(int tick) {
        releaseTick = positive("releaseTick", tick);
        return this;
    }

    public FocusCastSettings chargeWarmup(int ticks) {
        chargeWarmup = nonNegative("chargeWarmup", ticks);
        return this;
    }

    public FocusCastSettings shotInterval(int ticks) {
        shotInterval = nonNegative("shotInterval", ticks);
        return this;
    }

    public FocusCastSettings maxShots(int shots) {
        maxShots = positive("maxShots", shots);
        return this;
    }

    public FocusCastSettings focusCooldown(int ticks) {
        focusCooldown = nonNegative("focusCooldown", ticks);
        return this;
    }

    public FocusCastSettings postCastCooldown(int ticks) {
        postCastCooldown = nonNegative("postCastCooldown", ticks);
        return this;
    }

    public FocusCastSettings range(double min, double max) {
        if (!Double.isFinite(min) || min < 0 || !(max >= min)) {
            throw new IllegalArgumentException("Expected 0 <= minRange <= maxRange");
        }
        minRange = min;
        maxRange = max;
        return this;
    }

    public FocusCastSettings requiresLineOfSight(boolean value) {
        requiresLineOfSight = value;
        return this;
    }

    public FocusCastSettings trackTarget(boolean value) {
        trackTarget = value;
        return this;
    }

    public FocusCastSettings particles(boolean value) {
        particles = value;
        return this;
    }

    public FocusCastSettings prepareSound(float volume, float pitch) {
        if (!Float.isFinite(volume) || !Float.isFinite(pitch) || volume < 0 || pitch <= 0) {
            throw new IllegalArgumentException("Expected non-negative volume and positive pitch");
        }
        this.volume = volume;
        this.pitch = pitch;
        return this;
    }

    public FocusCastSettings flags(Flag... values) {
        flags = EnumSet.noneOf(Flag.class);
        for (Flag flag : values) flags.add(flag);
        return this;
    }

    public FocusCastSettings staff(Supplier<ItemStack> factory) {
        staff = Objects.requireNonNull(factory);
        return this;
    }

    public int channelTicks() { return channelTicks; }
    public int postCastCooldown() { return postCastCooldown; }
    public int maxShots() { return maxShots; }
    public double minRange() { return minRange; }
    public double maxRange() { return maxRange; }
    public boolean requiresLineOfSight() { return requiresLineOfSight; }
    public boolean trackTarget() { return trackTarget; }
    public boolean particles() { return particles; }
    public float volume() { return volume; }
    public float pitch() { return pitch; }
    public EnumSet<Flag> goalFlags() { return flags.clone(); }

    public ItemStack staffOr(Supplier<ItemStack> fallback) {
        return (staff == null ? fallback : staff).get();
    }

    public int castTicks(ISpell spell, Mob mob, ItemStack wand) {
        return castTicks >= 0 ? castTicks : Math.max(1, spell.castDuration(mob, wand));
    }

    public int releaseTick(ISpell spell, Mob mob, ItemStack wand, int duration) {
        if (releaseTick >= 0) return Math.min(releaseTick, duration);
        if (castTicks < 0 && spell.castDuration(mob, wand) <= 0) return 1;
        return Math.max(1, duration - 1);
    }

    public int chargeWarmup(IChargingSpell spell, Mob mob, ItemStack wand) {
        return chargeWarmup >= 0 ? chargeWarmup : spell.castUp(mob, wand);
    }

    public int shotInterval(IChargingSpell spell, Mob mob, ItemStack wand, int shots) {
        return shotInterval >= 0 ? shotInterval : spell.Cooldown(mob, wand, shots);
    }

    public int focusCooldown(ISpell spell) {
        return focusCooldown >= 0 ? focusCooldown : FocusCast.cooldown(spell);
    }

    private static int positive(String name, int value) {
        if (value < 1) throw new IllegalArgumentException(name + " must be positive");
        return value;
    }

    private static int nonNegative(String name, int value) {
        if (value < 0) throw new IllegalArgumentException(name + " cannot be negative");
        return value;
    }
}
