package com.k1sak1.goetyfocusspellcaster.goal;

import com.Polarice3.Goety.api.items.magic.IFocus;
import com.Polarice3.Goety.api.magic.IChargingSpell;
import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.WandUtil;
import com.k1sak1.goetyfocusspellcaster.api.FocusCast;
import com.k1sak1.goetyfocusspellcaster.api.FocusCaster;
import com.k1sak1.goetyfocusspellcaster.api.FocusSpellData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

public class FocusCastGoal extends Goal {
    protected final Mob mob;
    protected final FocusCaster caster;
    protected final FocusCastSettings settings = new FocusCastSettings();
    protected ItemStack focus = ItemStack.EMPTY;
    protected ItemStack wand = ItemStack.EMPTY;
    protected ISpell spell;
    private final List<Integer> rotation = new ArrayList<>();
    private int nextSlot;
    protected FocusCast cast;
    protected int duration;

    public FocusCastGoal(FocusCaster caster) {
        this(caster, settings -> {});
    }

    public FocusCastGoal(FocusCaster caster, Consumer<FocusCastSettings> configure) {
        this.caster = caster;
        this.mob = caster.casterMob();
        configure.accept(settings);
        setFlags(settings.goalFlags());
    }

    @Override
    public boolean canUse() {
        LivingEntity target = mob.getTarget();
        if (!caster.isFocusCastingEnabled() || caster.isFocusCastBlocked() || !hasTarget(target)
                || caster.getFocusCastState().getPostCastCooldown() > 0 || !canStartCasting(target)) {
            return false;
        }
        IItemHandler bag = caster.getFocusBag();
        List<Integer> ready = new ArrayList<>();
        for (int i = 0; i < bag.getSlots(); ++i) {
            ItemStack stack = bag.getStackInSlot(i);
            if (stack.isEmpty() || !(stack.getItem() instanceof IFocus item)) continue;
            ISpell candidate = item.getSpell();
            if (candidate != null && canUseFocus(i, stack, candidate)) ready.add(i);
        }
        if (ready.isEmpty()) {
            return false;
        }
        int selected = selectSlot(Collections.unmodifiableList(ready));
        if (!ready.contains(selected)) return false;
        focus = bag.getStackInSlot(selected).copy();
        spell = ((IFocus) focus.getItem()).getSpell();
        return spell != null;
    }

    protected boolean canStartCasting(LivingEntity target) {
        double distance = mob.distanceToSqr(target);
        double min = minRange();
        double max = maxRange();
        return distance >= min * min && distance <= max * max
                && (!requiresLineOfSight() || mob.hasLineOfSight(target));
    }

    protected double minRange() { return settings.minRange(); }

    protected double maxRange() { return settings.maxRange(); }

    protected boolean requiresLineOfSight() { return settings.requiresLineOfSight(); }

    protected boolean canUseFocus(int slot, ItemStack stack, ISpell candidate) {
        return caster.isFocusAllowed(stack) && caster.getFocusCastState().getFocusCooldown(stack) <= 0
                && FocusCast.canCast(mob, candidate);
    }

    // 返回实际槽位编号，负值跳过本次施法。 Return a bag slot, or a negative value to skip this cast.
    protected int selectSlot(List<Integer> ready) {
        while (nextSlot < rotation.size()) {
            int slot = rotation.get(nextSlot++);
            if (ready.contains(slot)) {
                return slot;
            }
        }
        rotation.clear();
        rotation.addAll(ready);
        for (int i = rotation.size() - 1; i > 0; --i) {
            Collections.swap(rotation, i, mob.getRandom().nextInt(i + 1));
        }
        nextSlot = 1;
        return rotation.get(0);
    }

    protected boolean hasTarget(LivingEntity target) {
        return target != null && target.isAlive() && !mob.isDeadOrDying() && !mob.isRemoved();
    }

    @Override
    public boolean canContinueToUse() {
        return cast != null && hasTarget(mob.getTarget()) && caster.getSpellData().spellUseTimeRemaining > 0
                && cast.shots() < maxShots() && canContinueCasting();
    }

    protected boolean canContinueCasting() {
        return FocusCast.conditionsMet(mob, spell);
    }

    @Override
    public void start() {
        wand = FocusCast.buildWand(staff(), focus);
        duration = Math.max(1, castDuration());
        cast = new FocusCast(mob, spell, focus, wand);
        caster.getSpellData().beginCast(wand.copy(), duration);
        caster.setFocusCasting(true);
        caster.setCurrentSpellName(ForgeRegistries.ITEMS.getKey(focus.getItem()).toString());
        onCastStart();
        caster.getFocusCastState().setFocusCooldown(focus, focusCooldown());
        playPrepareSound();
    }

    protected void playPrepareSound() {
        SoundEvent sound = spell.CastingSound(mob);
        if (sound != null && settings.volume() > 0) {
            mob.playSound(sound, settings.volume(), settings.pitch());
        }
    }

    @Override
    public void tick() {
        FocusSpellData data = caster.getSpellData();
        if (settings.trackTarget() && mob.getTarget() != null) lookAtTarget(mob.getTarget());
        if (cast != null) tickCast(stats(false));
        data.setRemaining(data.spellUseTimeRemaining - 1);
    }

    protected void lookAtTarget(LivingEntity target) {
        MobUtil.instaLook(mob, target);
    }

    protected void tickCast(SpellStat stats) {
        if (cast.tickAt(stats, releaseTick(), chargeWarmup(), shotInterval(cast.shots()), settings.particles())) {
            onRelease();
        }
    }

    protected int releaseTick() {
        return spell instanceof IChargingSpell ? 1 : settings.releaseTick(spell, mob, wand, duration);
    }

    protected int shotInterval(int shotsFired) {
        return spell instanceof IChargingSpell charging ? settings.shotInterval(charging, mob, wand, shotsFired) : 0;
    }

    protected int maxShots() {
        return settings.maxShots();
    }

    protected int maxChannelTicks() {
        return settings.channelTicks();
    }

    protected void onRelease() {}

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void stop() {
        if (cast != null) {
            cast.stop(stats(true));
            cast = null;
            caster.getSpellData().clearCast();
            caster.setFocusCasting(false);
            caster.setCurrentSpellName("");
            onCastStop();
            caster.getFocusCastState().setPostCastCooldown(postCastCooldown());
            focus = wand = ItemStack.EMPTY;
            spell = null;
        }
    }

    protected ItemStack staff() {
        return settings.staffOr(() -> new ItemStack(ModItems.DARK_WAND.get()));
    }

    protected int castDuration() {
        if (spell instanceof IChargingSpell charging) {
            return channelDuration(charging, chargeWarmup());
        }
        return settings.castTicks(spell, mob, wand);
    }

    protected int channelDuration(IChargingSpell charging, int warmup) {
        if (charging.everCharge()) return maxChannelTicks();
        return FocusCast.channelDuration(charging.shotsNumber(mob, wand), shotInterval(0), warmup, maxChannelTicks());
    }

    protected int chargeWarmup() {
        return spell instanceof IChargingSpell charging ? settings.chargeWarmup(charging, mob, wand) : 0;
    }

    protected int focusCooldown() {
        return settings.focusCooldown(spell);
    }

    protected int postCastCooldown() {
        return settings.postCastCooldown();
    }

    protected SpellStat stats(boolean stopping) {
        return WandUtil.getStats(mob, spell);
    }

    protected void onCastStart() {}

    protected void onCastStop() {}
}
