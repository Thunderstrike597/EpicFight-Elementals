package net.kenji.epic_fight_elementals.registry;

import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.recipes.ElementFusionRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIAlIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, EpicFightElementals.MODID);

    public static final RegistryObject<RecipeSerializer<ElementFusionRecipe>> ELEMENT_FUSION_SERIALIZER =
            SERIAlIZERS.register("element_fusion", () -> ElementFusionRecipe.Serializer.INSTANCE);


    public static void register(IEventBus eventBus) {
        SERIAlIZERS.register(eventBus);
    }
}
