package net.kenji.epic_fight_elementals.events;

import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.item.custom.AbstractElementalWeapon;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = EpicFightElementals.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class PlayerEvents {
    @SubscribeEvent
    public static void onPlayerAttack(LivingAttackEvent event){
        if(!(event.getSource().getEntity() instanceof ServerPlayer serverPlayer))return;

        if(serverPlayer.getMainHandItem().getItem() instanceof AbstractElementalWeapon abstractElementalWeapon){
            abstractElementalWeapon.castAttackSpellInstantly(serverPlayer);
        }
    }
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event){
        if(event.phase != TickEvent.Phase.END) return;
        if(!(event.player instanceof ServerPlayer serverPlayer))return;

        if(serverPlayer.getMainHandItem().getItem() instanceof AbstractElementalWeapon abstractElementalWeapon){
            abstractElementalWeapon.tickCastCooldown(serverPlayer);
        }
    }
}
