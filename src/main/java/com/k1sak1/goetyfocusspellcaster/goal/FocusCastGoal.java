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
import java.util.EnumSet;
import java.util.List;

public class FocusCastGoal extends Goal {
    protected final Mob mob;
    protected final FocusCaster caster;
    protected ItemStack focus = ItemStack.EMPTY;
    protected ItemStack wand = ItemStack.EMPTY;
    protected ISpell spell;
    private final List<Integer> rotation = new ArrayList<>();
    private int nextSlot;
    protected FocusCast cast;
    protected int duration;

    public FocusCastGoal(FocusCaster caster) {
        this.caster = caster;
        this.mob = caster.casterMob();
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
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

    protected double minRange() { return 0.0D; }

    protected double maxRange() { return Double.POSITIVE_INFINITY; }

    protected boolean requiresLineOfSight() { return true; }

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
        if (sound != null) {
            mob.playSound(sound, 1.0F, 1.0F);
        }
    }

    @Override
    public void tick() {
        FocusSpellData data = caster.getSpellData();
        if (mob.getTarget() != null) lookAtTarget(mob.getTarget());
        if (cast != null) tickCast(stats(false));
        data.setRemaining(data.spellUseTimeRemaining - 1);
    }

    protected void lookAtTarget(LivingEntity target) {
        MobUtil.instaLook(mob, target);
    }

    protected void tickCast(SpellStat stats) {
        if (cast.tickAt(stats, releaseTick(), chargeWarmup(), shotInterval(cast.shots()))) {
            onRelease();
        }
    }

    protected int releaseTick() {
        return spell instanceof IChargingSpell || spell.castDuration(mob, wand) <= 0 ? 1 : duration - 1;
    }

    protected int shotInterval(int shotsFired) {
        return spell instanceof IChargingSpell charging ? charging.Cooldown(mob, wand, shotsFired) : 0;
    }

    protected int maxShots() {
        return Integer.MAX_VALUE;
    }

    protected int maxChannelTicks() {
        return FocusCast.MAX_CHANNEL_TICKS;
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
        return new ItemStack(ModItems.DARK_WAND.get());
    }

    protected int castDuration() {
        if (spell instanceof IChargingSpell charging) {
            if (charging.everCharge()) return maxChannelTicks();
            return FocusCast.channelDuration(charging.shotsNumber(mob, wand), shotInterval(0), chargeWarmup(), maxChannelTicks());
        }
        return Math.max(1, spell.castDuration(mob, wand));
    }

    protected int chargeWarmup() {
        return spell instanceof IChargingSpell charging ? charging.castUp(mob, wand) : 0;
    }

    protected int focusCooldown() {
        return FocusCast.cooldown(spell);
    }

    protected int postCastCooldown() {
        return 20;
    }

    protected SpellStat stats(boolean stopping) {
        return WandUtil.getStats(mob, spell);
    }

    protected void onCastStart() {}

    protected void onCastStop() {}
}
