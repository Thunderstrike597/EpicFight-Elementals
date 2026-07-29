package net.kenji.epic_fight_elementals.capabilities;

import net.kenji.epic_fight_elementals.api.ElementalActionManager;
import net.kenji.epic_fight_elementals.api.ElementalProperties;
import net.kenji.epic_fight_elementals.api.ElementalSpellHolder;
import net.kenji.epic_fight_elementals.api.enums.SpellAttackType;
import net.kenji.epic_fight_elementals.api.enums.SpellSetResult;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import javax.annotation.Nullable;
import java.util.Optional;

public interface IElementalCapability extends INBTSerializable<CompoundTag> {
    ElementalSpellHolder getElementalHolder();
    ElementalActionManager getElementalActionManager();
    SpellSetResult setImbuedElemental(ItemStack stack, @Nullable AbstractElementalSpell spellId, boolean force);
    SpellSetResult setImbuedElemental(ItemStack stack, @Nullable AbstractElementalSpell spellId, boolean force, ServerPlayer serverPlayer);

    SpellSetResult setImbuedElemental(ItemStack stack, @Nullable String spellId, boolean force);
    SpellSetResult removeImbuedElemental(ItemStack stack, SpellAttackType type);
    SpellSetResult removeAllImbuedElementals(ItemStack stack);

    Optional<? extends AbstractElementalSpell> getImbuedElemental(ItemStack stack, SpellAttackType type);
    ElementalProperties getElementalProperties(ItemStack stack, SpellAttackType type);
    void addElementalTooltips(ItemTooltipEvent event);
    public void tickCapability(ServerPlayer player);
    void updateElementalToAll(ItemStack stack);
    void updateElementalToPlayer(ItemStack stack, ServerPlayer serverPlayer);
    AbstractElementalSpell getLastUsedSpell();
    void setLastUsedSpell(AbstractElementalSpell spell);
    void setHolder(ElementalSpellHolder holder);
    public boolean isItemValid(ItemStack stack);
    boolean isWeaponElemental();
}