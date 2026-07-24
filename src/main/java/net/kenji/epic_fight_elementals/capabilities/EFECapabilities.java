package net.kenji.epic_fight_elementals.capabilities;

import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.concurrent.atomic.AtomicReference;

public class EFECapabilities {

    public static final Capability<IElementalCapability> ELEMENTAL_CAPABILITY =
        CapabilityManager.get(new CapabilityToken<>() {});

    public static IElementalCapability getElementalCapability(ItemStack stack){
        AtomicReference<IElementalCapability> capability = new AtomicReference<>();
        stack.getCapability(ELEMENTAL_CAPABILITY).ifPresent(capability::set);
        return capability.get();
    }

    @Mod.EventBusSubscriber(modid = EpicFightElementals.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class RegistrationHandler {
        @SubscribeEvent
        public static void register(RegisterCapabilitiesEvent event) {
            event.register(IElementalCapability.class);
        }
    }
}