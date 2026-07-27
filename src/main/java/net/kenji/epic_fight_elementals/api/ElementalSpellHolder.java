package net.kenji.epic_fight_elementals.api;

import net.kenji.epic_fight_elementals.api.enums.ElementTypes;
import net.kenji.epic_fight_elementals.api.enums.SpellSetResult;
import net.kenji.epic_fight_elementals.registry.ElementalSpellRegistry;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.MeleeElementalSpell;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.RangedElementalSpell;
import net.kenji.epic_fight_elementals.network.ClientSyncElementalPacket;
import net.minecraft.network.FriendlyByteBuf;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

public class ElementalSpellHolder {
    public ElementType elementType = ElementTypes.NONE;

    private @Nullable MeleeElementalSpell strikeSpell;
    private @Nullable RangedElementalSpell rangedSpell;

    public ElementalSpellHolder(){ }

    ElementalSpellHolder(MeleeElementalSpell strikeSpell,
                         RangedElementalSpell rangedSpell,
                         ElementType elementType){
        this.strikeSpell = strikeSpell;
        this.rangedSpell = rangedSpell;
        this.elementType = elementType;
    }

    public boolean hasSpell(AbstractElementalSpell spell){
       return spell == strikeSpell || spell == rangedSpell;
    }

    public String getElementalSpellNameOrEmpty(AbstractElementalSpell spell){
      return spell != null ? spell.getElementalId() : "";
    }
    public int getElementId(){
        if(elementType == null)return ElementTypes.NONE.universalOrdinal();
        return elementType.universalOrdinal();
    }
    public boolean isElemental(){
        return elementType != null && elementType != ElementTypes.NONE;
    }

    public void writeToBuf(ClientSyncElementalPacket packet, FriendlyByteBuf buf){
        var spellName1 = getElementalSpellNameOrEmpty(strikeSpell);
        var spellName2 = getElementalSpellNameOrEmpty(rangedSpell);
        var typeId = getElementId();
        buf.writeUtf(spellName1);
        buf.writeUtf(spellName2);
        buf.writeInt(typeId);
        buf.writeItemStack(packet.stack(), false);
    }
    public static ClientSyncElementalPacket readFromBytes(FriendlyByteBuf buf){
        var spellName1 = buf.readUtf();
        var spellName2 = buf.readUtf();
        var typeId = buf.readInt();
        var itemStack = buf.readItem();

        MeleeElementalSpell meleeSpell = MeleeElementalSpell.spellFromName(spellName1);
        RangedElementalSpell rangedSpell = RangedElementalSpell.spellFromName(spellName2);

        ElementType type = ElementTypes.ENUM_MANAGER.get(typeId);

        ElementalSpellHolder holder = new ElementalSpellHolder(meleeSpell, rangedSpell, type);

        return new ClientSyncElementalPacket(holder, itemStack);
    }

    public Optional<ElementType> getElementType() {
        return Optional.ofNullable(elementType);
    }

    public Optional<MeleeElementalSpell> getStrikeSpell() {
        return Optional.ofNullable(strikeSpell);
    }

    public void setStrikeSpell(@Nullable MeleeElementalSpell strikeSpell) {
        this.strikeSpell = strikeSpell;
    }

    public void setRangedSpell(@Nullable RangedElementalSpell rangedSpell) {
        this.rangedSpell = rangedSpell;
    }

    public void setElementType(ElementTypes elementTypes) {
        this.elementType = elementTypes;
    }

    public Optional<RangedElementalSpell> getRangedSpell() {
        return Optional.ofNullable(rangedSpell);
    }

    public SpellSetResult setImbuedElemental(@Nullable AbstractElementalSpell elemental, boolean force) {
        if(elemental != null) {
            if((strikeSpell == null && rangedSpell == null) || (elementType == null || elementType == ElementTypes.NONE)){
                this.elementType = elemental.elementalProperties.elementType;;
            }

            if(elemental instanceof MeleeElementalSpell meleeElementalSpell){
                if(meleeElementalSpell.elementalProperties.elementType == elementType || force) {
                    strikeSpell = meleeElementalSpell;
                    elementType = meleeElementalSpell.elementalProperties.elementType;

                    if(rangedSpell != null && rangedSpell.elementalProperties.elementType != elementType){
                        rangedSpell = null;
                    }
                    return SpellSetResult.SUCCESSFUL;
                }
                else return SpellSetResult.FAILED;
            }else if(elemental instanceof RangedElementalSpell rangedElementalSpell){
                if(rangedElementalSpell.elementalProperties.elementType == elementType || force) {
                    rangedSpell = rangedElementalSpell;
                    elementType = rangedElementalSpell.elementalProperties.elementType;

                    if(strikeSpell != null && strikeSpell.elementalProperties.elementType != elementType){
                        strikeSpell = null;
                    }
                    return SpellSetResult.SUCCESSFUL;
                }
                else return SpellSetResult.FAILED;
            }
        }
        return SpellSetResult.PASS;
    }

    public SpellSetResult setImbuedElemental(@Nullable String spellId, boolean force) {

        AtomicReference<AbstractElementalSpell> spell = new AtomicReference<>();
        ElementalSpellRegistry.REGISTRY.get().getValues().forEach(s ->{
            if(s.getElementalId().equals(spellId)){
                spell.set(s);
            }
        });

        if(spell.get() != null) {
            if((this.strikeSpell == null && this.rangedSpell == null) || elementType == null){
                this.elementType = spell.get().elementalProperties.elementType;;
            }

            if(spell.get() instanceof MeleeElementalSpell meleeElementalSpell){
                if(meleeElementalSpell.elementalProperties.elementType == elementType || force) {
                    this.strikeSpell = meleeElementalSpell;
                    elementType = meleeElementalSpell.elementalProperties.elementType;

                    if(rangedSpell != null && rangedSpell.elementalProperties.elementType != elementType){
                        rangedSpell = null;
                    }
                    return SpellSetResult.SUCCESSFUL;
                }
                else return SpellSetResult.FAILED;
            }else if(spell.get() instanceof RangedElementalSpell rangedElementalSpell){
                if(rangedElementalSpell.elementalProperties.elementType == elementType || force) {
                    rangedSpell = rangedElementalSpell;
                    elementType = rangedElementalSpell.elementalProperties.elementType;

                    if(this.strikeSpell != null && this.strikeSpell.elementalProperties.elementType != elementType){
                        this.strikeSpell = null;
                    }
                    return SpellSetResult.SUCCESSFUL;
                }
                else return SpellSetResult.FAILED;
            }
        }
        return SpellSetResult.PASS;
    }
}
