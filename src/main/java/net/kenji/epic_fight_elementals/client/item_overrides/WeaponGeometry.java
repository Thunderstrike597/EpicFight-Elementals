package net.kenji.epic_fight_elementals.client.item_overrides;

import net.kenji.epic_fight_elementals.client.baked_models.SwordBakedModel;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraftforge.client.model.geometry.IGeometryBakingContext;
import net.minecraftforge.client.model.geometry.IUnbakedGeometry;
import net.minecraftforge.client.model.obj.ObjLoader;
import net.minecraftforge.client.model.obj.ObjModel;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class WeaponGeometry implements IUnbakedGeometry<WeaponGeometry> {

    private final ResourceLocation mainObjPath;
    private final ResourceLocation sheathObjPath;
    private final ResourceLocation inSheathObjPath;
    private final ResourceLocation guiTexture;

    public WeaponGeometry(ResourceLocation defaultObjPath, ResourceLocation sheathObjPath, ResourceLocation inSheathObjPath, @Nullable ResourceLocation guiTexture) {
        this.mainObjPath = defaultObjPath;
        this.sheathObjPath = sheathObjPath;
        this.inSheathObjPath = inSheathObjPath;
        this.guiTexture = guiTexture;

    }

    @Override
    public BakedModel bake(IGeometryBakingContext context, ModelBaker baker,
                           Function<Material, TextureAtlasSprite> spriteGetter,
                           ModelState modelState, ItemOverrides overrides, ResourceLocation modelLocation) {
        try {
            return doBake(context, baker, spriteGetter, modelState, overrides, modelLocation);
        } catch (Throwable t) {
            // TEMP DEBUG: ModelBakery swallows the real stack trace and only logs
            // the exception message. Print the full trace ourselves so we can see
            // exactly which line/call is throwing.
            System.err.println("=== WeaponGeometry.bake() FAILED for " + modelLocation + " ===");
            t.printStackTrace();
            throw t;
        }
    }

    private BakedModel doBake(IGeometryBakingContext context, ModelBaker baker,
                              Function<Material, TextureAtlasSprite> spriteGetter,
                              ModelState modelState, ItemOverrides overrides, ResourceLocation modelLocation) {

        ObjModel objModel = ObjLoader.INSTANCE.loadModel(new ObjModel.ModelSettings(
                this.mainObjPath,
                true,
                true,
                true,
                true,
                null
        ));
        BakedModel baseModel = objModel.bake(context, baker, spriteGetter, modelState, overrides, modelLocation);

        // Bake flat 2D perspectives if a gui model was specified in JSON
        Map<ItemDisplayContext, BakedModel> perspectives = new HashMap<>();
        if (guiTexture != null) {
            // Build the unbaked model with the texture, then resolve parent via baker
            BlockModel guiUnbaked = BlockModel.fromString(
                    "{\"parent\":\"item/generated\",\"textures\":{\"layer0\":\"" + guiTexture + "\"}}"
            );
            guiUnbaked.name = modelLocation + "_gui";

            // Resolve the parent chain manually
            guiUnbaked.resolveParents(baker::getModel);

            BakedModel guiModel = guiUnbaked.bake(baker, spriteGetter, modelState, modelLocation);
            if (guiModel != null) {
                perspectives.put(ItemDisplayContext.GUI, guiModel);
                perspectives.put(ItemDisplayContext.GROUND, guiModel);
                perspectives.put(ItemDisplayContext.FIXED, guiModel);
            }
        }

        WeaponModelOverrides customOverrides = new WeaponModelOverrides(context, baker, spriteGetter, modelState, modelLocation, this.mainObjPath, this.sheathObjPath, inSheathObjPath, perspectives);
        return new SwordBakedModel(baseModel, customOverrides, perspectives);
    }

}