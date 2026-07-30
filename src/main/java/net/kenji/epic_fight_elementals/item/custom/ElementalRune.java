package net.kenji.epic_fight_elementals.item.custom;

import net.kenji.epic_fight_elementals.api.enums.SpellAttackType;
import net.kenji.epic_fight_elementals.capabilities.EFECapabilities;
import net.kenji.epic_fight_elementals.capabilities.ElementalCapabilityProvider;
import net.kenji.epic_fight_elementals.capabilities.IElementalCapability;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ICapabilityProvider;

import javax.annotation.Nullable;

public class ElementalRune extends AbstractRune {

    public ElementalRune(String displayName, Properties pProperties) {
        super(displayName, pProperties);
    }

    public AbstractElementalSpell getHeldElemental(ItemStack stack){
        if(stack.getItem() != this) return null;
        IElementalCapability elementalCapability = EFECapabilities.getElementalCapability(stack);
        if(elementalCapability == null) return null;

        SpellAttackType attackType = null;
        if(elementalCapability.getElementalHolder().getCurrentStrikeSpell().isPresent()){
            attackType = SpellAttackType.getEnumByClass(
                    elementalCapability.getElementalHolder().getCurrentStrikeSpell().get().getClass());
        } else if(elementalCapability.getElementalHolder().getCurrentRangedSpell().isPresent()){
            attackType = SpellAttackType.getEnumByClass(
                    elementalCapability.getElementalHolder().getCurrentRangedSpell().get().getClass());
        }
        if(attackType == null) return null;

        return elementalCapability.getImbuedElemental(stack, attackType).orElse(null);
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return new ElementalCapabilityProvider();
    }
}
