package net.kenji.epic_fight_elementals.registry;

import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.recipes.ElementFusionRecipe;
import net.kenji.epic_fight_elementals.recipes.pedestal.elemental_fusion.RuneFusionRecipe;
import net.kenji.epic_fight_elementals.recipes.pedestal.elemental_fusion.RuneFusionRecipeSerializer;
import net.kenji.epic_fight_elementals.recipes.pedestal.elemental_rebirth.ElementalRebirthRecipe;
import net.kenji.epic_fight_elementals.recipes.pedestal.elemental_rebirth.ElementalRebirthRecipeSerializer;
import net.kenji.epic_fight_elementals.recipes.pedestal.item_infusion.ItemInfusionRecipe;
import net.kenji.epic_fight_elementals.recipes.pedestal.item_infusion.ItemInfusionRecipeSerializer;
import net.kenji.epic_fight_elementals.recipes.pedestal.rune_fusion.ElementalFusionRecipe;
import net.kenji.epic_fight_elementals.recipes.pedestal.rune_fusion.ElementalFusionRecipeSerializer;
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


    public static final RegistryObject<RecipeSerializer<RuneFusionRecipe>> RUNE_FUSION_SERIALIZER =
            SERIAlSIZERS.register("rune_fusion", RuneFusionRecipeSerializer::new);

    public static final RegistryObject<RecipeSerializer<ElementalFusionRecipe>> ELEMENTAL_FUSION_SERIALIZER =
            SERIAlSIZERS.register("elemental_fusion", ElementalFusionRecipeSerializer::new);

    public static final RegistryObject<RecipeSerializer<ElementalRebirthRecipe>> ELEMENTAL_REBIRTH_SERIALIZER =
            SERIAlSIZERS.register("elemental_rebirth", ElementalRebirthRecipeSerializer::new);

    public static final RegistryObject<RecipeSerializer<ItemInfusionRecipe>> ITEM_INFUSION_SERIALIZER =
            SERIAlSIZERS.register("item_infusion", ItemInfusionRecipeSerializer::new);


    public static final RegistryObject<RecipeType<ElementalFusionRecipe>> ELEMENTAL_FUSION_TYPE =
            TYPES.register("elemental_fusion", () -> new RecipeType<ElementalFusionRecipe>() {
                @Override
                public String toString() {
                    return "elemental_fusion";
                }
            });
    public static final RegistryObject<RecipeType<ElementalRebirthRecipe>> ELEMENTAL_REBIRTH_TYPE =
            TYPES.register("elemental_rebirth", () -> new RecipeType<ElementalRebirthRecipe>() {
                @Override
                public String toString() {
                    return "elemental_rebirth";
                }
            });
    public static final RegistryObject<RecipeType<RuneFusionRecipe>> RUNE_FUSION_TYPE =
            TYPES.register("rune_fusion", () -> new RecipeType<RuneFusionRecipe>() {
                @Override
                public String toString() {
                    return "elemental_fusion";
                }
            });
    public static final RegistryObject<RecipeType<ItemInfusionRecipe>> ITEM_INFUSION_TYPE =
            TYPES.register("item_infusion", () -> new RecipeType<ItemInfusionRecipe>() {
                @Override
                public String toString() {
                    return "item_infusion";
                }
            });

    public static void register(IEventBus eventBus) {
        SERIAlSIZERS.register(eventBus);
        TYPES.register(eventBus);
    }
}
