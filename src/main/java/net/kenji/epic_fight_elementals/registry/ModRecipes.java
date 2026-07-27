package net.kenji.epic_fight_elementals.registry;

import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.recipes.ElementFusionRecipe;
import net.kenji.epic_fight_elementals.recipes.pedestal.ElementalFusionRecipe;
import net.kenji.epic_fight_elementals.recipes.pedestal.ElementalFusionRecipeSerializer;
import net.kenji.epic_fight_elementals.recipes.pedestal.rune_fusion.RuneFusionRecipe;
import net.kenji.epic_fight_elementals.recipes.pedestal.rune_fusion.RuneFusionRecipeSerializer;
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


    public static final RegistryObject<RecipeSerializer<ElementalFusionRecipe>> ELEMENTAL_FUSION_SERIALIZER =
            SERIAlSIZERS.register("elemental_fusion", ElementalFusionRecipeSerializer::new);

    public static final RegistryObject<RecipeSerializer<RuneFusionRecipe>> RUNE_FUSION_SERIALIZER =
            SERIAlSIZERS.register("rune_fusion", RuneFusionRecipeSerializer::new);
    public static final RegistryObject<RecipeType<RuneFusionRecipe>> RUNE_FUSION_TYPE =
            TYPES.register("rune_fusion", () -> new RecipeType<RuneFusionRecipe>() {
                @Override
                public String toString() {
                    return "rune_fusion";
                }
            });
    public static final RegistryObject<RecipeType<ElementalFusionRecipe>> ELEMENTAL_FUSION_TYPE =
            TYPES.register("elemental_fusion", () -> new RecipeType<ElementalFusionRecipe>() {
                @Override
                public String toString() {
                    return "elemental_fusion";
                }
            });
    public static void register(IEventBus eventBus) {
        SERIAlSIZERS.register(eventBus);
        TYPES.register(eventBus);
    }
}
