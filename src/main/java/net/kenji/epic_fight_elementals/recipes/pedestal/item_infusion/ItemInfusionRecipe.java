package net.kenji.epic_fight_elementals.recipes.pedestal.item_infusion;

import net.kenji.epic_fight_elementals.blocks.entity.FusionPedestalBlockEntity;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.kenji.epic_fight_elementals.item.custom.weapon.AbstractElementalWeapon;
import net.kenji.epic_fight_elementals.recipes.pedestal.AbstractFusionRecipe;
import net.kenji.epic_fight_elementals.recipes.pedestal.PedestalContainer;
import net.kenji.epic_fight_elementals.registry.ModRecipes;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.Collections;
import java.util.Map;

/**
 * A element_fusion recipe. Only the ring indices present in {@code requiredRingIngredients}
 * are checked - any other surrounding rune_fusion can hold anything (or nothing)
 * and it won't affect matching. Slot 0 in the backing {@link PedestalContainer}
 * is always the main rune_fusion's item, and must be an {@link AbstractElementalWeapon}.
 *
 * Datapack JSON shape:
 * <pre>
 * {
 *   "type": "epic_fight_elementals:element_fusion",
 *   "ticks": 100,
 *   "ingredients": {
 *     "0": { "item": "minecraft:diamond" },
 *     "5": { "item": "minecraft:blaze_powder" }
 *   }
 * }
 * </pre>
 * (keys are ring indices 0-7, matching roman numerals I-VIII clockwise from north)
 */
public class ItemInfusionRecipe extends AbstractFusionRecipe {

    public static final int RING_SIZE = 8;
    private final ItemStack inputItem;
    private final Map<Integer, Ingredient> requiredRingIngredients;
    private final ItemStack output;


    public ItemInfusionRecipe(ResourceLocation id, ItemStack mainItem, Map<Integer, Ingredient> requiredRingIngredients, ItemStack output, int processingTicks) {
        super(id, processingTicks);
        this.inputItem = mainItem;
        this.requiredRingIngredients = requiredRingIngredients;
        this.output = output;
    }


    @Override
    public boolean requiresIndex(int ringIndex) {
        return requiredRingIngredients.containsKey(ringIndex);
    }

    public Map<Integer, Ingredient> requiredRingIngredientsView() {
        return Collections.unmodifiableMap(requiredRingIngredients);
    }
    public AbstractElementalSpell requiredSpellView() {
        return null;
    }
    public ItemStack outputStackView() {
        return output;
    }
    public ItemStack inputStackView() {
        return inputItem;
    }
    @Override
    public boolean matches(PedestalContainer container, Level level) {
        ItemStack mainItem = container.getItem(0);
        if((mainItem != inputItem && inputItem.getItem() != Items.AIR) || (!mainItem.isEmpty() && inputItem.getItem() == Items.AIR)) {
            return false;
        }

        for (Map.Entry<Integer, Ingredient> entry : requiredRingIngredients.entrySet()) {
            int ringIndex = entry.getKey();
            Ingredient required = entry.getValue();
            ItemStack presentStack = container.getItem(ringIndex + 1); // +1: slot 0 is the main item
            if (!required.test(presentStack)) {
                return false;
            }
        }
        return true;
    }


    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return output.copy();
    }

    @Override
    public void onCompleteFusion(ItemStack stack, FusionPedestalBlockEntity entity) {
        ItemStack resultStack = this.getResultItem(entity.getLevel().registryAccess());
        if(resultStack.isEmpty()){
            return;
        }
        entity.setHeldItem(resultStack);
    }

    @Override
    public AbstractElementalSpell getResultSpell(PedestalContainer container) {
        return null;
    }
    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.ITEM_INFUSION_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.ITEM_INFUSION_TYPE.get();
    }
}
