package com.k1sak1.goetyfocusspellcaster;

import com.k1sak1.goetyfocusspellcaster.menu.FocusBagMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(FocusCasterMod.ID)
public final class FocusCasterMod {
    public static final String ID = "goetyfocusspellcaster";
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, ID);
    public static final RegistryObject<MenuType<FocusBagMenu>> FOCUS_BAG =
            MENUS.register("focus_bag", () -> IForgeMenuType.create(FocusBagMenu::new));

    public FocusCasterMod(FMLJavaModLoadingContext context) {
        MENUS.register(context.getModEventBus());
    }
}
