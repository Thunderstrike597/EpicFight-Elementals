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
        String inputId = GsonHelper.getAsString(json, "input");
        ItemStack inputItem;
        if (inputId.equals("minecraft:air") || inputId.equals("minecraft:empty")) {
            inputItem = ItemStack.EMPTY;
        } else {
            ResourceLocation itemId = new ResourceLocation(inputId);
            Item item = ForgeRegistries.ITEMS.getValue(itemId);
            if (item == null) {
                throw new IllegalArgumentException("Unknown item for item_infusion input: " + inputId);
            }
            inputItem = new ItemStack(item);
        }
        JsonObject ingredientsJson = GsonHelper.getAsJsonObject(json, "ingredients");
        String outputItemName = GsonHelper.getAsString(json, "output");

        for (String key : ingredientsJson.keySet()) {
            int index = Integer.parseInt(key);
            if (index < 0 || index >= RuneFusionRecipe.RING_SIZE) {
                throw new IllegalArgumentException("Fusion recipe ring index must be 0-7, got " + index);
            }
            ring.put(index, Ingredient.fromJson(ingredientsJson.get(key)));
        }

        Item outputItem = ForgeRegistries.ITEMS.getValue(ResourceLocation.parse(outputItemName));
        ItemStack outputStack = ItemStack.EMPTY;
        if(outputItem != null)
            outputStack = new ItemStack(outputItem);

        return new ItemInfusionRecipe(id, inputItem, ring, outputStack, ticks);
    }

    @Override
    public ItemInfusionRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
        int ticks = buffer.readVarInt();
        int count = buffer.readVarInt();
        Map<Integer, Ingredient> ring = new HashMap<>();
        ItemStack inputStack = buffer.readItem();
        for (int i = 0; i < count; i++) {
            int index = buffer.readVarInt();
            ring.put(index, Ingredient.fromNetwork(buffer));
        }
        ItemStack outputStack = buffer.readItem();


        return new ItemInfusionRecipe(id, inputStack, ring, outputStack, ticks);
    }

    @Override
    public void toNetwork(FriendlyByteBuf buffer, ItemInfusionRecipe recipe) {
        buffer.writeVarInt(recipe.getProcessingTicks());
        Map<Integer, Ingredient> ring = recipe.requiredRingIngredientsView();
        ItemStack stack = recipe.outputStackView();
        buffer.writeVarInt(ring.size());
        buffer.writeItemStack(recipe.inputStackView(), false);
        for (Map.Entry<Integer, Ingredient> entry : ring.entrySet()) {
            buffer.writeVarInt(entry.getKey());
            entry.getValue().toNetwork(buffer);
        }
        buffer.writeItemStack(stack, false);
    }
}
