package com.k1sak1.goetyfocusspellcaster.menu;

import com.k1sak1.goetyfocusspellcaster.api.FocusBagHandler;
import com.k1sak1.goetyfocusspellcaster.api.FocusBagHolder;
import com.k1sak1.goetyfocusspellcaster.FocusCasterMod;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;

public class FocusBagMenu extends AbstractContainerMenu {

    public static final int SMALL_FOCUS_SLOTS = FocusBagHandler.DEFAULT_SLOTS;
    public static final int LARGE_FOCUS_SLOTS = FocusBagHandler.LARGE_SLOTS;

    private final Entity entity;
    private final int focusSlots;
    private final DataSlot page = DataSlot.standalone();

    public FocusBagMenu(int id, Inventory inventory, FriendlyByteBuf data) {
        this(FocusCasterMod.FOCUS_BAG.get(), id, inventory, data);
    }

    public FocusBagMenu(MenuType<?> type, int id, Inventory inventory, FriendlyByteBuf data) {
        this(type, id, inventory, inventory.player.level().getEntity(data.readVarInt()),
                new ItemStackHandler(data.readVarInt()));
    }

    public FocusBagMenu(MenuType<?> type, int id, Inventory inventory, Entity entity) {
        this(type, id, inventory, entity, ((FocusBagHolder) entity).getFocusBag());
    }

    private FocusBagMenu(MenuType<?> type, int containerId, Inventory playerInventory, Entity entity,
                         IItemHandler handler) {
        super(type, containerId);
        this.entity = entity;
        this.focusSlots = handler.getSlots();
        addDataSlot(page);
        int top = isLarge() ? 37 : 25;
        for (int slot = 0; slot < focusSlots; ++slot) {
            int local = slot % LARGE_FOCUS_SLOTS;
            final int slotId = slot;
            final int slotPage = slot / LARGE_FOCUS_SLOTS;
            addSlot(new SlotItemHandler(handler, slot, 44 + local % 5 * 18, top + local / 5 * 18) {
                @Override
                public boolean isActive() {
                    return page.get() == slotPage && slotId < handler.getSlots();
                }

                @Override
                public ItemStack getItem() {
                    return slotId < handler.getSlots() ? super.getItem() : ItemStack.EMPTY;
                }

                @Override
                public boolean mayPlace(ItemStack stack) {
                    return isActive() && super.mayPlace(stack);
                }

                @Override
                public boolean mayPickup(Player player) {
                    return isActive() && super.mayPickup(player);
                }
            });
        }
        int inventoryTop = isLarge() ? 145 : 84;
        int hotbarTop = isLarge() ? 203 : 142;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, inventoryTop + i * 18));
            }
        }
        for (int i = 0; i < 9; i++) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, hotbarTop));
        }
    }

    public boolean isLarge() {
        return focusSlots > SMALL_FOCUS_SLOTS;
    }

    public int getPage() {
        return page.get();
    }

    public int getPageCount() {
        return 1 + (focusSlots - 1) / LARGE_FOCUS_SLOTS;
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (!stillValid(player) || (button != 0 && button != 1) || !getCarried().isEmpty()) return false;
        int next = page.get() + (button == 0 ? -1 : 1);
        if (next < 0 || next >= getPageCount()) return false;
        page.set(next);
        broadcastChanges();
        return true;
    }

    public Entity getEntity() {
        return this.entity;
    }

    public int getFocusSlots() {
        return this.focusSlots;
    }

    public int getImageWidth() {
        return 176;
    }

    public int getImageHeight() {
        return isLarge() ? 227 : 166;
    }

    public int getInventoryLabelY() {
        return isLarge() ? 133 : 73;
    }

    @Override
    public void clicked(int slot, int button, ClickType type, Player player) {
        if (!stillValid(player) || slot >= slots.size() || slot >= 0 && !slots.get(slot).isActive()) return;
        super.clicked(slot, button, type, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= this.slots.size() || !stillValid(player)) {
            return ItemStack.EMPTY;
        }
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.isActive() && slot.hasItem()) {
            ItemStack slotStack = slot.getItem();
            itemstack = slotStack.copy();
            if (index < this.focusSlots) {
                if (!this.moveItemStackTo(slotStack, this.focusSlots, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                int start = page.get() * LARGE_FOCUS_SLOTS;
                int end = Math.min(focusSlots, start + LARGE_FOCUS_SLOTS);
                if (!this.moveItemStackTo(slotStack, start, end, false)) return ItemStack.EMPTY;
            }
            if (slotStack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return itemstack;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.entity != null && this.entity.isAlive() && !this.entity.isRemoved()
                && player.level() == this.entity.level()
                && (player.level().isClientSide || this.entity instanceof FocusBagHolder holder
                    && holder.getFocusBag().getSlots() == this.focusSlots)
                && player.distanceToSqr(this.entity) <= 256.0D;
    }
}
