package net.kenji.epic_fight_elementals.capabilities;

import net.kenji.epic_fight_elementals.gameasset.spells.ElementalSpellRegistry;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.ElementalSpell;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.util.Optional;

public class ElementalCapability implements IElementalCapability {

    @Nullable
    private ElementalSpell imbuedElemental;

    @Override
    public Optional<ElementalSpell> getImbuedElemental() {
        return Optional.ofNullable(imbuedElemental);
    }

    @Override
    public void setImbuedElemental(@Nullable ElementalSpell elemental) {
        this.imbuedElemental = elemental;
    }

    @Override
    public void setImbuedElemental(@Nullable String spellId) {
        ResourceLocation spellLocation = ElementalSpellRegistry.REGISTRY.get().getKey(imbuedElemental);
        ElementalSpell elemental = ElementalSpellRegistry.REGISTRY.get().getValue(spellLocation);
        if(elemental != null)
            this.imbuedElemental = elemental;
    }

    @Override
    public boolean hasImbuedSpell() {
        return imbuedElemental != null;
    }

    @Override
    public void clearImbuedSpell() {
        this.imbuedElemental = null;
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        if (imbuedElemental != null) {
            ResourceLocation key = ElementalSpellRegistry.REGISTRY.get().getKey(imbuedElemental);
            if (key != null) {
                tag.putString("ImbuedElemental", key.toString());
            }
        }
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        if (tag.contains("ImbuedElemental")) {
            ResourceLocation key = ResourceLocation.tryParse(tag.getString("ImbuedElemental"));
            this.imbuedElemental = key != null
                    ? ElementalSpellRegistry.REGISTRY.get().getValue(key)
                    : null;
        } else {
            this.imbuedElemental = null;
        }
    }
}
