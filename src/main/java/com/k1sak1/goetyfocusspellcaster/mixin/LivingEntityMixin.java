package com.k1sak1.goetyfocusspellcaster.mixin;

import com.k1sak1.goetyfocusspellcaster.api.GoetyFocusSpellCaster;
import com.k1sak1.goetyfocusspellcaster.api.FocusSpellData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Unique
    private FocusSpellData gfsc$activeCast() {
        if (this instanceof GoetyFocusSpellCaster caster) {
            FocusSpellData data = caster.getSpellData();
            if (data != null && !data.virtualWand.isEmpty() && caster.isCastingFocus()) {
                return data;
            }
        }
        return null;
    }

    @Inject(method = "isUsingItem", at = @At("HEAD"), cancellable = true)
    private void gfsc$usingItem(CallbackInfoReturnable<Boolean> cir) {
        if (gfsc$activeCast() != null) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getUseItem", at = @At("HEAD"), cancellable = true)
    private void gfsc$useItem(CallbackInfoReturnable<ItemStack> cir) {
        FocusSpellData data = gfsc$activeCast();
        if (data != null) {
            cir.setReturnValue(data.virtualWand);
        }
    }

    @Inject(method = "getUseItemRemainingTicks", at = @At("HEAD"), cancellable = true)
    private void gfsc$remainingTicks(CallbackInfoReturnable<Integer> cir) {
        FocusSpellData data = gfsc$activeCast();
        if (data != null) {
            cir.setReturnValue(Math.max(0, data.spellUseTimeRemaining));
        }
    }
}
