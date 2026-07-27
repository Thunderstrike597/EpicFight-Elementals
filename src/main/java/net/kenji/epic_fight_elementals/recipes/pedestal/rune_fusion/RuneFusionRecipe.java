package net.kenji.epic_fight_elementals.recipes.pedestal.rune_fusion;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.kenji.epic_fight_elementals.capabilities.EFECapabilities;
import net.kenji.epic_fight_elementals.capabilities.IElementalCapability;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.kenji.epic_fight_elementals.item.custom.ElementalRune;
import net.kenji.epic_fight_elementals.item.custom.weapon.AbstractElementalWeapon;
import net.kenji.epic_fight_elementals.recipes.pedestal.AbstractFusionRecipe;
import net.kenji.epic_fight_elementals.recipes.pedestal.PedestalContainer;
import net.kenji.epic_fight_elementals.registry.ElementalSpellRegistry;
import net.kenji.epic_fight_elementals.registry.ModItems;
import net.kenji.epic_fight_elementals.registry.ModRecipes;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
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

    public static class RuneIngredient {
        public final AbstractElementalSpell elementalSpell;

        protected RuneIngredient(AbstractElementalSpell spell) {

            this.elementalSpell = spell;
        }

        boolean test(ItemStack stack){
            if (!(stack.getItem() instanceof ElementalRune)) return false;

            IElementalCapability elementalCapability = EFECapabilities.getElementalCapability(stack);
            if (elementalCapability == null) return false;

            return elementalCapability.getElementalHolder().hasSpell(elementalSpell);
        }
        public static RuneFusionRecipe.RuneIngredient fromJson(@Nullable JsonElement pJson) {

            JsonObject jsonObject = pJson.getAsJsonObject();
            String id = GsonHelper.getAsString(jsonObject, "elementalId");
            AbstractElementalSpell spell = ElementalSpellRegistry.getSpellFromRegistryName(id);
            return new RuneIngredient(spell);
        }
    }


    private final ResourceLocation id;
    private final Map<Integer, RuneIngredient> requiredRingIngredients;
    private final AbstractElementalSpell output;
    private final int processingTicks;


    public RuneFusionRecipe(ResourceLocation id, Map<Integer, RuneIngredient> requiredRingIngredients, AbstractElementalSpell output, int processingTicks) {
        this.id = id;
        this.requiredRingIngredients = requiredRingIngredients;
        this.output = output;
        this.processingTicks = processingTicks;
    }

    public boolean requiresIndex(int ringIndex) {
        return requiredRingIngredients.containsKey(ringIndex);
    }

    public Map<Integer, RuneIngredient> requiredRingIngredientsView() {
        return Collections.unmodifiableMap(requiredRingIngredients);
    }
    public AbstractElementalSpell requiredSpellView() {
        return output;
    }

    public int getProcessingTicks() {
        return processingTicks;
    }

    @Override
    public boolean matches(PedestalContainer container, Level level) {
        ItemStack mainItem = container.getItem(0);



        for (Map.Entry<Integer, RuneIngredient> entry : requiredRingIngredients.entrySet()) {
            int ringIndex = entry.getKey();
            RuneIngredient required = entry.getValue();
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
        // the main rune_fusion. See FusionPedestalBlockEntity#onFusionComplete.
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
    @Override
    public AbstractElementalSpell getResultSpell(){
        return this.output;
    }

    @Override
    public ResourceLocation getId() {
        return id;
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
