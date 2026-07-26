package net.kenji.epic_fight_elementals.registry;

import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.recipes.ElementFusionRecipe;
import net.kenji.epic_fight_elementals.recipes.pedestal.FusionRecipe;
import net.kenji.epic_fight_elementals.recipes.pedestal.FusionRecipeSerializer;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIAlSIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, EpicFightElementals.MODID);
    public static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, EpicFightElementals.MODID);

    public static final RegistryObject<RecipeSerializer<ElementFusionRecipe>> ELEMENT_FUSION_SERIALIZER =
            SERIAlSIZERS.register("element_fusion", () -> ElementFusionRecipe.Serializer.INSTANCE);

    public static final RegistryObject<RecipeSerializer<FusionRecipe>> FUSION_SERIALIZER =
            SERIAlSIZERS.register("fusion", FusionRecipeSerializer::new);

    public static final RegistryObject<RecipeType<FusionRecipe>> FUSION_TYPE =
            TYPES.register("fusion", () -> new RecipeType<FusionRecipe>() {
                @Override
                public String toString() {
                    return "fusion";
                }
            });
    public static void register(IEventBus eventBus) {
        SERIAlSIZERS.register(eventBus);
        TYPES.register(eventBus);
    }
}
