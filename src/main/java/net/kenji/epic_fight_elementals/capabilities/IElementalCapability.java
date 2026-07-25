package net.kenji.epic_fight_elementals.capabilities;

import net.kenji.epic_fight_elementals.api.ElementalSpellHolder;
import net.kenji.epic_fight_elementals.api.enums.SpellSetResult;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.util.INBTSerializable;

import javax.annotation.Nullable;

public interface IElementalCapability extends INBTSerializable<CompoundTag> {
    ElementalSpellHolder getElementalHolder();
    SpellSetResult setImbuedElemental(ServerPlayer serverPlayer, @Nullable AbstractElementalSpell spellId, boolean force);
    SpellSetResult setImbuedElemental(ServerPlayer serverPlayer, @Nullable String spellId, boolean force);
    void setHolder(ElementalSpellHolder holder);
}