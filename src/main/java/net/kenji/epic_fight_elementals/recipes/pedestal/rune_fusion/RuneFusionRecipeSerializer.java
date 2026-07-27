package net.kenji.epic_fight_elementals.recipes.pedestal.rune_fusion;

import com.google.gson.JsonObject;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.kenji.epic_fight_elementals.recipes.pedestal.ElementalFusionRecipe;
import net.kenji.epic_fight_elementals.registry.ElementalSpellRegistry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.crafting.RecipeSerializer;

import java.util.HashMap;
import java.util.Map;

public class RuneFusionRecipeSerializer implements RecipeSerializer<RuneFusionRecipe> {


    @Override
    public RuneFusionRecipe fromJson(ResourceLocation id, JsonObject json) {
        int ticks = GsonHelper.getAsInt(json, "ticks");

        Map<Integer, RuneFusionRecipe.RuneIngredient> ring = new HashMap<>();
        JsonObject ingredientsJson = GsonHelper.getAsJsonObject(json, "ingredients");
        String outputSpellName = GsonHelper.getAsString(json, "output");

        for (String key : ingredientsJson.keySet()) {
            int index = Integer.parseInt(key);
            if (index < 0 || index >= ElementalFusionRecipe.RING_SIZE) {
                throw new IllegalArgumentException("Fusion recipe ring index must be 0-7, got " + index);
            }

            ring.put(index, RuneFusionRecipe.RuneIngredient.fromJson(ingredientsJson.get(key)));
        }

        AbstractElementalSpell spell = ElementalSpellRegistry.getSpellFromRegistryName(outputSpellName);
        return new RuneFusionRecipe(id, ring, spell, ticks);
    }

    @Override
    public RuneFusionRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
        int ticks = buffer.readVarInt();
        int count = buffer.readVarInt();
        Map<Integer, RuneFusionRecipe.RuneIngredient> ring = new HashMap<>();
        for (int i = 0; i < count; i++) {
            int index = buffer.readVarInt();
            AbstractElementalSpell requiredSpell = ElementalSpellRegistry.getSpellFromRegistryName(buffer.readUtf());
            ring.put(index, new RuneFusionRecipe.RuneIngredient(requiredSpell));
        }
        AbstractElementalSpell outputSpell = ElementalSpellRegistry.getSpellFromRegistryName(buffer.readUtf());
        return new RuneFusionRecipe(id, ring, outputSpell, ticks);
    }


    @Override
    public void toNetwork(FriendlyByteBuf buffer, RuneFusionRecipe recipe) {
        buffer.writeVarInt(recipe.getProcessingTicks());
        Map<Integer, RuneFusionRecipe.RuneIngredient> ring = recipe.requiredRingIngredientsView();
        buffer.writeVarInt(ring.size());
        for (Map.Entry<Integer, RuneFusionRecipe.RuneIngredient> entry : ring.entrySet()) {
            buffer.writeVarInt(entry.getKey());
            buffer.writeUtf(entry.getValue().elementalSpell.getElementalId());
        }
        buffer.writeUtf(recipe.requiredSpellView().getElementalId());
    }
}
