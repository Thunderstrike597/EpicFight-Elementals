package net.kenji.epic_fight_elementals.gameasset.spells.custom;

import net.kenji.epic_fight_elementals.api.ElementalProperties;
import net.kenji.epic_fight_elementals.registry.ElementalSpellRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

import java.util.concurrent.atomic.AtomicReference;

public class RangedElementalSpell extends AbstractElementalSpell {
    public boolean isAiming = false;
    private static int MAX_HOLD_COUNT = 8;
    public int holdCounter = 0;

    public RangedElementalSpell(ElementalProperties elementalProperties){
        super(elementalProperties);
    }

    @Override
    public Component getFormattedTooltipInfo() {
        return Component.literal("Ranged Spell: " + super.getFormattedTooltipInfo().getString());
    }
    public static RangedElementalSpell spellFromName(String name){
        if(name != null) {
            AtomicReference<RangedElementalSpell> spell = new AtomicReference<>();
            ElementalSpellRegistry.REGISTRY.get().getValues().forEach((e) ->{
                if(e.getElementalId().equals(name)){
                    if(e instanceof RangedElementalSpell s){
                        spell.set(s);
                    }
                }
            });

            return spell.get();
        }
        return null;
    }

    @Override
    public void tick(ServerPlayer player, ItemStack stack) {
        super.tick(player, stack);
        tickAiming(player);
    }

    public void tickAiming(ServerPlayer serverPlayer) {
        if (this.isAiming) {
            if (this.holdCounter > 0)
                this.holdCounter--;
            if (this.holdCounter <= 0)
                this.setIsAiming(serverPlayer, false);
        }
    }


    public void setIsAiming(ServerPlayer player, boolean value){
        PlayerPatch<?> playerPatch = EpicFightCapabilities.getPlayerPatch(player);
        if(playerPatch == null)return;
        isAiming = value;
        if(value)
            holdCounter = MAX_HOLD_COUNT;
    }
}
