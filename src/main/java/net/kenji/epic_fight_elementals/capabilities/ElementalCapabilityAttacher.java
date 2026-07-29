package net.kenji.epic_fight_elementals.capabilities;

import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.item.custom.weapon.AbstractElementalWeapon;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = EpicFightElementals.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ElementalCapabilityAttacher {

    @SubscribeEvent
    public static void onAttachItemCapabilities(AttachCapabilitiesEvent<ItemStack> event) {
        ItemStack stack = event.getObject();

        if (!(stack.getItem() instanceof SwordItem)) return;

        // Skip items that already provide the capability themselves via initCapabilities
        if (stack.getItem() instanceof AbstractElementalWeapon) return;

        event.addCapability(
                new ResourceLocation(EpicFightElementals.MODID, "elemental_capability"),
                new ElementalCapabilityProvider()
        );
    }
}