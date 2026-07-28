package net.kenji.epic_fight_elementals.recipes.pedestal.rune_fusion;

import net.kenji.epic_fight_elementals.blocks.entity.FusionPedestalBlockEntity;
import net.kenji.epic_fight_elementals.capabilities.EFECapabilities;
import net.kenji.epic_fight_elementals.capabilities.IElementalCapability;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.kenji.epic_fight_elementals.item.custom.ElementalRune;
import net.kenji.epic_fight_elementals.item.custom.ModifierRune;
import net.kenji.epic_fight_elementals.item.custom.weapon.AbstractElementalWeapon;
import net.kenji.epic_fight_elementals.recipes.pedestal.AbstractFusionRecipe;
import net.kenji.epic_fight_elementals.recipes.pedestal.PedestalContainer;
import net.kenji.epic_fight_elementals.registry.ModItems;
import net.kenji.epic_fight_elementals.registry.ModRecipes;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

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
public class ElementalFusionRecipe extends AbstractFusionRecipe {


    private final int maxLevel; // 0 = uncapped

    public ElementalFusionRecipe(ResourceLocation id, int ticks, int maxLevel) {
        super(id, ticks);
        this.maxLevel = maxLevel;
    }

    @Override
    public boolean matches(PedestalContainer container, Level level) {
        ItemStack mainItem = container.getItem(0);
        if (!(mainItem.getItem() instanceof AbstractElementalWeapon)) return false;

        int pairs = countValidPairs(container);
        return pairs >= 1;
    }


    public int getMaxLevel() {
        return maxLevel;
    }


    @Override
    public boolean canCraftInDimensions(int pWidth, int pHeight) {
        return false;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess pRegistryAccess) {
        return ModItems.ELEMENTAL_TACHI.get().getDefaultInstance();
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
            if (stack.getItem() instanceof ElementalRune abstractRune) {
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

            if (item instanceof ElementalRune elemental) {
                AbstractElementalSpell spell = elemental.getHeldElemental(stack);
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

    @Override
    public void onCompleteFusion(ItemStack weapon, FusionPedestalBlockEntity entity) {
        PedestalContainer snapshot = new PedestalContainer(weapon, entity.scanRing());

        int level = this.countValidPairs(snapshot);
        AbstractElementalSpell spell = this.findAgreedSpell(snapshot);
        if (spell == null || level <= 0) return;

        IElementalCapability cap = EFECapabilities.getElementalCapability(weapon);
        if (cap == null) return;
        cap.setImbuedElemental(weapon, spell, /* level */ false); // TODO: does setImbuedElemental take a level/tier param, or just true/false?
    }

    @Override
    public AbstractElementalSpell getResultSpell(PedestalContainer container) {
        return findAgreedSpell(container);
    }

    @Override
    public boolean requiresIndex(int ringIndex) {
        return true;
    }

    @Override public RecipeSerializer<?> getSerializer() { return ModRecipes.ELEMENTAL_FUSION_SERIALIZER.get();}
    @Override public RecipeType<?> getType() { return ModRecipes.ELEMENTAL_FUSION_TYPE.get(); }
}
