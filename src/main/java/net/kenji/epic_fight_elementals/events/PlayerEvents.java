package net.kenji.epic_fight_elementals.events;

import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.api.SpellAttackType;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.RangedElementalSpell;
import net.kenji.epic_fight_elementals.item.custom.AbstractElementalWeapon;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.*;

@Mod.EventBusSubscriber(modid = EpicFightElementals.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class PlayerEvents {

    @SubscribeEvent
    public static void onPlayerAttack(LivingAttackEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer serverPlayer)) return;

        if (serverPlayer.getMainHandItem().getItem() instanceof AbstractElementalWeapon abstractElementalWeapon) {
            abstractElementalWeapon.castAttackSpellInstantly(serverPlayer, SpellAttackType.MELEE);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer serverPlayer)) return;
        if (serverPlayer.getMainHandItem().getItem() instanceof AbstractElementalWeapon abstractElementalWeapon) {
            Optional<AbstractElementalSpell> spell = abstractElementalWeapon.getImbuedElemental(serverPlayer.getMainHandItem(), SpellAttackType.RANGED);

            abstractElementalWeapon.tickCastCooldown(serverPlayer, SpellAttackType.MELEE);
            abstractElementalWeapon.tickCastCooldown(serverPlayer, SpellAttackType.RANGED);
            abstractElementalWeapon.tickAttackAnimation(serverPlayer);
            if(spell.isPresent()){
                if(spell.get() instanceof RangedElementalSpell rangedSpell){
                    if(rangedSpell.isAiming){
                        if(rangedSpell.holdCounter > 0)
                            rangedSpell.holdCounter--;
                        if(rangedSpell.holdCounter <= 0)
                            rangedSpell.setIsAiming(serverPlayer, false);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerItemUse(PlayerInteractEvent.RightClickItem event) {
        if(!(event.getEntity() instanceof ServerPlayer serverPlayer))return;
        if(event.getItemStack().getItem() instanceof AbstractElementalWeapon abstractElementalWeapon){
           Optional<AbstractElementalSpell> spell = abstractElementalWeapon.getImbuedElemental(event.getItemStack(), SpellAttackType.RANGED);
           if(spell.isEmpty()) return;
            if(spell.get() instanceof RangedElementalSpell rangedElementalSpell){
                rangedElementalSpell.setIsAiming(serverPlayer, true);
            }
        }
    }
}