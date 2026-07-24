package net.kenji.epic_fight_elementals.capabilities;

import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.MeleeElementalSpell;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.util.INBTSerializable;

import javax.annotation.Nullable;
import java.util.Optional;

public interface IElementalCapability extends INBTSerializable<CompoundTag> {
    Optional<AbstractElementalSpell> getImbuedElemental();
    Optional<AbstractElementalSpell> getImbuedRangedElemental();

    void setImbuedElemental(@Nullable AbstractElementalSpell spellId);
    void setImbuedElemental(@Nullable String spellId);
    boolean hasImbuedSpell();
    void clearImbuedSpell();
}