package net.kenji.epic_fight_elementals.api;

import com.mojang.datafixers.util.Pair;
import net.kenji.epic_fight_elementals.api.enums.ElementTypes;
import net.kenji.epic_fight_elementals.api.enums.SpellAttackType;
import net.kenji.epic_fight_elementals.api.enums.SpellSetResult;
import net.kenji.epic_fight_elementals.capabilities.EFECapabilities;
import net.kenji.epic_fight_elementals.capabilities.IElementalCapability;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.MeleeElementalSpell;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.RangedElementalSpell;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.SkillElementalSpell;
import net.kenji.epic_fight_elementals.network.ClientSyncElementalPacket;
import net.kenji.epic_fight_elementals.registry.ElementalModifierRegistry;
import net.kenji.epic_fight_elementals.registry.ElementalSpellRegistry;
import net.minecraft.network.FriendlyByteBuf;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.*;

public class ElementalSpellHolder {
    public final IElementalCapability elementalCapability;


    public static class Holder{
        public ElementType elementType;
        private @NotNull Pair<MeleeElementalSpell, RangedElementalSpell> elementalSpellPair;
        private SkillElementalSpell skillSpell;
        public Holder(ElementType elementType, MeleeElementalSpell meleeElementalSpell, RangedElementalSpell rangedElementalSpell, SkillElementalSpell skillSpell){
            if(elementType == null){
                this.elementType = ElementTypes.NONE;
            }
            else this.elementType = elementType;

            this.elementalSpellPair = new Pair<>(meleeElementalSpell, rangedElementalSpell);
            this.skillSpell = skillSpell;
        }
        public MeleeElementalSpell getStrikeSpell(){
            return elementalSpellPair.getFirst();
        }
        public RangedElementalSpell getRangedSpell(){
            return elementalSpellPair.getSecond();
        }
        public SkillElementalSpell getSkillSpell(){
            return skillSpell;
        }

        public void setStrikeSpell(MeleeElementalSpell spell){
            RangedElementalSpell spell2 = elementalSpellPair.getSecond();
            elementalSpellPair = new Pair<>(spell, spell2);
        }
        public void setRangedSpell(RangedElementalSpell spell){
            MeleeElementalSpell spell1 = elementalSpellPair.getFirst();
            elementalSpellPair = new Pair<>(spell1, spell);
        }
        public void setSkillSpell(SkillElementalSpell spell){
            this.skillSpell = spell;
        }
        public void setElementType(ElementType type){
            elementType = type;
        }

    }
    public Map<Integer,Holder> spellHolders = new HashMap<>();



    private int currentElementalIndex = 0;

    private AbstractElementalSpellModifier elementalModifier;

    public ElementalSpellHolder(@NotNull IElementalCapability elementalCapability){
        this.elementalCapability = elementalCapability;
        spellHolders.put(0, new Holder(ElementTypes.NONE, null, null, null));
    }

    ElementalSpellHolder(@NotNull IElementalCapability elementalCapability,
                         Map<Integer,Holder> spellHolders,
                         AbstractElementalSpellModifier elementalModifier){
        this.spellHolders = spellHolders;
        this.elementalCapability = elementalCapability;
        this.elementalModifier = elementalModifier;
    }

    public Map<Integer, Holder> getElementalHolders(){
        return spellHolders;
    }

    public void addElementalEntry(int entryIndex, Holder holder) {
        if(entryIndex < 1 || (elementalModifier != null && elementalModifier.getModifierLevel() >= entryIndex))
            spellHolders.put(entryIndex, holder);
    }
    public int getCurrentElementalIndex(){
        if(currentElementalIndex < spellHolders.size()){
            return currentElementalIndex;
        }
        else{
            return spellHolders.size() - 1;
        }
    }
    public Holder getHoldFromIndex(int i){
      return spellHolders.getOrDefault(i, spellHolders.getOrDefault(0, new Holder(ElementTypes.NONE,null, null, null)));
    }
    public Holder getCurrentHolder(){
        return getHoldFromIndex(getCurrentElementalIndex());
    }

    public AbstractElementalSpell getSpellFromType(SpellAttackType type){
        AbstractElementalSpell result = null;
        switch (type){
            case MELEE -> result = getCurrentHolder().elementalSpellPair.getFirst();
            case RANGED -> result = getCurrentHolder().elementalSpellPair.getSecond();
        }
        return result;
    }

