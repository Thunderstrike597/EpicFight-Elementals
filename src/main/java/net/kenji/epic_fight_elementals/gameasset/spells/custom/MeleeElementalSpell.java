package net.kenji.epic_fight_elementals.gameasset.spells.custom;

import net.kenji.epic_fight_elementals.api.ElementalProperties;
import net.kenji.epic_fight_elementals.gameasset.spells.ElementalSpellRegistry;

import java.util.concurrent.atomic.AtomicReference;

public class MeleeElementalSpell extends AbstractElementalSpell {
    public MeleeElementalSpell(ElementalProperties elementalProperties){
        super(elementalProperties);
    }

    public static MeleeElementalSpell spellFromName(String name){
        if(name != null) {
            AtomicReference<MeleeElementalSpell> spell = new AtomicReference<>();
            ElementalSpellRegistry.REGISTRY.get().getValues().forEach((e) ->{
                if(e.getElementalName().equals(name)){
                    if(e instanceof MeleeElementalSpell s){
                        spell.set(s);
                    }
                }
            });

            return spell.get();
        }
        return null;
    }
}
