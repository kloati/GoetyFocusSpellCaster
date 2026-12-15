package com.k1sak1.goetyfocusspellcaster.mixin;

import com.Polarice3.Goety.utils.CuriosFinder;
import com.k1sak1.goetyfocusspellcaster.api.CurioCheck;
import com.k1sak1.goetyfocusspellcaster.api.GoetyFocusSpellCaster;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;

@Mixin(value = CuriosFinder.class, remap = false)
public abstract class CuriosFinderMixin {
    @Inject(method = {
            "noHeadWear", "hasCastTimeReduce", "hasMagicHat", "hasDarkRobe",
            "hasWildRobe", "hasWildCrown", "hasWildSet", "neutralWildSet",
            "validWildMob", "hasGeoRobe", "hasAmethystNecklace", "hasGeoSet",
            "neutralGeoSet", "validGeoMob", "hasVoidRobe", "hasVoidCrown",
            "hasVoidSet", "neutralVoidSet", "validVoidMob", "hasIllusionRobe",
            "hasWitchHat", "hasWitchRobe", "hasWarlockRobe", "hasNetherRobe",
            "hasNetherCrown", "hasNetherSet", "neutralNetherSet", "validNetherMob",
            "hasUnholyRobe", "hasUnholyHat", "hasUnholySet", "isWitchFriendly",
            "hasWitchSet", "hasNecroCrown", "hasNecroCape", "neutralNecroCrown",
            "neutralNecroCape", "hasNecroSet", "neutralNecroSet", "validNecroUndead",
            "hasNamelessCrown", "hasNamelessCape", "neutralNamelessCrown", "neutralNamelessCape",
            "hasNamelessSet", "neutralNamelessSet", "validNamelessUndead", "hasUndeadCrown",
            "hasUndeadCape", "hasUndeadSet", "hasFrostRobes", "hasFrostCrown",
            "hasFrostSet", "neutralFrostSet", "validFrostMob", "hasWindyRobes",
            "hasWindRobes", "hasWindCrown", "hasWindSet", "neutralWindSet",
            "validWindMob", "hasStormRobes", "hasStormCrown", "hasStormSet",
            "neutralStormSet", "validStormMob", "hasAbyssCrown", "hasAbyssRobes",
            "hasAbyssSet", "neutralAbyssSet", "validAbyssMob"
    }, at = @At("HEAD"), cancellable = true)
    private static void gfsc$check(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        gfsc$apply(entity, cir);
    }

    @Inject(method = "hasWanting", at = @At("HEAD"), cancellable = true)
    private static void gfsc$wanting(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        gfsc$apply(entity, cir);
    }

    @Unique
    private static void gfsc$apply(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof GoetyFocusSpellCaster caster) {
            // 未指定注入 ID 时，Mixin 使用目标方法名。 Mixin defaults the callback ID to the target method name.
            Boolean result = caster.checkCurio(CurioCheck.forMethod(cir.getId()));
            if (result != null) {
                cir.setReturnValue(result);
            }
        }
    }

    @Inject(method = "findCurio(Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Predicate;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("HEAD"), cancellable = true)
    private static void gfsc$find(LivingEntity entity, Predicate<ItemStack> filter, CallbackInfoReturnable<ItemStack> cir) {
        if (entity instanceof GoetyFocusSpellCaster caster) {
            ItemStack found = caster.findFocusCurio(filter);
            if (found != null) {
                cir.setReturnValue(found);
            }
        }
    }

    @Inject(method = "findCurio(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/Item;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("HEAD"), cancellable = true)
    private static void gfsc$findItem(LivingEntity entity, Item item, CallbackInfoReturnable<ItemStack> cir) {
        if (entity instanceof GoetyFocusSpellCaster caster) {
            ItemStack found = caster.findFocusCurio(stack -> stack.is(item));
            if (found != null) {
                cir.setReturnValue(found);
            }
        }
    }
}
