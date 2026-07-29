package net.kenji.epic_fight_elementals.capabilities;

import net.kenji.epic_fight_elementals.api.ElementType;
import net.kenji.epic_fight_elementals.api.ElementalActionManager;
import net.kenji.epic_fight_elementals.api.ElementalProperties;
import net.kenji.epic_fight_elementals.api.ElementalSpellHolder;
import net.kenji.epic_fight_elementals.api.enums.ElementTypes;
import net.kenji.epic_fight_elementals.api.enums.SpellAttackType;
import net.kenji.epic_fight_elementals.api.enums.SpellSetResult;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.MeleeElementalSpell;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.RangedElementalSpell;
import net.kenji.epic_fight_elementals.item.custom.BlankRune;
import net.kenji.epic_fight_elementals.network.ClientSyncElementalPacket;
import net.kenji.epic_fight_elementals.network.EFEPacketHandler;
import net.kenji.epic_fight_elementals.registry.ElementalSpellRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;

public class ElementalCapability implements IElementalCapability {
    private ElementalSpellHolder holder = new ElementalSpellHolder(this);
    private ElementalActionManager actionManager = new ElementalActionManager(this);
    private AbstractElementalSpell lastUsedSpell;
    @Override
    public ElementalSpellHolder getElementalHolder() {
        return holder;
    }

    @Override
    public ElementalActionManager getElementalActionManager() {
        return actionManager;
    }

    @Override
    public SpellSetResult setImbuedElemental(ItemStack stack, @Nullable AbstractElementalSpell elemental, boolean force) {
        SpellSetResult result = holder.setImbuedElemental(elemental, force);

        if(isItemValid(stack)){
            this.updateElementalToAll(stack);
        }
        return result;
    }

    @Override
    public SpellSetResult setImbuedElemental(ItemStack stack, @org.jetbrains.annotations.Nullable AbstractElementalSpell elemental, boolean force, ServerPlayer serverPlayer) {
        SpellSetResult result = holder.setImbuedElemental(elemental, force);
        if(isItemValid(stack)){
            this.updateElementalToPlayer(stack, serverPlayer);
        }
        return result;
    }

    @Override
    public boolean isItemValid(ItemStack stack){
        Item item = stack.getItem();
        return item instanceof SwordItem || item instanceof BlankRune;
    }
    @Override
    public void tickCapability(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();

        Optional<? extends AbstractElementalSpell> spell = getImbuedElemental(player.getMainHandItem(), SpellAttackType.MELEE);
        Optional<? extends AbstractElementalSpell> rangedSpell = getImbuedElemental(player.getMainHandItem(), SpellAttackType.RANGED);

        spell.ifPresent(abstractElementalSpell -> abstractElementalSpell.tick(player, stack));
        rangedSpell.ifPresent(abstractElementalSpell -> abstractElementalSpell.tick(player, stack));
        getElementalActionManager().tickAttackAnimation(player);

    }
    @Override
    public SpellSetResult setImbuedElemental(ItemStack stack, @Nullable String spellId, boolean force) {
        SpellSetResult result = holder.setImbuedElemental(spellId, force);

        if(isItemValid(stack)){
            this.updateElementalToAll(stack);
        }
        return result;
    }

    @Override
    public SpellSetResult removeImbuedElemental(ItemStack stack, SpellAttackType type) {
        return holder.removeElemental(type);
    }

    @Override
    public SpellSetResult removeAllImbuedElementals(ItemStack stack) {
        return holder.removeElemental(SpellAttackType.MELEE) == SpellSetResult.SUCCESSFUL|| holder.removeElemental(SpellAttackType.RANGED) == SpellSetResult.SUCCESSFUL ? SpellSetResult.SUCCESSFUL : SpellSetResult.PASS;
    }

    @Override
    public Optional<? extends AbstractElementalSpell> getImbuedElemental(ItemStack stack, SpellAttackType type) {
        IElementalCapability elemental = EFECapabilities.getElementalCapability(stack);
        if (elemental != null) {
            return type == SpellAttackType.MELEE ? elemental.getElementalHolder().getStrikeSpell() :  elemental.getElementalHolder().getRangedSpell();
        }
        return Optional.empty();
    }
    @Override
    public ElementalProperties getElementalProperties(ItemStack stack, SpellAttackType type) {
        Optional<? extends AbstractElementalSpell> elemental = getImbuedElemental(stack, type);

        return elemental.map(spell -> spell.elementalProperties).orElse(null);
    }

    public void addElementalTooltips(ItemTooltipEvent event){
        if (!isWeaponElemental()) return;

        List<Component> tooltip = event.getToolTip();
        int index = 1; // right after the item name at index 0
        Optional<ElementType> elementType = getElementalHolder().getElementType();
        Optional<MeleeElementalSpell> strikeSpellHolder = getElementalHolder().getStrikeSpell();
        Optional<RangedElementalSpell> rangedSpellHolder = getElementalHolder().getRangedSpell();

        if (elementType.isPresent())
            tooltip.add(index++, elementType.get().getFormattedDisplayName()); // e.g. colored "Fire" / "Frost"

        if (strikeSpellHolder.isPresent()) {
            tooltip.add(index++, strikeSpellHolder.get().getFormattedTooltipInfo());
        }
        if (rangedSpellHolder.isPresent()) {
            tooltip.add(index++, rangedSpellHolder.get().getFormattedTooltipInfo());
        }
        tooltip.add(index, Component.literal("")); // blank spacer before the rest, apotheosis-style

    }

    @Override
    public void updateElementalToAll(ItemStack stack) {
        EFEPacketHandler.sendToAll(new ClientSyncElementalPacket(holder, stack, false));
    }

    @Override
    public void updateElementalToPlayer(ItemStack stack, ServerPlayer serverPlayer) {
        EFEPacketHandler.sendToPlayer(new ClientSyncElementalPacket(holder, stack, true), serverPlayer);

    }

    @Override
    public AbstractElementalSpell getLastUsedSpell() {
        return lastUsedSpell;
    }

    @Override
    public void setLastUsedSpell(AbstractElementalSpell spell) {
        lastUsedSpell = spell;
    }


    @Override
    public void setHolder(ElementalSpellHolder holder) {
        this.holder = holder;
    }

    @Override
    public boolean isWeaponElemental() {
       // Log.info("Current Element: " + this.holder.elementType);
        return this.holder.isElemental();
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
            if(abstractRangedElementalSpell instanceof RangedElementalSpell rangedElementalSpell)
                this.holder.setRangedSpell(rangedElementalSpell);
        }
    }
}
