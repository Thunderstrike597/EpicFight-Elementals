package net.kenji.epic_fight_elementals.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.recipes.pedestal.elemental_fusion.RuneFusionRecipe;
import net.kenji.epic_fight_elementals.recipes.pedestal.item_infusion.ItemInfusionRecipe;
import net.kenji.epic_fight_elementals.recipes.pedestal.rune_fusion.ElementalFusionRecipe;
import net.kenji.epic_fight_elementals.registry.ModRecipes;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeManager;

import java.util.List;

@JeiPlugin
public class JeiRecipePlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return new ResourceLocation(EpicFightElementals.MODID, "jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new RuneFusionCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new ElementalFusionCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new ItemInfusionCategory(registration.getJeiHelpers().getGuiHelper()));
    }


    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        RecipeManager recipeManager = Minecraft.getInstance().level.getRecipeManager();

        List<RuneFusionRecipe> fusionRecipes = recipeManager.getAllRecipesFor(ModRecipes.RUNE_FUSION_TYPE.get());
        registration.addRecipes(RuneFusionCategory.FUSION_TYPE, fusionRecipes);
        List<ElementalFusionRecipe> elementalFusion = recipeManager.getAllRecipesFor(ModRecipes.ELEMENTAL_FUSION_TYPE.get());
        registration.addRecipes(ElementalFusionCategory.FUSION_TYPE, elementalFusion);
        List<ItemInfusionRecipe> itemInfusionRecipes = recipeManager.getAllRecipesFor(ModRecipes.ITEM_INFUSION_TYPE.get());
        registration.addRecipes(ItemInfusionCategory.FUSION_TYPE, itemInfusionRecipes);

    }
}
