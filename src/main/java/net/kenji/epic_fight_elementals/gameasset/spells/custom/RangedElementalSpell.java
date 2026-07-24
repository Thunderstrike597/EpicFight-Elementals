package net.kenji.epic_fight_elementals.gameasset.spells.custom;

import net.kenji.epic_fight_elementals.api.ElementalProperties;
import net.minecraft.server.level.ServerPlayer;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

public class RangedElementalSpell extends AbstractElementalSpell {
    public boolean isAiming = false;
    private static int MAX_HOLD_COUNT = 8;
    public int holdCounter = 0;

    public RangedElementalSpell(ElementalProperties elementalProperties){
        super(elementalProperties);
    }

    public void setIsAiming(ServerPlayer player, boolean value){
        PlayerPatch<?> playerPatch = EpicFightCapabilities.getPlayerPatch(player);
        if(playerPatch == null)return;
        isAiming = value;
        if(value)
            holdCounter = MAX_HOLD_COUNT;
    }
}
