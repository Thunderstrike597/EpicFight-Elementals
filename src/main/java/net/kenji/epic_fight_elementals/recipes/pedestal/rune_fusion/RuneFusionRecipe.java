package net.kenji.epic_fight_elementals.recipes.pedestal.rune_fusion;

import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.kenji.epic_fight_elementals.item.custom.AbstractRune;
import net.kenji.epic_fight_elementals.item.custom.ModifierRune;
import net.kenji.epic_fight_elementals.item.custom.weapon.AbstractElementalWeapon;
import net.kenji.epic_fight_elementals.recipes.pedestal.AbstractFusionRecipe;
import net.kenji.epic_fight_elementals.recipes.pedestal.PedestalContainer;
import net.kenji.epic_fight_elementals.registry.ModRecipes;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jline.utils.Log;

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

    private final ResourceLocation id;
    private final int ticks;
    private final int maxLevel; // 0 = uncapped

    public RuneFusionRecipe(ResourceLocation id, int ticks, int maxLevel) {
        this.id = id;
        this.ticks = ticks;
        this.maxLevel = maxLevel;
    }

    @Override
    public boolean matches(PedestalContainer container, Level level) {
        ItemStack mainItem = container.getItem(0);
        if (!(mainItem.getItem() instanceof AbstractElementalWeapon)) return false;

        int pairs = countValidPairs(container);
        Log.info("RuneFusionRecipe.matches: pairs=" + pairs + " agreedSpell=" + findAgreedSpell(container));
        return pairs >= 1;
    }


    public int getMaxLevel() {
        return maxLevel;
    }

    @Override
    public ItemStack assemble(PedestalContainer pContainer, RegistryAccess pRegistryAccess) {
        return null;
    }

    @Override
    public boolean canCraftInDimensions(int pWidth, int pHeight) {
        return false;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess pRegistryAccess) {
        return null;
    }

    /**
     * Finds the elemental spell the ring's AbstractRune(s) agree on - the
     * first non-null heldElemental found, in slot order. All spell-runes in
     * the ring are expected to hold the same spell; mismatched ones are
     * simply not counted (see the == check below), not treated as invalid.
     */
    public AbstractElementalSpell findAgreedSpell(PedestalContainer container) {
        for (int slot = 1; slot <= 8; slot++) {
            ItemStack stack = container.getItem(slot);
            if (stack.getItem() instanceof AbstractRune abstractRune) {
                AbstractElementalSpell spell = abstractRune.getHeldElemental(stack); // TODO: needs a public getter - see below
                if (spell != null) return spell;
            }
        }
        return null;
    }

    /**
     * Counts (spell rune, matching modifier rune) pairs. A ModifierRune is
     * valid only if its RuneModifier's declared spell class is assignable
     * from the agreed spell's actual class - e.g. a MELEE modifier rune only
     * pairs with a spell rune holding a MeleeElementalSpell.
     */
    public int countValidPairs(PedestalContainer container) {
        AbstractElementalSpell agreedSpell = findAgreedSpell(container);
        if (agreedSpell == null) return 0;

        int spellRunes = 0;
        int modifierRunes = 0;

        for (int slot = 1; slot <= 8; slot++) {
            ItemStack stack = container.getItem(slot);
            Item item = stack.getItem();

            if (item instanceof AbstractRune abstractRune) {
                AbstractElementalSpell spell = abstractRune.getHeldElemental(stack);
                if (spell == agreedSpell) { // reference equality - assumes spells are singleton registry instances
                    spellRunes++;
                }
            } else if (item instanceof ModifierRune modifierRune) {
                if (modifierRune.getModifier().getSpellClass().isInstance(agreedSpell)) {
                    modifierRunes++;
                }
            }
        }

        int pairs = Math.min(spellRunes, modifierRunes);
        return maxLevel > 0 ? Math.min(pairs, maxLevel) : pairs;
    }
    public int getProcessingTicks() { return ticks; }

    @Override
    public AbstractElementalSpell getResultSpell(PedestalContainer container) {
        return findAgreedSpell(container);
    }

    @Override
    public boolean requiresIndex(int ringIndex) {
        return true;
    }

    @Override public ResourceLocation getId() { return id; }
    @Override public RecipeSerializer<?> getSerializer() { return ModRecipes.RUNE_FUSION_SERIALIZER.get();
    }
    @Override public RecipeType<?> getType() { return ModRecipes.RUNE_FUSION_TYPE.get(); }
    // assemble/canCraftInDimensions/getResultItem stay the same placeholders as before
}
