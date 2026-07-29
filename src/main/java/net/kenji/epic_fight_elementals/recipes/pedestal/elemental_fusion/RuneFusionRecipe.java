package net.kenji.epic_fight_elementals.recipes.pedestal.elemental_fusion;

import net.kenji.epic_fight_elementals.blocks.entity.FusionPedestalBlockEntity;
import net.kenji.epic_fight_elementals.capabilities.EFECapabilities;
import net.kenji.epic_fight_elementals.capabilities.IElementalCapability;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.kenji.epic_fight_elementals.item.custom.BlankRune;
import net.kenji.epic_fight_elementals.item.custom.weapon.AbstractElementalWeapon;
import net.kenji.epic_fight_elementals.recipes.pedestal.AbstractFusionRecipe;
import net.kenji.epic_fight_elementals.recipes.pedestal.PedestalContainer;
import net.kenji.epic_fight_elementals.registry.ModItems;
import net.kenji.epic_fight_elementals.registry.ModRecipes;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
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
public class RuneFusionRecipe extends AbstractFusionRecipe {

    public static final int RING_SIZE = 8;

    private final Map<Integer, Ingredient> requiredRingIngredients;
    private final AbstractElementalSpell output;


    public RuneFusionRecipe(ResourceLocation id, Map<Integer, Ingredient> requiredRingIngredients, AbstractElementalSpell output, int processingTicks) {
        super(id, processingTicks);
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
        return output;
    }

    @Override
    public boolean matches(PedestalContainer container, Level level) {
        ItemStack mainItem = container.getItem(0);
        if(!(mainItem.getItem() instanceof BlankRune))return false;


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

        return ModItems.ELEMENTAL_RUNE.get().getDefaultInstance();
    }

    @Override
    public void onCompleteFusion(ItemStack stack, FusionPedestalBlockEntity entity) {
        PedestalContainer snapshot = new PedestalContainer(entity, stack, entity.scanRing());
        ItemStack newItem = new ItemStack(ModItems.ELEMENTAL_RUNE.get());
        entity.setHeldItem(newItem);
        AbstractElementalSpell spell = this.getResultSpell(snapshot);
        if(spell == null){
            return;
        }
        IElementalCapability elementalCapability = EFECapabilities.getElementalCapability(newItem);
        if(elementalCapability == null)return;

        elementalCapability.setImbuedElemental(newItem, spell, false);
    }

    @Override
    public AbstractElementalSpell getResultSpell(PedestalContainer container) {
        return this.output;
    }
    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.RUNE_FUSION_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.RUNE_FUSION_TYPE.get();
    }
}
