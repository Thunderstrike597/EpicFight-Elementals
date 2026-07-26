package net.kenji.epic_fight_elementals.capabilities;

import net.kenji.epic_fight_elementals.api.ElementalSpellHolder;
import net.kenji.epic_fight_elementals.api.enums.SpellSetResult;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.INBTSerializable;

import javax.annotation.Nullable;

public interface IElementalCapability extends INBTSerializable<CompoundTag> {
    ElementalSpellHolder getElementalHolder();
    SpellSetResult setImbuedElemental(ItemStack stack, @Nullable AbstractElementalSpell spellId, boolean force);
    SpellSetResult setImbuedElemental(ItemStack stack, @Nullable String spellId, boolean force);
    void setHolder(ElementalSpellHolder holder);
}