package net.kenji.epic_fight_elementals.events;

import io.redspace.ironsspellbooks.damage.SpellDamageSource;
import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.api.enums.SpellAttackType;
import net.kenji.epic_fight_elementals.capabilities.EFECapabilities;
import net.kenji.epic_fight_elementals.capabilities.IElementalCapability;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.RangedElementalSpell;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Optional;

@Mod.EventBusSubscriber(modid = EpicFightElementals.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class PlayerEvents {

    @SubscribeEvent
    public static void onPlayerAttack(LivingAttackEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer serverPlayer)) return;
        if(event.getSource() instanceof SpellDamageSource)return;
        ItemStack stack = serverPlayer.getMainHandItem();
        IElementalCapability iElementalCapability = EFECapabilities.getElementalCapability(stack);

        if (iElementalCapability != null && iElementalCapability.isItemValid(stack)) {
            iElementalCapability.getElementalActionManager().castAttackSpellInstantly(serverPlayer, SpellAttackType.MELEE);
        }

    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer serverPlayer)) return;
        ItemStack stack = serverPlayer.getMainHandItem();

        IElementalCapability elementalCapability = EFECapabilities.getElementalCapability(stack);
        if(elementalCapability != null && elementalCapability.isItemValid(stack)) {
            elementalCapability.tickCapability(serverPlayer);
        }

    }

    @SubscribeEvent
    public static void onPlayerItemUse(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getEntity() instanceof ServerPlayer serverPlayer)) return;
        ItemStack stack = serverPlayer.getMainHandItem();

        IElementalCapability elementalCapability = EFECapabilities.getElementalCapability(stack);
        if(elementalCapability != null && elementalCapability.isItemValid(stack)) {
            Optional<? extends AbstractElementalSpell> spell = elementalCapability.getImbuedElemental(event.getItemStack(), SpellAttackType.RANGED);
            if (spell.isEmpty()) return;
            if (spell.get() instanceof RangedElementalSpell rangedElementalSpell) {
                rangedElementalSpell.setIsAiming(serverPlayer, true);
            }
        }
    }
}