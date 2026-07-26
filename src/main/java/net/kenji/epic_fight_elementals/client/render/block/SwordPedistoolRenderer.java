package net.kenji.epic_fight_elementals.client.render.block;

import com.mojang.blaze3d.vertex.PoseStack;
import net.kenji.epic_fight_elementals.blocks.entity.AbstractPedestalBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class SwordPedistoolRenderer implements BlockEntityRenderer<AbstractPedestalBlockEntity> {

    private final ItemRenderer itemRenderer;

    public SwordPedistoolRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(
            AbstractPedestalBlockEntity pedestal,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay
    ) {
        ItemStack stack = pedestal.getHeldItem();

        if (stack.isEmpty() || pedestal.getLevel() == null) return;

        poseStack.pushPose();

        // Center + above block
        poseStack.translate(0.45D, 0.95D, 0.45D);
        poseStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(90));  // Flip upside down

        poseStack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(45));  // Flip upside down
        poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(90));   // Optional: slight angle for visual interest

        poseStack.scale(0.25F, 0.25F, 0.25F);

        int light = net.minecraft.client.renderer.LevelRenderer.getLightColor(
                pedestal.getLevel(),
                pedestal.getBlockPos().above()
        );

        Minecraft.getInstance().getItemRenderer().renderStatic(
                stack,
                ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
                light,  // Use the calculated light instead of hardcoded 15
                OverlayTexture.NO_OVERLAY,
                poseStack,
                buffer,
                pedestal.getLevel(),
                0
        );
        poseStack.popPose();
    }
}
