package net.kenji.epic_fight_elementals.recipes.pedestal;

import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.minecraft.world.item.crafting.Recipe;

public abstract class AbstractFusionRecipe implements Recipe<PedestalContainer> {

    public abstract int getProcessingTicks();



    public abstract AbstractElementalSpell getResultSpell(PedestalContainer container);
    public abstract boolean requiresIndex(int ringIndex);
}
