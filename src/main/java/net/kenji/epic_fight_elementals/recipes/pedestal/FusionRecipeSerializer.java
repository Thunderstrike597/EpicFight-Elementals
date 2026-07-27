package net.kenji.epic_fight_elementals.recipes.pedestal;

import com.google.gson.JsonObject;
import net.kenji.epic_fight_elementals.registry.ElementalSpellRegistry;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;

import java.util.HashMap;
import java.util.Map;

public class FusionRecipeSerializer implements RecipeSerializer<FusionRecipe> {

    @Override
    public FusionRecipe fromJson(ResourceLocation id, JsonObject json) {
        int ticks = GsonHelper.getAsInt(json, "ticks");

        Map<Integer, Ingredient> ring = new HashMap<>();
        JsonObject ingredientsJson = GsonHelper.getAsJsonObject(json, "ingredients");
        String outputSpellName = GsonHelper.getAsString(json, "output");
        boolean isRune = GsonHelper.getAsBoolean(json, "is_rune");

        for (String key : ingredientsJson.keySet()) {
            int index = Integer.parseInt(key);
            if (index < 0 || index >= FusionRecipe.RING_SIZE) {
                throw new IllegalArgumentException("Fusion recipe ring index must be 0-7, got " + index);
            }
            ring.put(index, Ingredient.fromJson(ingredientsJson.get(key)));
        }

        AbstractElementalSpell spell = ElementalSpellRegistry.getSpellFromRegistryName(outputSpellName);
        return new FusionRecipe(id, ring, spell, isRune, ticks);
    }

    @Override
    public FusionRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
        int ticks = buffer.readVarInt();
        int count = buffer.readVarInt();
        Map<Integer, Ingredient> ring = new HashMap<>();
        for (int i = 0; i < count; i++) {
            int index = buffer.readVarInt();
            ring.put(index, Ingredient.fromNetwork(buffer));
        }
        AbstractElementalSpell spell = ElementalSpellRegistry.getSpellFromRegistryName(buffer.readUtf());
        boolean isRune = buffer.readBoolean();
        return new FusionRecipe(id, ring, spell, isRune, ticks);
    }

    @Override
    public void toNetwork(FriendlyByteBuf buffer, FusionRecipe recipe) {
        buffer.writeVarInt(recipe.getProcessingTicks());
        Map<Integer, Ingredient> ring = recipe.requiredRingIngredientsView();
        AbstractElementalSpell spell = recipe.requiredSpellView();
        buffer.writeVarInt(ring.size());
        for (Map.Entry<Integer, Ingredient> entry : ring.entrySet()) {
            buffer.writeVarInt(entry.getKey());
            entry.getValue().toNetwork(buffer);
        }
        buffer.writeUtf(spell.getElementalId());
        buffer.writeBoolean(recipe.isRune());
    }
}
