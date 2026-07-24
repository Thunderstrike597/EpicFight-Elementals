package net.kenji.epic_fight_elementals.gameasset.spells.custom;

import net.kenji.epic_fight_elementals.api.ElementalProperties;

public class ElementalSpell {

    public final ElementalProperties elementalProperties;

    public ElementalSpell(ElementalProperties elementalProperties){
        this.elementalProperties = elementalProperties;
    }

    public String getElementalName(){
        return elementalProperties.elementalName;
    }
}
