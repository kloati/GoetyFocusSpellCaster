package com.k1sak1.goetyfocusspellcaster.api;

import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.projectiles.FlyingItem;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.handler.FocusBagItemHandler;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;

import java.util.ArrayList;
import java.util.List;

public final class FocusBagUtil {

    private FocusBagUtil() {
    }

    private static int storedSlots(IItemHandler bag) {
        return bag instanceof FocusBagHandler handler ? handler.getStoredSlots() : bag.getSlots();
    }

    private static ItemStack storedStack(IItemHandler bag, int slot) {
        return bag instanceof FocusBagHandler handler ? handler.getStoredStackInSlot(slot) : bag.getStackInSlot(slot);
    }

    public static boolean isEmpty(IItemHandler bag) {
        for (int i = 0; i < storedSlots(bag); ++i) {
            if (!storedStack(bag, i).isEmpty()) return false;
        }
        return true;
    }

    public static ItemStack createDrop(IItemHandler bag) {
        List<ItemStack> drops = createDrops(bag);
        if (drops.size() > 1) {
            throw new IllegalArgumentException("Use createDrops for a bag spanning multiple packs");
        }
        return drops.isEmpty() ? newBag(bag.getSlots()) : drops.get(0);
    }

    private static ItemStack newBag(int size) {
        return new ItemStack(size > FocusBagHandler.DEFAULT_SLOTS ? ModItems.FOCUS_PACK.get() : ModItems.FOCUS_BAG.get());
    }

    // Goety 物品预留第 0 格，每个非空页单独打包。 Goety reserves slot zero. Pack each nonempty page separately.
    public static List<ItemStack> createDrops(IItemHandler bag) {
        List<ItemStack> result = new ArrayList<>();
        int pageSize = FocusBagHandler.LARGE_SLOTS;
        for (int start = 0; start < storedSlots(bag); start += pageSize) {
            int end = Math.min(start + pageSize, storedSlots(bag));
            while (end > start && storedStack(bag, end - 1).isEmpty()) --end;
            if (end == start) continue;
            ItemStack drop = newBag(Math.max(bag.getSlots() - start, end - start));
            FocusBagItemHandler target = FocusBagItemHandler.get(drop);
            for (int i = start; i < end; ++i) {
                ItemStack stack = storedStack(bag, i);
                if (!stack.isEmpty()) target.setStackInSlot(i - start + 1, stack.copy());
            }
            result.add(drop);
        }
        return result;
    }

    public static void clear(IItemHandler bag) {
        if (bag instanceof FocusBagHandler handler) {
            handler.clearAll();
            return;
        }
        for (int i = 0; i < bag.getSlots(); i++) {
            bag.extractItem(i, Integer.MAX_VALUE, false);
        }
    }

    public static void dropToOwner(Entity entity, LivingEntity owner, ItemStack stack) {
        if (owner != null) {
            FlyingItem flyingItem = new FlyingItem(ModEntityType.FLYING_ITEM.get(), entity.level(),
                    entity.getX(), entity.getY() + 1.0D, entity.getZ());
            flyingItem.setOwner(owner);
            flyingItem.setItem(stack);
            flyingItem.setParticle(ParticleTypes.SOUL);
            flyingItem.setSecondsCool(30);
            entity.level().addFreshEntity(flyingItem);
        } else {
            ItemEntity itemEntity = entity.spawnAtLocation(stack);
            if (itemEntity != null) {
                itemEntity.setExtendedLifetime();
            }
        }
    }
}
