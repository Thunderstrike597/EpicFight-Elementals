package net.kenji.epic_fight_elementals.api;

import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.kenji.epic_fight_elementals.api.enums.ElementTypes;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

@SuppressWarnings("unchecked")
    public class ElementalProperties {

    public final RegistryObject<AbstractSpell> weaponSpell;
    public final ElementTypes elementTypes;
    public final String elementalName;
    public final int spellLevel;
    public final double castCooldownS;
    public final double castDuration;


    public ElementalProperties(Builder b) {
        weaponSpell = b.weaponSpell;
        elementalName = b.elementalName;
        spellLevel = b.spellLevel;
        castCooldownS = b.castCooldownS;
        elementTypes = b.elementTypes;
        castDuration = b.castDuration;
    }


    public static Builder of(@NotNull String elementalName, @NotNull RegistryObject<AbstractSpell> weaponSpell, ElementTypes elementTypes) {
        return new Builder(elementalName, weaponSpell, elementTypes);
    }


    public static class Builder {
        protected final RegistryObject<AbstractSpell>weaponSpell;
        protected final String elementalName;
        protected final ElementTypes elementTypes;
        protected int spellLevel = 1;
        protected double castCooldownS = 0;
        protected double castDuration = 0;

        Builder(String elementalName, RegistryObject<AbstractSpell> weaponSpell, ElementTypes elementTypes) {
            this.weaponSpell = weaponSpell;
            this.elementalName = elementalName;
            this.elementTypes = elementTypes;
        }

        public Builder spellLevel(int v) {
            spellLevel = v;
            return this;
        }
        public Builder castDuration(double v) {
            castDuration = v;
            return this;
        }
        public Builder castCooldown(double v) {
            castCooldownS = v;
            return this;
        }

        public ElementalProperties build() {
            return new ElementalProperties(this);
        }
    }

}
