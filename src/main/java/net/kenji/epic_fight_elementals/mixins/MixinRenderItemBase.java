package net.kenji.epic_fight_elementals.mixins;

import com.mojang.blaze3d.vertex.PoseStack;
import net.kenji.epic_fight_elementals.api.ElementType;
import net.kenji.epic_fight_elementals.capabilities.EFECapabilities;
import net.kenji.epic_fight_elementals.capabilities.IElementalCapability;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yesman.epicfight.api.client.animation.property.TrailInfo;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.item.RenderItemBase;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

import java.util.Optional;

@Mixin(value = RenderItemBase.class, remap = false)
public class MixinRenderItemBase {

    @Unique ItemStack renderedItem;

    @Inject(method = "trailInfo", at = @At("RETURN"), cancellable = true)
    public void overrideTrailInfo(CallbackInfoReturnable<TrailInfo> cir){
        RenderItemBase self = (RenderItemBase)(Object)this;

        TrailInfo originalInfo = cir.getReturnValue();
        if(originalInfo == null)return;
        LocalPlayer player = Minecraft.getInstance().player;
        if(player == null)return;
        ItemStack itemStack = player.getMainHandItem();
        if(itemStack != renderedItem) return;
        IElementalCapability elementalCapability = EFECapabilities.getElementalCapability(itemStack);
        if(elementalCapability == null) return;
        Optional<ElementType> type = elementalCapability.getElementalHolder().getElementType();
        if(type.isEmpty())return;
        TrailInfo.Builder newInfoBuilder = originalInfo.unpackAsBuilder().texture(type.get().getTrailLoc());

       cir.setReturnValue(newInfoBuilder.create());
    }
    @Inject(method = "renderItemInHand", at = @At("RETURN"), cancellable = true)
    public void getItemInHand(ItemStack stack, LivingEntityPatch<?> entitypatch, InteractionHand hand, OpenMatrix4f[] poses, MultiBufferSource buffer, PoseStack poseStack, int packedLight, float partialTicks, CallbackInfo ci){
        this.renderedItem = stack;
    }

}
