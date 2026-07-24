package net.kenji.epic_fight_elementals.capabilities;

import net.kenji.epic_fight_elementals.gameasset.spells.custom.ElementalSpell;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.util.INBTSerializable;

import javax.annotation.Nullable;
import java.util.Optional;

public interface IElementalCapability extends INBTSerializable<CompoundTag> {
    Optional<ElementalSpell> getImbuedElemental();
    void setImbuedElemental(@Nullable ElementalSpell spellId);
    void setImbuedElemental(@Nullable String spellId);

    boolean hasImbuedSpell();
    void clearImbuedSpell();
}