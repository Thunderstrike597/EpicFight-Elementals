package net.kenji.epic_fight_elementals.gameasset.spells.custom;

import net.kenji.epic_fight_elementals.api.ElementalProperties;

public abstract class AbstractElementalSpell {
    public final ElementalProperties elementalProperties;

    AbstractElementalSpell(ElementalProperties properties){
        elementalProperties = properties;
    }

    public String getElementalName(){
        return elementalProperties.elementalName;
    }

}
