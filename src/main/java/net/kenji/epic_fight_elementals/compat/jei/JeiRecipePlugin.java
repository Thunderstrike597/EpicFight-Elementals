package net.kenji.epic_fight_elementals.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.recipes.pedestal.elemental_fusion.RuneFusionRecipe;
import net.kenji.epic_fight_elementals.registry.ModRecipes;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeManager;
import org.jline.utils.Log;

import java.util.List;

@JeiPlugin
public class JeiRecipePlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return new ResourceLocation(EpicFightElementals.MODID, "jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new FusionCategory(registration.getJeiHelpers().getGuiHelper()));
    }


    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        RecipeManager recipeManager = Minecraft.getInstance().level.getRecipeManager();

        List<RuneFusionRecipe> fusionRecipes = recipeManager.getAllRecipesFor(ModRecipes.RUNE_FUSION_TYPE.get());
        registration.addRecipes(FusionCategory.FUSION_TYPE, fusionRecipes);
        Log.info("registering recipes: " + recipeManager.getRecipeIds());
    }
}
