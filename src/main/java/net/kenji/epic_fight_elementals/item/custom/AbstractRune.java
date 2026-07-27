package net.kenji.epic_fight_elementals.item.custom;

import net.kenji.epic_fight_elementals.api.ITranslatableItem;
import net.kenji.epic_fight_elementals.api.enums.SpellAttackType;
import net.kenji.epic_fight_elementals.capabilities.EFECapabilities;
import net.kenji.epic_fight_elementals.capabilities.ElementalCapabilityProvider;
import net.kenji.epic_fight_elementals.capabilities.IElementalCapability;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ICapabilityProvider;

import javax.annotation.Nullable;

public class AbstractRune extends Item implements ITranslatableItem {
    private final String displayName;
    public AbstractRune(String displayName, Properties pProperties) {
        super(pProperties);
        this.displayName = displayName;
    }
    protected SpellAttackType elementAttackType;

    public AbstractElementalSpell getHeldElemental(ItemStack stack){
        if(stack.getItem() != this) return null;
        IElementalCapability elementalCapability = EFECapabilities.getElementalCapability(stack);
        if(elementalCapability == null)return null;
        if(this.elementAttackType == null){
            if(elementalCapability.getElementalHolder().getStrikeSpell().isPresent())
               this.elementAttackType = SpellAttackType.getEnumByClass(elementalCapability.getElementalHolder().getStrikeSpell().get().getClass());
            else if(elementalCapability.getElementalHolder().getRangedSpell().isPresent())
                this.elementAttackType = SpellAttackType.getEnumByClass(elementalCapability.getElementalHolder().getRangedSpell().get().getClass());
            if(this.elementAttackType == null)
                return null;
        }
        if(elementalCapability.getImbuedElemental(stack, elementAttackType).isPresent())
            return elementalCapability.getImbuedElemental(stack, elementAttackType).get();
        return null;
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return new ElementalCapabilityProvider();
    }


    @Override
    public String getItemTranslationValue() {
        return displayName;
    }

    @Override
    public String getTooltipTranslationValue() {
        return "";
    }
}
