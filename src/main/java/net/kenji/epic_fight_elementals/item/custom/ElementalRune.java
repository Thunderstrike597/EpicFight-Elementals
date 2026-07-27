package net.kenji.epic_fight_elementals.item.custom;

import net.kenji.epic_fight_elementals.api.ITranslatableItem;
import net.kenji.epic_fight_elementals.capabilities.ElementalCapabilityProvider;
import net.kenji.epic_fight_elementals.registry.ElementalSpellRegistry;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ICapabilityProvider;

import javax.annotation.Nullable;

public class ElementalRune extends Item implements ITranslatableItem {
    private final String displayName;
    public ElementalRune(String displayName, Properties pProperties) {
        super(pProperties);
        this.displayName = displayName;
    }
    protected AbstractElementalSpell heldElemental;

    public AbstractElementalSpell getHeldElemental(){
        return heldElemental;
    }

    public void setHeldElemental(AbstractElementalSpell spell){
        if(heldElemental == null)
            heldElemental = spell;
    }
    public void setHeldElemental(String spellId){
        if(heldElemental == null) {
            AbstractElementalSpell spell = ElementalSpellRegistry.getSpellFromRegistryName(spellId);
            if(spell != null)
                heldElemental = spell;
        }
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
