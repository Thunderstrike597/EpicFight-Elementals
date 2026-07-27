package net.kenji.epic_fight_elementals.api.enums;

import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.MeleeElementalSpell;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.RangedElementalSpell;

public enum SpellAttackType {
    MELEE(MeleeElementalSpell.class),
    RANGED(RangedElementalSpell.class);

    final Class<? extends AbstractElementalSpell> belongedClass;
    SpellAttackType(Class<? extends AbstractElementalSpell> belongedClass){
        this.belongedClass = belongedClass;
    }

    public static SpellAttackType getEnumByClass(Class<? extends AbstractElementalSpell> belongedClass){
        for(SpellAttackType type : SpellAttackType.values()){
            if(type.belongedClass == belongedClass){
                return type;
            }
        }
        return null;
    }
}
