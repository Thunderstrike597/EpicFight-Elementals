package net.kenji.epic_fight_elementals.tab;

import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.registry.ModBlocks;
import net.kenji.epic_fight_elementals.registry.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModTab {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, EpicFightElementals.MODID);

    public static final RegistryObject<CreativeModeTab> WOH_TAB = CREATIVE_MODE_TABS.register(EpicFightElementals.MODID, () -> CreativeModeTab.builder()
            .title(Component.translatable("creativetab.efe"))
            .icon(() -> new ItemStack(ModItems.ELEMENTAL_TACHI.get()))
            .displayItems((itemDisplayParameters, output) -> {
                output.accept(ModItems.ELEMENTAL_TACHI.get());
                output.accept(ModBlocks.PEDESTAL.get());
                output.accept(ModBlocks.FUSION_PEDESTAL.get());

                output.accept(ModItems.BLANK_RUNE.get());
                output.accept(ModItems.ELEMENTAL_RUNE.get());
                output.accept(ModItems.REBIRTH_RUNE.get());
                output.accept(ModItems.MELEE_RUNE.get());
                output.accept(ModItems.RANGED_RUNE.get());

                output.accept(ModItems.ELEMENTAL_HEART.get());
                output.accept(ModItems.ELEMENTAL_KNIFE.get());
                output.accept(ModItems.ELEMENTAL_ARROW.get());
                output.accept(ModItems.ELEMENTAL_CHARGE.get());
           })
            .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
