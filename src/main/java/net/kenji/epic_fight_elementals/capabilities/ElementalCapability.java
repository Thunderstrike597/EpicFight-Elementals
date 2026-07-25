package net.kenji.epic_fight_elementals.capabilities;

import net.kenji.epic_fight_elementals.api.enums.ElementTypes;
import net.kenji.epic_fight_elementals.api.ElementalSpellHolder;
import net.kenji.epic_fight_elementals.api.enums.SpellSetResult;
import net.kenji.epic_fight_elementals.gameasset.spells.ElementalSpellRegistry;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.MeleeElementalSpell;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.RangedElementalSpell;
import net.kenji.epic_fight_elementals.item.custom.AbstractElementalWeapon;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public class ElementalCapability implements IElementalCapability {

    private ElementalSpellHolder holder = new ElementalSpellHolder();

    @Override
    public ElementalSpellHolder getElementalHolder() {
        return holder;
    }

    @Override
    public SpellSetResult setImbuedElemental(ServerPlayer serverPlayer,  @Nullable AbstractElementalSpell elemental, boolean force) {
        ItemStack stack = serverPlayer.getMainHandItem();
        SpellSetResult result = holder.setImbuedElemental(elemental, force);

        if(stack.getItem() instanceof AbstractElementalWeapon weapon){
            weapon.updateElemental(serverPlayer, holder);
        }
        return result;
    }

    @Override
    public SpellSetResult setImbuedElemental(ServerPlayer serverPlayer, @Nullable String spellId, boolean force) {
        ItemStack stack = serverPlayer.getMainHandItem();
        SpellSetResult result = holder.setImbuedElemental(spellId, force);

        if(stack.getItem() instanceof AbstractElementalWeapon weapon){
            weapon.updateElemental(serverPlayer, holder);
        }
        return result;    }

    @Override
    public void setHolder(ElementalSpellHolder holder) {
        this.holder = holder;
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        if(holder.elementType != null){
            tag.putString("ElementType", holder.elementType.toString());
        }
        if (holder.getStrikeSpell().isPresent()) {
            ResourceLocation key = ElementalSpellRegistry.REGISTRY.get().getKey(holder.getStrikeSpell().get());

            if (key != null) {
                tag.putString("ImbuedElemental", key.toString());
            }

        }
        if(holder.getRangedSpell().isPresent()){
            ResourceLocation keyRanged = ElementalSpellRegistry.REGISTRY.get().getKey(holder.getRangedSpell().get());

            if(keyRanged != null){
                tag.putString("ImbuedElementalRanged", keyRanged.toString());
            }
        }
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        if (tag.contains("ElementType")) {
            String element = tag.getString("ElementType");
            if(!element.isEmpty()) {
                try {
                    this.holder.elementType = ElementTypes.valueOf(element);
                } catch (IllegalArgumentException e) {
                    this.holder.elementType = null;
                }
            }
        }
        if (tag.contains("ImbuedElemental")) {
            ResourceLocation key = ResourceLocation.tryParse(tag.getString("ImbuedElemental"));


           AbstractElementalSpell abstractElementalSpell = key != null
                    ? ElementalSpellRegistry.REGISTRY.get().getValue(key)
                    : null;
            if(abstractElementalSpell instanceof MeleeElementalSpell meleeElementalSpell)
                this.holder.setStrikeSpell(meleeElementalSpell);

        } else {
            this.holder.setStrikeSpell(null);
        }
        if(tag.contains("ImbuedElementalRanged")){
            ResourceLocation keyRanged = ResourceLocation.tryParse(tag.getString("ImbuedElementalRanged"));
            AbstractElementalSpell abstractRangedElementalSpell = keyRanged != null
                    ? ElementalSpellRegistry.REGISTRY.get().getValue(keyRanged)
                    : null;
            if(abstractRangedElementalSpell instanceof RangedElementalSpell meleeElementalSpell)
                this.holder.setRangedSpell(meleeElementalSpell);
        }
    }
}
