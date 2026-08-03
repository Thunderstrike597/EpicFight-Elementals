package net.kenji.epic_fight_elementals;

import com.mojang.logging.LogUtils;
import net.kenji.epic_fight_elementals.api.ElementType;
import net.kenji.epic_fight_elementals.api.enums.ElementTypes;
import net.kenji.epic_fight_elementals.client.render.block.SwordPedistoolRenderer;
import net.kenji.epic_fight_elementals.client.screen.ElementFusionScreen;
import net.kenji.epic_fight_elementals.gameasset.EFEAnimations;
import net.kenji.epic_fight_elementals.gameasset.EFEWeaponCapabilityPresets;
import net.kenji.epic_fight_elementals.gameasset.EpicFightElementalsSkills;
import net.kenji.epic_fight_elementals.network.EFEPacketHandler;
import net.kenji.epic_fight_elementals.registry.*;
import net.kenji.epic_fight_elementals.tab.ModTab;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import yesman.epicfight.api.forgeevent.WeaponCapabilityPresetRegistryEvent;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(EpicFightElementals.MODID)
public class EpicFightElementals {

    // Define mod id in a common place for everything to reference
    public static final String MODID = "efe";
    // Directly reference a slf4j logger
    private static final Logger LOGGER = LogUtils.getLogger();
    // Create a Deferred Register to hold Blocks which will all be registered under the "efe" namespace

    public EpicFightElementals() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModItems.register(modEventBus);
        ModTab.register(modEventBus);

        ModBlocks.register(modEventBus);

        ModBlockEntities.register(modEventBus);

        ModMenuTypes.register(modEventBus);

        ModRecipes.register(modEventBus);

        ElementalSpellRegistry.register(modEventBus);
        ElementalModifierRegistry.register(modEventBus);
        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);
        // Register ourselves for server and other game events we are interested in
        MinecraftForge.EVENT_BUS.register(this);

        modEventBus.addListener(EpicFightElementalsSkills::buildSkillEvent);
        modEventBus.addListener(EpicFightElementals::RegisterWeaponType);
        modEventBus.addListener(EFEAnimations::registerAnimations);
        ElementType.ENUM_MANAGER.registerEnumCls(MODID, ElementTypes.class);


    }
    public static void RegisterWeaponType(WeaponCapabilityPresetRegistryEvent event) {
        event.getTypeEntry().put(new ResourceLocation(MODID, "elemental_tachi"), EFEWeaponCapabilityPresets.ELEMENTAL_TACHI);
    }
    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(EFEPacketHandler::register);
    }

    public static @NotNull ResourceLocation identifier(@NotNull String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        // Do something when the server starts
        LOGGER.info("HELLO from server starting");
    }

    // You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            MenuScreens.register(ModMenuTypes.ELEMENT_FUSION_MENU.get(), ElementFusionScreen::new);
            BlockEntityRenderers.register(
                    ModBlockEntities.PEDESTAL.get(),
                    SwordPedistoolRenderer::new
            );
            BlockEntityRenderers.register(
                    ModBlockEntities.FUSION_PEDESTAL.get(),
                    SwordPedistoolRenderer::new
            );
        }
    }
}
