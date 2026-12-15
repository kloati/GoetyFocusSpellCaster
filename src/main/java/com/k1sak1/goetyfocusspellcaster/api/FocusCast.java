package com.k1sak1.goetyfocusspellcaster.api;

import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.api.magic.IBreathingSpell;
import com.Polarice3.Goety.api.magic.IChargingSpell;
import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.magic.Spell;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.common.magic.SummonSpell;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;

public final class FocusCast {
    public static final int DEFAULT_CHANNEL_TICKS = 150;
    public static final int MAX_CHANNEL_TICKS = DEFAULT_CHANNEL_TICKS;

    private final Mob mob;
    private final ISpell spell;
    private final ItemStack focus;
    private final ItemStack wand;
    private int elapsed;
    private int shotTimer;
    private int shots;
    private boolean stopped;

    public FocusCast(Mob mob, ISpell spell, ItemStack focus, ItemStack wand) {
        this.mob = mob;
        this.spell = spell;
        this.focus = focus;
        this.wand = wand;
    }

    public static ItemStack buildWand(ItemStack staff, ItemStack focus) {
        ItemStack wand = staff.copy();
        IItemHandler handler = IWand.getItemHandler(wand);
        if (handler != null && handler.getSlots() > 0 && !focus.isEmpty()) {
            handler.insertItem(0, focus.copy(), false);
        }
        return wand;
    }

    public static boolean conditionsMet(Mob mob, ISpell spell) {
        if (!(mob.level() instanceof ServerLevel level)) {
            return false;
        }
        return spell instanceof Spell concrete ? concrete.conditionsMet(mob.level(), mob)
                : spell.conditionsMet(level, mob);
    }

    public static boolean canCast(Mob mob, ISpell spell) {
        return spell != null && (!(spell instanceof SummonSpell) || !mob.hasEffect(GoetyEffects.SUMMON_DOWN.get()))
                && conditionsMet(mob, spell);
    }

    public static int cooldown(ISpell spell) {
        return spell.defaultSpellCooldown() * (spell instanceof IChargingSpell ? 2 : 1);
    }

    public static int channelDuration(IChargingSpell spell, Mob mob, ItemStack wand, int warmup, int limit) {
        if (spell.everCharge()) return limit;
        return channelDuration(spell.shotsNumber(mob, wand), spell.Cooldown(mob, wand, 0), warmup, limit);
    }

    public static int channelDuration(int shots, int interval, int warmup, int limit) {
        return shots <= 0 ? limit : (int) Math.min((long) shots * Math.max(1, interval) + warmup, limit);
    }

    public int elapsed() {
        return elapsed;
    }

    public int shots() {
        return shots;
    }

    public void use(SpellStat stats) {
        if (!stopped && mob.level() instanceof ServerLevel level) {
            if (elapsed == 0) {
                spell.startSpell(level, mob, wand, stats);
            }
            spell.useSpell(level, mob, wand, ++elapsed, stats);
        }
    }

    public void fire(SpellStat stats) {
        if (!stopped && mob.level() instanceof ServerLevel level) {
            spell.SpellResult(level, mob, wand, stats);
            ++shots;
            if (spell instanceof IBreathingSpell breath) {
                breath.showWandBreath(mob, wand, stats);
            }
        }
    }

    // 普通目标每 tick 调用一次。动画驱动的生物可分别调用 use 和 fire。
    // Goals tick once per server tick. Animation controllers may call use and fire separately.
    public boolean tick(SpellStat stats, int duration, int warmup) {
        if (stopped || !(mob.level() instanceof ServerLevel)) return false;
        int releaseTick = spell instanceof IChargingSpell || spell.castDuration(mob, wand) <= 0 ? 1 : duration - 1;
        int interval = spell instanceof IChargingSpell charging ? charging.Cooldown(mob, wand, shots) : 0;
        return tickAt(stats, releaseTick, warmup, interval);
    }

    public boolean tickAt(SpellStat stats, int releaseTick, int warmup, int interval) {
        return tickAt(stats, releaseTick, warmup, interval, true);
    }

    public boolean tickAt(SpellStat stats, int releaseTick, int warmup, int interval, boolean particles) {
        if (stopped || !(mob.level() instanceof ServerLevel)) return false;
        use(stats);
        boolean release = spell instanceof IChargingSpell
                ? elapsed >= warmup && ++shotTimer >= interval
                : shots == 0 && elapsed >= releaseTick;
        if (release) {
            shotTimer = 0;
            fire(stats);
        }
        if (particles) spell.useParticle(mob.level(), mob, wand);
        return release;
    }

    public void stop(SpellStat stats) {
        if (!stopped && mob.level() instanceof ServerLevel level) {
            stopped = true;
            spell.stopSpell(level, mob, wand, focus, elapsed, stats);
        }
    }
}
