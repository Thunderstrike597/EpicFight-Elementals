package net.kenji.epic_fight_elementals.recipes.pedestal.elemental_rebirth;

import net.kenji.epic_fight_elementals.api.enums.ElementTypes;
import net.kenji.epic_fight_elementals.api.enums.SpellAttackType;
import net.kenji.epic_fight_elementals.blocks.entity.FusionPedestalBlockEntity;
import net.kenji.epic_fight_elementals.capabilities.EFECapabilities;
import net.kenji.epic_fight_elementals.capabilities.IElementalCapability;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.MeleeElementalSpell;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.RangedElementalSpell;
import net.kenji.epic_fight_elementals.item.custom.ElementalRune;
import net.kenji.epic_fight_elementals.item.custom.RebirthRune;
import net.kenji.epic_fight_elementals.item.custom.weapon.AbstractElementalWeapon;
import net.kenji.epic_fight_elementals.recipes.pedestal.AbstractFusionRecipe;
import net.kenji.epic_fight_elementals.recipes.pedestal.PedestalContainer;
import net.kenji.epic_fight_elementals.registry.ModItems;
import net.kenji.epic_fight_elementals.registry.ModRecipes;
import net.minecraft.Util;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.Optional;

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
public class ElementalRebirthRecipe extends AbstractFusionRecipe {


    private final int maxLevel; // 0 = uncapped

    public ElementalRebirthRecipe(ResourceLocation id, int ticks, int maxLevel) {
        super(id, ticks);
        this.maxLevel = maxLevel;
    }

    @Override
    public boolean matches(PedestalContainer container, Level level) {
        ItemStack mainItem = container.getItem(0);
        if (!(mainItem.getItem() instanceof SwordItem)) return false;


        return isRebirthValid(container);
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
                AbstractElementalSpell spell = abstractRune.getHeldElemental(stack);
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
    public boolean isRebirthValid(PedestalContainer container) {
        ItemStack mainItem = container.getItem(0);
        IElementalCapability elementalCapability = EFECapabilities.getElementalCapability(mainItem);
        if (elementalCapability == null) return false;

        Optional<MeleeElementalSpell> strikeSpell = elementalCapability.getElementalHolder().getCurrentStrikeSpell();
        Optional<RangedElementalSpell> rangedSpell = elementalCapability.getElementalHolder().getCurrentRangedSpell();

        if(container.getMainEntity() == null) return false;
        if(container.getMainEntity().getRingPedestals()[0] == null)return false;

        int maxMeleeLevel = -1;
        int maxRangedLevel = -1;
        if (strikeSpell.isPresent()) {
            maxMeleeLevel = strikeSpell.get().getSpellLevel();
        }
        if (rangedSpell.isPresent()) {
            maxRangedLevel = rangedSpell.get().getSpellLevel();
        }
        int maxOverallLevel = Math.max(maxMeleeLevel, maxRangedLevel);
        if(maxOverallLevel < 0){
            return false;
        }

        int rebirthCount = 0;

        for (int slot = 1; slot <= 8; slot++) {
            if(container.getItem(slot).getItem() instanceof RebirthRune){
                rebirthCount++;
            }
        }

        if(rebirthCount == maxOverallLevel)
            return true;
        return false;
    }

    @Override
    public void onCompleteFusion(ItemStack weapon, FusionPedestalBlockEntity entity) {
        PedestalContainer snapshot = new PedestalContainer(entity, weapon, entity.scanRing());

        boolean isValid = this.isRebirthValid(snapshot);
        if(!isValid)return;


       IElementalCapability cap = EFECapabilities.getElementalCapability(weapon);
       if (cap == null) return;
       entity.cacheElementalHolder(cap.getElementalHolder());
       cap.removeAllImbuedElementals(weapon);
       cap.getElementalHolder().setElementType(ElementTypes.NONE);
    }

    @Override
    public void postFusionCompletion(PedestalContainer container) {
        super.postFusionCompletion(container);
        ItemStack elementalRuneStack = new ItemStack(ModItems.ELEMENTAL_RUNE.get());
        if(container.getMainEntity().getLevel() == null)return;
        IElementalCapability elementalCapability = EFECapabilities.getElementalCapability(elementalRuneStack);
        if (elementalCapability == null)return;
        SpellAttackType randomType = Util.getRandom(SpellAttackType.values(), container.getMainEntity().getLevel().getRandom());
        AbstractElementalSpell spell = container.getMainEntity().getCachedHolder().getSpellFromType(randomType);
        elementalCapability.setImbuedElemental(elementalRuneStack, spell, true);

        double chance = Math.random();
        if(chance > 0.45)return;

        if(container.getMainEntity().getRingPedestals()[0] != null)
            container.getMainEntity().getRingPedestals()[0].setHeldItem(elementalRuneStack);

    }


    @Override
    public AbstractElementalSpell getResultSpell(PedestalContainer container) {
        return findAgreedSpell(container);
    }

    @Override
    public boolean requiresIndex(int ringIndex) {
        return true;
    }

    @Override public RecipeSerializer<?> getSerializer() { return ModRecipes.ELEMENTAL_REBIRTH_SERIALIZER.get();}
    @Override public RecipeType<?> getType() { return ModRecipes.ELEMENTAL_REBIRTH_TYPE.get(); }
}
