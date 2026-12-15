package com.k1sak1.goetyfocusspellcaster.client;

import com.k1sak1.goetyfocusspellcaster.FocusCasterMod;
import com.k1sak1.goetyfocusspellcaster.menu.FocusBagMenu;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.components.Button;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.api.distmarker.Dist;

@Mod.EventBusSubscriber(modid = FocusCasterMod.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class FocusBagScreen extends AbstractContainerScreen<FocusBagMenu> {

    private static final ResourceLocation FOCUS_BAG_TEXTURE = new ResourceLocation("goety",
            "textures/gui/container/focus_bag.png");
    private static final ResourceLocation FOCUS_PACK_TEXTURE = new ResourceLocation("goety",
            "textures/gui/container/focus_pack.png");

    private Button previous;
    private Button next;

    @SubscribeEvent
    public static void register(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(FocusCasterMod.FOCUS_BAG.get(), FocusBagScreen::new));
    }

    public FocusBagScreen(FocusBagMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = menu.getImageWidth();
        this.imageHeight = menu.getImageHeight();
    }

    @Override
    protected void init() {
        super.init();
        if (menu.getPageCount() > 1) {
            previous = pageButton("<", 44, 0);
            next = pageButton(">", 116, 1);
        }
        this.inventoryLabelY = this.menu.getInventoryLabelY();
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
    }

    private Button pageButton(String label, int x, int button) {
        return addRenderableWidget(Button.builder(Component.literal(label), b -> {
            if (minecraft != null && minecraft.gameMode != null) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button);
            }
        }).bounds(leftPos + x, topPos + 18, 16, 16).build());
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int x, int y) {
        super.renderLabels(graphics, x, y);
        if (menu.getPageCount() > 1) {
            graphics.drawCenteredString(font, (menu.getPage() + 1) + "/" + menu.getPageCount(), imageWidth / 2, 23, 0xFFFFFF);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        if (menu.getPageCount() > 1) {
            previous.active = menu.getPage() > 0 && menu.getCarried().isEmpty();
            next.active = menu.getPage() + 1 < menu.getPageCount() && menu.getCarried().isEmpty();
        }
        this.renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTicks);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTicks, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        if (this.minecraft != null) {
            int i = (this.width - this.imageWidth) / 2;
            int j = (this.height - this.imageHeight) / 2;
            ResourceLocation texture = this.menu.isLarge()
                    ? FOCUS_PACK_TEXTURE
                    : FOCUS_BAG_TEXTURE;
            guiGraphics.blit(texture, i, j, 0, 0, this.imageWidth, this.imageHeight);
            int count = this.menu.getFocusSlots() - this.menu.getPage() * FocusBagMenu.LARGE_FOCUS_SLOTS;
            for (int slot = count; this.menu.isLarge() && slot < FocusBagMenu.LARGE_FOCUS_SLOTS; ++slot) {
                int x = i + 43 + slot % 5 * 18;
                int y = j + 36 + slot / 5 * 18;
                guiGraphics.fill(x, y, x + 18, y + 18, 0xCD24150F);
            }
        }
    }
}
