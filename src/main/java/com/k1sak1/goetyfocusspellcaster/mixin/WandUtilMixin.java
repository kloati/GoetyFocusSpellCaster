package com.k1sak1.goetyfocusspellcaster.mixin;

import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.utils.WandUtil;
import com.k1sak1.goetyfocusspellcaster.api.GoetyFocusSpellCaster;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = WandUtil.class, remap = false)
public class WandUtilMixin {

    @Inject(method = "findWand", at = @At("HEAD"), cancellable = true, remap = false)
    private static void gfsc$findWand(LivingEntity livingEntity, CallbackInfoReturnable<ItemStack> cir) {
        if (livingEntity instanceof GoetyFocusSpellCaster caster && caster.isCastingFocus()) {
            ItemStack useItem = livingEntity.getUseItem();
            if (!useItem.isEmpty() && useItem.getItem() instanceof IWand) {
                cir.setReturnValue(useItem);
            }
        }
    }
}
