package net.kenji.epic_fight_elementals.recipes.pedestal;

import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.kenji.epic_fight_elementals.item.custom.ElementalRune;
import net.kenji.epic_fight_elementals.item.custom.weapon.AbstractElementalWeapon;
import net.kenji.epic_fight_elementals.registry.ModItems;
import net.kenji.epic_fight_elementals.registry.ModRecipes;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.Collections;
import java.util.Map;

/**
 * A fusion recipe. Only the ring indices present in {@code requiredRingIngredients}
 * are checked - any other surrounding pedestal can hold anything (or nothing)
 * and it won't affect matching. Slot 0 in the backing {@link PedestalContainer}
 * is always the main pedestal's item, and must be an {@link AbstractElementalWeapon}.
 *
 * Datapack JSON shape:
 * <pre>
 * {
 *   "type": "epic_fight_elementals:fusion",
 *   "ticks": 100,
 *   "ingredients": {
 *     "0": { "item": "minecraft:diamond" },
 *     "5": { "item": "minecraft:blaze_powder" }
 *   }
 * }
 * </pre>
 * (keys are ring indices 0-7, matching roman numerals I-VIII clockwise from north)
 */
public class FusionRecipe implements Recipe<PedestalContainer> {

    public static final int RING_SIZE = 8;

    private final ResourceLocation id;
    private final Map<Integer, Ingredient> requiredRingIngredients;
    private final AbstractElementalSpell output;
    private final boolean isRune;
    private final int processingTicks;

    public FusionRecipe(ResourceLocation id, Map<Integer, Ingredient> requiredRingIngredients, AbstractElementalSpell output, boolean isRune,int processingTicks) {
        this.id = id;
        this.requiredRingIngredients = requiredRingIngredients;
        this.output = output;
        this.isRune = isRune;
        this.processingTicks = processingTicks;
    }

    public boolean requiresIndex(int ringIndex) {
        return requiredRingIngredients.containsKey(ringIndex);
    }

    public Map<Integer, Ingredient> requiredRingIngredientsView() {
        return Collections.unmodifiableMap(requiredRingIngredients);
    }
    public AbstractElementalSpell requiredSpellView() {
        return output;
    }

    public boolean isRune() {
        return isRune;
    }

    public int getProcessingTicks() {
        return processingTicks;
    }

    @Override
    public boolean matches(PedestalContainer container, Level level) {
        ItemStack mainItem = container.getItem(0);
        if(!isRune) {
            if (!(mainItem.getItem() instanceof AbstractElementalWeapon)) {
                return false;
            }
        }
        else {
            if(!(mainItem.getItem() instanceof ElementalRune)){
                return false;
            }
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
    public ItemStack assemble(PedestalContainer container, RegistryAccess registryAccess) {
        // Fusion doesn't go through the normal "craft an output" pipeline -
        // the result is applied directly to the weapon already sitting in
        // the main pedestal. See FusionPedestalBlockEntity#onFusionComplete.
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return ModItems.ELEMENTAL_TACHI.get().getDefaultInstance();
    }
    public AbstractElementalSpell getResultSpell(){
        return this.output;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.FUSION_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.FUSION_TYPE.get();
    }
}
