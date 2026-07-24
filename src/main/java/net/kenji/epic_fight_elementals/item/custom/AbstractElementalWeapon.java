package net.kenji.epic_fight_elementals.item.custom;

import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.magic.SpellSelectionManager;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import net.kenji.epic_fight_elementals.api.ElementalProperties;
import net.kenji.epic_fight_elementals.capabilities.EFECapabilities;
import net.kenji.epic_fight_elementals.capabilities.IElementalCapability;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.ElementalSpell;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import yesman.epicfight.world.item.WeaponItem;

import java.util.HashMap;
import java.util.Map;


public class AbstractElementalWeapon extends WeaponItem {
    public ElementalSpell elementalSpell;

    public Map<ItemStack, Integer> cooldownMap = new HashMap<>();


    public ElementalProperties getElementalProperties(){
        return elementalSpell != null ? elementalSpell.elementalProperties : null;
    }

    public void imbueElementOnItem(ItemStack stack, ElementalSpell elementalId){
        if(stack.getItem() != this)return;
        IElementalCapability elemental = EFECapabilities.getElementalCapability(stack);
        if(elemental != null){
           elemental.setImbuedElemental(elementalId);
        }
    }

    public void imbueElementOnItem(ItemStack stack, String elementalId){
        if(stack.getItem() != this)return;
        IElementalCapability elemental = EFECapabilities.getElementalCapability(stack);
        if(elemental != null){
            elemental.setImbuedElemental(elementalId);
        }
    }


    public int getFullCooldown(ElementalProperties elementalProperties){
        if(elementalProperties == null)return 0;
       return (int)elementalProperties.castCooldownS * 20;
    }

    public AbstractElementalWeapon(Tier tier, Properties builder) {
        super(tier, 2, 0, builder);
    }

    public int getSpellCooldown(ItemStack itemStack){
        return cooldownMap.getOrDefault(itemStack, 0);
    }
    public void setSpellCooldown(ItemStack stack, int value){
        cooldownMap.put(stack, value);
    }

    public void tickCastCooldown(Player player){
        if(getElementalProperties() == null)return;
        ItemStack stack = player.getMainHandItem();
        if(!(stack.getItem() == this))return;
        int currentCooldown = cooldownMap.getOrDefault(stack, 0);

        if(currentCooldown > 0){
            currentCooldown--;
            cooldownMap.put(stack, currentCooldown);
        }
    }


    public void castAttackSpellInstantly(ServerPlayer player){
        if(getElementalProperties() == null)return;
        if(getSpellCooldown(player.getMainHandItem()) > 0) return;
        var spell = this.elementalSpell.elementalProperties.weaponSpell;
        int spellLevel = this.elementalSpell.elementalProperties.spellLevel;
        var magicData = MagicData.getPlayerMagicData(player);
        magicData.initiateCast(spell.get(), spellLevel, 0, CastSource.SWORD, SpellSelectionManager.MAINHAND);
        if(getFullCooldown(getElementalProperties()) > 0){
            setSpellCooldown(player.getMainHandItem(), getFullCooldown(getElementalProperties()));
        }
    }

}
