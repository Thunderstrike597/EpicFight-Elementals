package net.kenji.epic_fight_elementals.recipes.pedestal.rune_fusion;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class ElementalFusionRecipeSerializer implements RecipeSerializer<ElementalFusionRecipe> {

    @Override
    public ElementalFusionRecipe fromJson(ResourceLocation id, JsonObject json) {
        int ticks = GsonHelper.getAsInt(json, "ticks");
        int maxLevel = GsonHelper.getAsInt(json, "max_level", 0);
        return new ElementalFusionRecipe(id, ticks, maxLevel);
    }

    @Override
    public ElementalFusionRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
        int ticks = buffer.readVarInt();
        int maxLevel = buffer.readVarInt();
        return new ElementalFusionRecipe(id, ticks, maxLevel);
    }

    @Override
    public void toNetwork(FriendlyByteBuf buffer, ElementalFusionRecipe recipe) {
        buffer.writeVarInt(recipe.getProcessingTicks());
        buffer.writeVarInt(recipe.getMaxLevel()); // needs a getter - see below
    }
}