    public boolean hasSpell(AbstractElementalSpell spell){
       return spell == getCurrentHolder().elementalSpellPair.getFirst() || spell == getCurrentHolder().elementalSpellPair.getSecond();
    }

    public String getElementalSpellNameOrEmpty(AbstractElementalSpell spell){
      return spell != null ? spell.getElementalId() : "";
    }
    public int getElementIdFromIndex(int i){
        if(getHoldFromIndex(i).elementType == null)
            return ElementTypes.NONE.universalOrdinal();
        return getHoldFromIndex(i).elementType.universalOrdinal();
    }
    public int getElementId(Holder holder){
        return holder.elementType.universalOrdinal();
    }
    public boolean isElemental(){
        for(Holder holders : spellHolders.values()){
            if(holders.elementType != null && holders.elementType != ElementTypes.NONE){
                return true;
            }
        }
        return false;
    }

    public void writeToBuf(ClientSyncElementalPacket packet, FriendlyByteBuf buf){
        buf.writeInt(packet.holder().spellHolders.size());

        for(Holder holder : packet.holder().spellHolders.values()){
            var spellName1 = getElementalSpellNameOrEmpty(holder.elementalSpellPair.getFirst());
            var spellName2 = getElementalSpellNameOrEmpty(holder.elementalSpellPair.getSecond());
            var spellName3 = getElementalSpellNameOrEmpty(holder.skillSpell);

            var typeId = getElementId(holder);
            buf.writeUtf(spellName1);
            buf.writeUtf(spellName2);
            buf.writeUtf(spellName3);
            buf.writeInt(typeId);
        }


        var slot = packet.forSlot();
        var modifierId = packet.holder().elementalModifier != null ? packet.holder().elementalModifier.getIdentifier() : "";


        buf.writeItemStack(packet.stack(), false);
        buf.writeInt(slot);
        buf.writeUtf(modifierId);
    }
    public static ClientSyncElementalPacket readFromBytes(FriendlyByteBuf buf){
        var size = buf.readInt();
        Map<Integer,Holder> holders = new HashMap<>();
        for(int i = 0; i < size; i++){
            var spellName1 = buf.readUtf();
            var spellName2 = buf.readUtf();
            var spellName3 = buf.readUtf();
            var typeId = buf.readInt();
            MeleeElementalSpell meleeSpell = MeleeElementalSpell.spellFromName(spellName1);
            RangedElementalSpell rangedSpell = RangedElementalSpell.spellFromName(spellName2);
            SkillElementalSpell skillSpell = SkillElementalSpell.spellFromName(spellName3);

            ElementType type = ElementType.ENUM_MANAGER.get(typeId);
            holders.put(i, new Holder(type, meleeSpell, rangedSpell, skillSpell));
        }

        var itemStack = buf.readItem();
        var slot = buf.readInt();
        var modifierId = buf.readUtf();


        IElementalCapability elementalCap = EFECapabilities.getElementalCapability(itemStack);

        AbstractElementalSpellModifier modifier = ElementalModifierRegistry.getSpellFromRegistryName(modifierId);

        ElementalSpellHolder holder = new ElementalSpellHolder(elementalCap, holders, modifier);

        return new ClientSyncElementalPacket(holder, itemStack, slot);
    }

    public Optional<ElementType> getElementType() {
        return Optional.ofNullable(spellHolders.getOrDefault(currentElementalIndex, new Holder(ElementTypes.NONE, null, null, null)).elementType);
    }
    public Optional<ElementType> getElementTypeByIndex(int index) {
        return Optional.ofNullable(spellHolders.getOrDefault(index, new Holder(ElementTypes.NONE, null, null, null)).elementType);
    }

    public Optional<MeleeElementalSpell> getCurrentStrikeSpell() {
        return Optional.ofNullable(getCurrentHolder().elementalSpellPair.getFirst());
    }
    public Optional<MeleeElementalSpell> getStrikeSpellByIndex(int index) {
        return Optional.ofNullable(getHoldFromIndex(index).elementalSpellPair.getFirst());
    }
    public void setCurrentStrikeSpell(@Nullable MeleeElementalSpell strikeSpell) {
        this.getCurrentHolder().setStrikeSpell(strikeSpell);
    }

    public void setRangedSpell(@Nullable RangedElementalSpell rangedSpell) {
        this.getCurrentHolder().setRangedSpell(rangedSpell);
    }

