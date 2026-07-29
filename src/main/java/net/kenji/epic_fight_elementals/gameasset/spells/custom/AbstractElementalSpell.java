package net.kenji.epic_fight_elementals.gameasset.spells.custom;

import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.magic.SpellSelectionManager;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import net.kenji.epic_fight_elementals.api.ElementalProperties;
import net.kenji.epic_fight_elementals.api.ITranslatableProperty;
import net.kenji.epic_fight_elementals.capabilities.EFECapabilities;
import net.kenji.epic_fight_elementals.capabilities.IElementalCapability;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

public abstract class AbstractElementalSpell implements ITranslatableProperty {
    public final ElementalProperties elementalProperties;
    public Map<ItemStack, Integer> cooldownMap = new HashMap<>();
    public Map<ItemStack, Integer> castDurationMap = new HashMap<>();
    public int currentCastDuration = 0;
    private int spellLevel = 1;

    AbstractElementalSpell(ElementalProperties properties){
        elementalProperties = properties;
    }

    public int getSpellLevel() {
        return spellLevel;
    }

    public void setSpellLevel(int spellLevel) {
        this.spellLevel = spellLevel;
    }

    public String getElementalId(){
        return elementalProperties.elementalName;
    }

    public Component getElementalDisplayName(){
        return Component.translatable("" + getElementalId());
    }

    @Override
    public String getTranslationKeyPre() {
        return "efe.elementals.";
    }

    @Override
    public String getTranslationKeyPost() {
        return elementalProperties.elementalName;
    }

    @Override
    public String getTranslationKey() {
        return "efe.elementals." + elementalProperties.elementalName;
    }
    @Override
    public String getTranslationValue() {
        return elementalProperties.elementalDisplayName;
    }
    public ElementalProperties getElementalProperties() {
        return elementalProperties;
    }

    public int getFullCooldown(ElementalProperties elementalProperties){
        if(elementalProperties == null)return 0;
        return (int)elementalProperties.castCooldownS * 20;
    }

    public Component getFormattedTooltipInfo(){
        int color = this.elementalProperties.elementType.getTooltipColor();

        return Component.translatable(this.getTranslationKey()).withStyle(Style.EMPTY.withColor(color));
    }


    public int getSpellCooldown(ItemStack itemStack){
        return cooldownMap.getOrDefault(itemStack, 0);
    }
    public void setSpellCooldown(ItemStack stack, int value){
        cooldownMap.put(stack, value);
    }

    public void tick(ServerPlayer player, ItemStack stack){
        this.tickCastCooldown(player);
        this.tickCastDuration(player, stack);
    }

    public void tickCastCooldown(Player player){
        ItemStack stack = player.getMainHandItem();
        IElementalCapability elementalCapability = EFECapabilities.getElementalCapability(stack);

        if(elementalCapability == null || !elementalCapability.isItemValid(stack))return;

        int currentCooldown = cooldownMap.getOrDefault(stack, 0);



        if(currentCooldown > 0){
            currentCooldown--;
            cooldownMap.put(stack, currentCooldown);
        }
    }
    public void castSpell(Player player, ItemStack stack){
        var magicData = MagicData.getPlayerMagicData(player);
        magicData.initiateCast(elementalProperties.weaponSpell.get(), this.spellLevel, 0, CastSource.SWORD, SpellSelectionManager.MAINHAND);
        if (getFullCooldown(this.elementalProperties) > 0) {
            setSpellCooldown(player.getMainHandItem(), getFullCooldown(this.elementalProperties));
        }
        if(elementalProperties.castDuration > 0){
            startCast(stack);
        }

    }



    public void startCast(ItemStack stack) {
        castDurationMap.put(stack, (int) (elementalProperties.castDuration * 20));
    }

    public void tickCastDuration(Player player, ItemStack stack) {
        Integer remaining = castDurationMap.get(stack);
        if (remaining == null || remaining <= 0) return;

        var magicData = MagicData.getPlayerMagicData(player);
        magicData.initiateCast(elementalProperties.weaponSpell.get(), this.spellLevel, 0, CastSource.SWORD, SpellSelectionManager.MAINHAND);

        if (getFullCooldown(this.elementalProperties) > 0) {
            setSpellCooldown(stack, getFullCooldown(this.elementalProperties));
        }

        remaining--;
        if (remaining <= 0) {
            castDurationMap.remove(stack);
        } else {
            castDurationMap.put(stack, remaining);
        }
    }
}
