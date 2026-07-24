package net.kenji.epic_fight_elementals.capabilities;

import net.kenji.epic_fight_elementals.gameasset.spells.ElementalSpellRegistry;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.MeleeElementalSpell;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.RangedElementalSpell;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

public class ElementalCapability implements IElementalCapability {

    @Nullable
    private AbstractElementalSpell imbuedElemental;
    @Nullable
    private AbstractElementalSpell imbuedRangedElemental;

    @Override
    public Optional<AbstractElementalSpell> getImbuedElemental() {
        return Optional.ofNullable(imbuedElemental);
    }

    @Override
    public Optional<AbstractElementalSpell> getImbuedRangedElemental() {
        return Optional.ofNullable(imbuedRangedElemental);
    }

    @Override
    public void setImbuedElemental(@Nullable AbstractElementalSpell elemental) {
        if(elemental != null) {
            if(elemental instanceof MeleeElementalSpell){
                imbuedElemental = elemental;
            }else if(elemental instanceof RangedElementalSpell){
                imbuedRangedElemental = elemental;
            }
        }
    }

    @Override
    public void setImbuedElemental(@Nullable String spellId) {

        AtomicReference<AbstractElementalSpell> spell = new AtomicReference<>();
        ElementalSpellRegistry.REGISTRY.get().getValues().forEach(s ->{
            if(s.getElementalName().equals(spellId)){
                spell.set(s);
            }
        });
        if(spell.get() != null) {
            if(spell.get() instanceof MeleeElementalSpell){
                imbuedElemental = spell.get();
            }else if(spell.get() instanceof RangedElementalSpell){
                imbuedRangedElemental = spell.get();
            }
        }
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
        if(imbuedRangedElemental != null){
            ResourceLocation keyRanged = ElementalSpellRegistry.REGISTRY.get().getKey(imbuedRangedElemental);

            if(keyRanged != null){
                tag.putString("ImbuedElementalRanged", keyRanged.toString());
            }
        }
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        if (tag.contains("ImbuedElemental")) {
            ResourceLocation key = ResourceLocation.tryParse(tag.getString("ImbuedElemental"));
            ResourceLocation keyRanged = ResourceLocation.tryParse(tag.getString("ImbuedElementalRanged"));

            this.imbuedElemental = key != null
                    ? ElementalSpellRegistry.REGISTRY.get().getValue(key)
                    : null;
            this.imbuedRangedElemental = key != null
                    ? ElementalSpellRegistry.REGISTRY.get().getValue(keyRanged)
                    : null;
        } else {
            this.imbuedElemental = null;
        }
    }
}
