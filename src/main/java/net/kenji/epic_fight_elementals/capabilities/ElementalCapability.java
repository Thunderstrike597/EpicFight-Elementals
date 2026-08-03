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
import net.kenji.epic_fight_elementals.gameasset.spells.custom.SkillElementalSpell;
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
import org.jline.utils.Log;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
    public SpellSetResult setImbuedElemental(ItemStack stack, @Nullable AbstractElementalSpell elemental, boolean force, ServerPlayer serverPlayer) {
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
            return type == SpellAttackType.MELEE ? elemental.getElementalHolder().getCurrentStrikeSpell() :  elemental.getElementalHolder().getCurrentRangedSpell();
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
        Optional<MeleeElementalSpell> strikeSpellHolder = getElementalHolder().getCurrentStrikeSpell();
        Optional<RangedElementalSpell> rangedSpellHolder = getElementalHolder().getCurrentRangedSpell();
        Optional<SkillElementalSpell> skillSpellHolder = getElementalHolder().getCurrentSkillSpell();

        if (elementType.isPresent())
            tooltip.add(index++, elementType.get().getFormattedDisplayName()); // e.g. colored "Fire" / "Frost"

        if (strikeSpellHolder.isPresent()) {
            tooltip.add(index++, strikeSpellHolder.get().getFormattedTooltipInfo());
        }
        if (rangedSpellHolder.isPresent()) {
            tooltip.add(index++, rangedSpellHolder.get().getFormattedTooltipInfo());
        }
        if (skillSpellHolder.isPresent()) {
            tooltip.add(index++, skillSpellHolder.get().getFormattedTooltipInfo());
        }
        tooltip.add(index, Component.literal("")); // blank spacer before the rest, apotheosis-style

    }

    @Override
    public void updateElementalToAll(ItemStack stack) {
        EFEPacketHandler.sendToAll(new ClientSyncElementalPacket(holder, stack, -1));
    }

    @Override
    public void updateElementalToPlayer(ItemStack stack, ServerPlayer serverPlayer) {
        for (int i = 0; i < serverPlayer.getInventory().getContainerSize(); i++) {
            if (ItemStack.matches(serverPlayer.getInventory().getItem(i), stack)) {
                EFEPacketHandler.sendToPlayer(new ClientSyncElementalPacket(holder, stack, i), serverPlayer);
                return;
            }
        }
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
        for (int i = 0; i < holder.getElementalHolders().size(); i++) {
            tag.putInt("MaxElementalSize", holder.getElementalHolders().size());

            ElementalSpellHolder.Holder spellHolder = holder.getElementalHolders().get(i);
            if (spellHolder.elementType != null) {
                tag.putString("ElementType-Index-" + i, spellHolder.elementType.toString());
            }
            if (holder.getStrikeSpellByIndex(i).isPresent()) {
                ResourceLocation key = ElementalSpellRegistry.REGISTRY.get().getKey(holder.getStrikeSpellByIndex(i).get());

                if (key != null) {
                    tag.putString("ImbuedElemental-Index-" + i, key.toString());
                }

            }
            if (holder.getRangedSpellByIndex(i).isPresent()) {
                ResourceLocation keyRanged = ElementalSpellRegistry.REGISTRY.get().getKey(holder.getRangedSpellByIndex(i).get());

                if (keyRanged != null) {
                    tag.putString("ImbuedElementalRanged-Index-" + i, keyRanged.toString());
                }
            }

            if (holder.getSkillSpellByIndex(i).isPresent()) {
                ResourceLocation keySkill = ElementalSpellRegistry.REGISTRY.get().getKey(holder.getSkillSpellByIndex(i).get());

                if (keySkill != null) {
                    tag.putString("ImbuedElementalSkill-Index-" + i, keySkill.toString());
                }
            }
        }
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        if(!tag.contains("MaxElementalSize")) {
            setDefaultHolder(tag);
        }
        else {
            int maxSize = tag.getInt("MaxElementalSize");
            Map<Integer, ElementalSpellHolder.Holder> holderMap = new HashMap<>();
            for (int i = 0; i < maxSize; i++) {
                ElementType type = ElementTypes.NONE;
                MeleeElementalSpell spell1 = null;
                RangedElementalSpell spell2 = null;
                SkillElementalSpell spell3 = null;
                if (tag.contains("ElementType-Index-" + i)) {
                    String element = tag.getString("ElementType-Index-" + i);
                    if (!element.isEmpty()) {
                        try {
                            type = ElementTypes.valueOf(element);
                        } catch (IllegalArgumentException e) {
                            Log.info("Element not Found Reverting to 'NONE'");
                        }
                    }
                }
                if (tag.contains("ImbuedElemental-Index-" + i)) {
                    ResourceLocation key = ResourceLocation.tryParse(tag.getString("ImbuedElemental-Index-" + i));


                    AbstractElementalSpell abstractElementalSpell = key != null
                            ? ElementalSpellRegistry.REGISTRY.get().getValue(key)
                            : null;
                    if (abstractElementalSpell instanceof MeleeElementalSpell meleeElementalSpell)
                        spell1 = meleeElementalSpell;

                } else {
                    this.holder.setCurrentStrikeSpell(null);
                }
                if (tag.contains("ImbuedElementalRanged-Index-" + i)) {
                    ResourceLocation keyRanged = ResourceLocation.tryParse(tag.getString("ImbuedElementalRanged-Index-" + i));
                    AbstractElementalSpell abstractRangedElementalSpell = keyRanged != null
                            ? ElementalSpellRegistry.REGISTRY.get().getValue(keyRanged)
                            : null;
                    if (abstractRangedElementalSpell instanceof RangedElementalSpell rangedElementalSpell)
                        spell2 = rangedElementalSpell;
                }
                if (tag.contains("ImbuedElementalSkill-Index-" + i)) {
                    ResourceLocation keyRanged = ResourceLocation.tryParse(tag.getString("ImbuedElementalSkill-Index-" + i));
                    AbstractElementalSpell abstractSkillElementalSpell = keyRanged != null
                            ? ElementalSpellRegistry.REGISTRY.get().getValue(keyRanged)
                            : null;
                    if (abstractSkillElementalSpell instanceof SkillElementalSpell skillElementalSpell)
                        spell3 = skillElementalSpell;
                }
                ElementalSpellHolder.Holder finalHolder = new ElementalSpellHolder.Holder(type, spell1, spell2, spell3);
                holderMap.put(i,finalHolder);
            }
            holder.spellHolders = holderMap;
        }
    }

    private void setDefaultHolder(CompoundTag tag) {
        ElementalSpellHolder.Holder spellHolder = this.holder.getHoldFromIndex(0);
        if (tag.contains("ElementType")) {
            String element = tag.getString("ElementType");
            if (!element.isEmpty()) {
                try {
                    spellHolder.elementType = ElementTypes.valueOf(element);
                } catch (IllegalArgumentException e) {
                    spellHolder.elementType = null;
                }
            }
        }
        if (tag.contains("ImbuedElemental")) {
            ResourceLocation key = ResourceLocation.tryParse(tag.getString("ImbuedElemental"));


            AbstractElementalSpell abstractElementalSpell = key != null
                    ? ElementalSpellRegistry.REGISTRY.get().getValue(key)
                    : null;
            if (abstractElementalSpell instanceof MeleeElementalSpell meleeElementalSpell)
                this.holder.setCurrentStrikeSpell(meleeElementalSpell);

        } else {
            this.holder.setCurrentStrikeSpell(null);
        }
        if (tag.contains("ImbuedElementalRanged")) {
            ResourceLocation keyRanged = ResourceLocation.tryParse(tag.getString("ImbuedElementalRanged"));
            AbstractElementalSpell abstractRangedElementalSpell = keyRanged != null
                    ? ElementalSpellRegistry.REGISTRY.get().getValue(keyRanged)
                    : null;
            if (abstractRangedElementalSpell instanceof RangedElementalSpell rangedElementalSpell)
                this.holder.setRangedSpell(rangedElementalSpell);
        }
    }
}
