package net.kenji.epic_fight_elementals.client.item_overrides;

import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.client.ItemOverrideManager;
import net.kenji.epic_fight_elementals.client.baked_models.SwordBakedModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.model.geometry.IGeometryBakingContext;
import net.minecraftforge.client.model.obj.ObjLoader;
import net.minecraftforge.client.model.obj.ObjModel;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class WeaponModelOverrides extends ItemOverrides {

    private final Map<ResourceLocation, BakedModel> modelCache = new HashMap<>();

    // Store everything needed to re-bake on demand
    private final IGeometryBakingContext context;
    private final ModelBaker baker;
    private final Function<Material, TextureAtlasSprite> spriteGetter;
    private final ModelState modelState;
    private final ResourceLocation guiModelLocation;

    private final ResourceLocation mainObjLocation;
    private final ResourceLocation sheathObjLocation;
    private final ResourceLocation inSheathObjLocation;

    Map<ItemDisplayContext, BakedModel> perspectives;

    public WeaponModelOverrides(IGeometryBakingContext context, ModelBaker baker,
                                Function<Material, TextureAtlasSprite> spriteGetter,
                                ModelState modelState, ResourceLocation guiModelLocation, ResourceLocation mainObjLocation, ResourceLocation sheathObjLocation, ResourceLocation inSheathObjLocation,Map<ItemDisplayContext, BakedModel> perspectives) {
        this.context = context;
        this.baker = baker;
        this.spriteGetter = spriteGetter;
        this.modelState = modelState;
        this.guiModelLocation = guiModelLocation;
        this.mainObjLocation = mainObjLocation;
        this.perspectives = perspectives;
        this.sheathObjLocation = sheathObjLocation;
        this.inSheathObjLocation = inSheathObjLocation;
    }

    @Override
    @Nullable
    public BakedModel resolve(BakedModel baseModel, ItemStack stack,
                              @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
        String sheathTag = stack.getOrCreateTag().getString("sheath");
        String inSheathTag = stack.getOrCreateTag().getString("inSheath");

        String mltVariant = getTextureVariantFromStack(stack);

        ResourceLocation modelId = !sheathTag.isEmpty() ? this.sheathObjLocation : !inSheathTag.isEmpty() ? this.inSheathObjLocation : this.mainObjLocation ;

        String mltId = mltVariant.isEmpty() ? null : mltVariant;
        return modelCache.computeIfAbsent(modelId, (location) -> bakeObjModel(location, mltId));
    }
    private BakedModel bakeObjModel(ResourceLocation objPath, @Nullable String mltVariant) {
        String mtlOverride = (mltVariant == null) ? null
                : EpicFightElementals.MODID + ":models/item/obj/variants/mtl/" + mltVariant + ".mtl";

        ObjModel objModel = ObjLoader.INSTANCE.loadModel(
                new ObjModel.ModelSettings(objPath, true, true, true, true, mtlOverride)
        );
        BakedModel baked = objModel.bake(context, baker, spriteGetter, modelState, ItemOverrides.EMPTY, objPath);

        // Wrap with the same perspectives map so GUI context still works
        return new SwordBakedModel(baked, this, perspectives);
    }


    private String getModelVariantFromStack(ItemStack stack) {
        // Read from NBT / DataComponents / capability
        CompoundTag tag = stack.getOrCreateTag();
        return tag.getString(ItemOverrideManager.MODEL_OVERRIDE_TAG); // fallback to default if empty
    }
    private String getTextureVariantFromStack(ItemStack stack) {
        // Read from NBT / DataComponents / capability
        CompoundTag tag = stack.getOrCreateTag();
        return tag.getString(ItemOverrideManager.TEXTURE_OVERRIDE_TAG); // fallback to default if empty
    }
}