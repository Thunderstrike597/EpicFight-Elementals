package net.kenji.epic_fight_elementals.api.enums;

import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.MeleeElementalSpell;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.RangedElementalSpell;

public enum RuneModifier {
    MELEE(MeleeElementalSpell.class),
    RANGED(RangedElementalSpell.class);

    final Class<? extends AbstractElementalSpell> spellClass;

    RuneModifier(Class<? extends AbstractElementalSpell> spellClass){
        this.spellClass = spellClass;
    }


    public Class<? extends AbstractElementalSpell> getSpellClass() {
        return spellClass;
    }
}
