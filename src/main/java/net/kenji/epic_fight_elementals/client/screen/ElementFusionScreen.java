package net.kenji.epic_fight_elementals.client.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.client.menu.ElementFusionMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

public class ElementFusionScreen extends AbstractContainerScreen<ElementFusionMenu> {

    public static final ResourceLocation TEXTURE =
            new ResourceLocation(EpicFightElementals.MODID, "textures/gui/element_fusion_station_menu.png");

    public ElementFusionScreen(ElementFusionMenu p_97741_, Inventory p_97742_, Component p_97743_) {
        super(p_97741_, p_97742_, p_97743_);

    }



    @Override
    protected void init() {
        super.init();
        this.inventoryLabelY = 10000;
        this.titleLabelY = 10000;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float pPartialTick, int pMouseX, int pMouseY) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, TEXTURE);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        guiGraphics.blit(TEXTURE, x, y, 0, 0, imageWidth, imageHeight);

        renderProgressArrow(guiGraphics, x, y);
        renderChargeBar(guiGraphics, x, y);
    }



    private void renderProgressArrow(GuiGraphics guiGraphics, int x, int y) {
        if (menu.isCrafting()) {
            guiGraphics.blit(TEXTURE, x + 78, y + 28, 199, 28, 20, menu.getScaledProgress());
        }
    }
    private void renderChargeBar(GuiGraphics guiGraphics, int x, int y) {
        if(menu.isCharging()) {
            guiGraphics.blit(TEXTURE, x + 146, y + 55, 196, 55, menu.getScaledProgress2(), -4);
        }
    }


    @Override
    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
        renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, delta);
        renderTooltip(guiGraphics, mouseX, mouseY);
    }
}
