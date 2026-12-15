package com.k1sak1.goetyfocusspellcaster.api;

import com.k1sak1.goetyfocusspellcaster.FocusCasterMod;
import com.k1sak1.goetyfocusspellcaster.menu.FocusBagMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkHooks;

public interface FocusBagHolder {
    FocusBagHandler getFocusBag();

    default Component getFocusBagTitle() {
        return ((Entity) this).getDisplayName();
    }

    // 调用方负责检查交互权限。 Check ownership or other permissions before opening.
    default void openFocusBag(ServerPlayer player) {
        Entity entity = (Entity) this;
        NetworkHooks.openScreen(player, new SimpleMenuProvider(
                (id, inventory, p) -> new FocusBagMenu(FocusCasterMod.FOCUS_BAG.get(), id, inventory, entity),
                getFocusBagTitle()), buf -> buf.writeVarInt(entity.getId()).writeVarInt(getFocusBag().getSlots()));
    }
}