    public void setElementType(ElementTypes elementType) {
        this.getCurrentHolder().setElementType(elementType);
    }

    public Optional<RangedElementalSpell> getCurrentRangedSpell() {
        return Optional.ofNullable(getCurrentHolder().elementalSpellPair.getSecond());
    }
    public Optional<RangedElementalSpell> getRangedSpellByIndex(int index) {
        return Optional.ofNullable(getHoldFromIndex(index).elementalSpellPair.getSecond());
    }
    public Optional<SkillElementalSpell> getCurrentSkillSpell() {
        return Optional.ofNullable(getCurrentHolder().skillSpell);
    }
    public Optional<SkillElementalSpell> getSkillSpellByIndex(int index) {
        return Optional.ofNullable(getHoldFromIndex(index).skillSpell);
    }
    public SpellSetResult setImbuedElemental(@Nullable AbstractElementalSpell elemental, boolean force) {
        if(elemental != null) {
            Holder holder = getHoldFromIndex(currentElementalIndex);

            if((holder.getStrikeSpell() == null && holder.getRangedSpell() == null) || (holder.elementType == null || holder.elementType == ElementTypes.NONE)){
                holder.elementType = elemental.elementalProperties.elementType;
            }

            if(elemental instanceof MeleeElementalSpell meleeElementalSpell){
                if(meleeElementalSpell.elementalProperties.elementType == holder.elementType || force) {
                    holder.setStrikeSpell(meleeElementalSpell);
                    holder.elementType = meleeElementalSpell.elementalProperties.elementType;

                    if(holder.getRangedSpell() != null && holder.getRangedSpell().elementalProperties.elementType != holder.elementType){
                        holder.setRangedSpell(null);
                    }
                    if(holder.getSkillSpell() != null && holder.getSkillSpell().elementalProperties.elementType != holder.elementType){
                        holder.setSkillSpell(null);
                    }
                    return SpellSetResult.SUCCESSFUL;
                }
                else return SpellSetResult.FAILED;
            }else if(elemental instanceof RangedElementalSpell rangedElementalSpell){
                if(rangedElementalSpell.elementalProperties.elementType == holder.elementType || force) {
                    holder.setRangedSpell(rangedElementalSpell);
                    holder.elementType = rangedElementalSpell.elementalProperties.elementType;

                    if(holder.getStrikeSpell() != null && holder.getStrikeSpell().elementalProperties.elementType != holder.elementType){
                        holder.setStrikeSpell(null);
                    }
                    if(holder.getSkillSpell() != null && holder.getSkillSpell().elementalProperties.elementType != holder.elementType){
                        holder.setSkillSpell(null);
                    }
                    return SpellSetResult.SUCCESSFUL;
                }
                else return SpellSetResult.FAILED;
            }else if(elemental instanceof SkillElementalSpell skillElementalSpell){
                if(skillElementalSpell.elementalProperties.elementType == holder.elementType || force) {
                    holder.setSkillSpell(skillElementalSpell);
                    holder.elementType = skillElementalSpell.elementalProperties.elementType;

                    if(holder.getStrikeSpell() != null && holder.getStrikeSpell().elementalProperties.elementType != holder.elementType){
                        holder.setStrikeSpell(null);
                    }
                    if(holder.getRangedSpell() != null && holder.getRangedSpell().elementalProperties.elementType != holder.elementType){
                        holder.setRangedSpell(null);
                    }
                    return SpellSetResult.SUCCESSFUL;
                }
                else return SpellSetResult.FAILED;
            }
        }
        return SpellSetResult.PASS;
    }

    public SpellSetResult setImbuedElemental(@Nullable String spellId, boolean force) {

        AbstractElementalSpell spell = ElementalSpellRegistry.getSpellFromRegistryName(spellId);

        return setImbuedElemental(spell, force);
    }

    public SpellSetResult removeElemental(SpellAttackType type){
        SpellSetResult result = SpellSetResult.PASS;
        Holder holder = getHoldFromIndex(currentElementalIndex);
        switch (type){
            case MELEE -> {
                if(holder.getStrikeSpell() != null) {
                    holder.setStrikeSpell(null);
                    result = SpellSetResult.SUCCESSFUL;
                }
            }
            case RANGED ->{
                if(holder.getRangedSpell() != null) {
                    holder.setRangedSpell(null);
                    return SpellSetResult.SUCCESSFUL;
                }
            }
        }
        return result;
    }
}
