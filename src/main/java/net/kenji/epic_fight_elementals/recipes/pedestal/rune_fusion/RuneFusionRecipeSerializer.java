package net.kenji.epic_fight_elementals.recipes.pedestal.rune_fusion;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class RuneFusionRecipeSerializer implements RecipeSerializer<RuneFusionRecipe> {

    @Override
    public RuneFusionRecipe fromJson(ResourceLocation id, JsonObject json) {
        int ticks = GsonHelper.getAsInt(json, "ticks");
        int maxLevel = GsonHelper.getAsInt(json, "max_level", 0);
        return new RuneFusionRecipe(id, ticks, maxLevel);
    }

    @Override
    public RuneFusionRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
        int ticks = buffer.readVarInt();
        int maxLevel = buffer.readVarInt();
        return new RuneFusionRecipe(id, ticks, maxLevel);
    }

    @Override
    public void toNetwork(FriendlyByteBuf buffer, RuneFusionRecipe recipe) {
        buffer.writeVarInt(recipe.getProcessingTicks());
        buffer.writeVarInt(recipe.getMaxLevel()); // needs a getter - see below
    }
}