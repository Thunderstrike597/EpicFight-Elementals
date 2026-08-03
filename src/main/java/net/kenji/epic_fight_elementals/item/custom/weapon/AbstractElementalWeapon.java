package net.kenji.epic_fight_elementals.item.custom.weapon;

import net.kenji.epic_fight_elementals.api.ITranslatableItem;
import net.kenji.epic_fight_elementals.capabilities.EFECapabilities;
import net.kenji.epic_fight_elementals.capabilities.ElementalCapabilityProvider;
import net.kenji.epic_fight_elementals.capabilities.IElementalCapability;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import yesman.epicfight.world.item.WeaponItem;

import javax.annotation.Nullable;


public class AbstractElementalWeapon extends WeaponItem implements ITranslatableItem {
    protected boolean wasSelected = false;
    private final String displayName;

    public AbstractElementalWeapon(String displayName, Tier tier, Properties builder) {
        super(tier, 2, 0, builder);
        this.displayName = displayName;
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return new ElementalCapabilityProvider();
    }



    @Override
    public void inventoryTick(ItemStack pStack, Level pLevel, Entity pEntity, int pSlotId, boolean pIsSelected) {
        super.inventoryTick(pStack, pLevel, pEntity, pSlotId, pIsSelected);
        if(pStack.getItem() != this) return;

        if(!wasSelected && pIsSelected){
            onWeaponChanged(pStack);
            wasSelected = true;
        }else if(!pIsSelected){
            wasSelected = false;
        }
        if(!pIsSelected)
            pStack.getOrCreateTag().putString("inSheath", "inSheath");
        else  pStack.getOrCreateTag().remove("inSheath");
    }

    public void onWeaponChanged(ItemStack stack){
        if(stack.getItem() != this) return;
        IElementalCapability elementalCapability = EFECapabilities.getElementalCapability(stack);
        if(elementalCapability == null)return;
        elementalCapability.updateElementalToAll(stack);
    }



    @Override
    public String getItemTranslationValue() {
        return this.displayName;
    }

    @Override
    public String getTooltipTranslationValue() {
        return "";
    }
}
