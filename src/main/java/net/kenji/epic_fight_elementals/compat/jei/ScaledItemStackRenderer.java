package net.kenji.epic_fight_elementals.compat.jei;

import com.mojang.blaze3d.vertex.PoseStack;
import mezz.jei.api.ingredients.IIngredientRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Renders an ItemStack scaled down (or up) from the default 16x16, centered on the slot. */
public class ScaledItemStackRenderer implements IIngredientRenderer<ItemStack> {

    private final float scale;

    public ScaledItemStackRenderer(float scale) {
        this.scale = scale;
    }

    @Override
    public void render(GuiGraphics guiGraphics, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        PoseStack pose = guiGraphics.pose();
        pose.pushPose();
        // scale around the icon's own center (8,8 in its native 16x16 space)
        pose.translate(8.0, 8.0, 0.0);
        pose.scale(scale, scale, 1.0f);
        pose.translate(-8.0, -8.0, 0.0);
        guiGraphics.renderItem(stack, 0, 0);
        guiGraphics.renderItemDecorations(Minecraft.getInstance().font, stack, 0, 0);
        pose.popPose();
    }

    @Override
    public List<Component> getTooltip(ItemStack ingredient, TooltipFlag tooltipFlag) {
        return List.of();
    }

    @Override
    public int getWidth() {
        return (int) (16 * scale);
    }

    @Override
    public int getHeight() {
        return (int) (16 * scale);
    }
}