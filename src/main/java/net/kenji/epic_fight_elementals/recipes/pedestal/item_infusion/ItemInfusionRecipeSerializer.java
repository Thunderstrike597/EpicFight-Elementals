package net.kenji.epic_fight_elementals.recipes.pedestal.item_infusion;

import com.google.gson.JsonObject;
import net.kenji.epic_fight_elementals.recipes.pedestal.elemental_fusion.RuneFusionRecipe;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.Map;

public class ItemInfusionRecipeSerializer implements RecipeSerializer<ItemInfusionRecipe> {



    @Override
    public ItemInfusionRecipe fromJson(ResourceLocation id, JsonObject json) {
        int ticks = GsonHelper.getAsInt(json, "ticks");

        Map<Integer, Ingredient> ring = new HashMap<>();
        JsonObject ingredientsJson = GsonHelper.getAsJsonObject(json, "ingredients");
        String outputItemName = GsonHelper.getAsString(json, "output");

        for (String key : ingredientsJson.keySet()) {
            int index = Integer.parseInt(key);
            if (index < 0 || index >= RuneFusionRecipe.RING_SIZE) {
                throw new IllegalArgumentException("Fusion recipe ring index must be 0-7, got " + index);
            }
            ring.put(index, Ingredient.fromJson(ingredientsJson.get(key)));
        }

        Item item = ForgeRegistries.ITEMS.getValue(ResourceLocation.parse(outputItemName));
        ItemStack stack = ItemStack.EMPTY;

        if(item != null)
            stack = new ItemStack(item);

        return new ItemInfusionRecipe(id, ring, stack, ticks);
    }

    @Override
    public ItemInfusionRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
        int ticks = buffer.readVarInt();
        int count = buffer.readVarInt();
        Map<Integer, Ingredient> ring = new HashMap<>();
        for (int i = 0; i < count; i++) {
            int index = buffer.readVarInt();
            ring.put(index, Ingredient.fromNetwork(buffer));
        }
        ItemStack stack = buffer.readItem();


        return new ItemInfusionRecipe(id, ring, stack, ticks);
    }

    @Override
    public void toNetwork(FriendlyByteBuf buffer, ItemInfusionRecipe recipe) {
        buffer.writeVarInt(recipe.getProcessingTicks());
        Map<Integer, Ingredient> ring = recipe.requiredRingIngredientsView();
        ItemStack stack = recipe.outputStackView();
        buffer.writeVarInt(ring.size());
        for (Map.Entry<Integer, Ingredient> entry : ring.entrySet()) {
            buffer.writeVarInt(entry.getKey());
            entry.getValue().toNetwork(buffer);
        }
        buffer.writeItemStack(stack, false);
    }
}
