package net.kenji.epic_fight_elementals.api;

import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

@SuppressWarnings("unchecked")
    public class ElementalProperties {
    public final RegistryObject<AbstractSpell> weaponSpell;

    public final String elementalName;
    public final int spellLevel;
    public final double castCooldownS;


    public ElementalProperties(Builder b) {
        weaponSpell = b.weaponSpell;
        elementalName = b.elementalName;
        spellLevel = b.spellLevel;
        castCooldownS = b.castCooldownS;
    }


    public static Builder of(@NotNull String elementalName, @NotNull RegistryObject<AbstractSpell> weaponSpell) {
        return new Builder(elementalName, weaponSpell);
    }


    public static class Builder {
        protected final RegistryObject<AbstractSpell>weaponSpell;
        protected final String elementalName;
        protected int spellLevel = 1;
        protected double castCooldownS = 0;

        Builder(String elementalName, RegistryObject<AbstractSpell> weaponSpell) {
            this.weaponSpell = weaponSpell;
            this.elementalName = elementalName;
        }

        public Builder spellLevel(int v) {
            spellLevel = v;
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
