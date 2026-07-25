package net.kenji.epic_fight_elementals.mixins;

import net.kenji.epic_fight_elementals.capabilities.EFECapabilities;
import net.kenji.epic_fight_elementals.capabilities.IElementalCapability;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jline.utils.Log;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yesman.epicfight.api.client.animation.property.TrailInfo;

@Mixin(value = TrailInfo.class, remap = false)
public class MixinTrailInfo {

    @Inject(method = "texturePath", at = @At("RETURN"), cancellable = true)
    public void overwriteTexturePath(CallbackInfoReturnable<ResourceLocation> cir){
        Player player = Minecraft.getInstance().player;
        if(player == null)return;
        ItemStack itemStack = player.getMainHandItem();
        IElementalCapability elementalCapability = EFECapabilities.getElementalCapability(itemStack);
        if(elementalCapability == null) return;
        if(elementalCapability.getElementalHolder().getElementType().isPresent()){
            cir.setReturnValue(elementalCapability.getElementalHolder().getElementType().get().getTrailLoc());
        }
    }

}
