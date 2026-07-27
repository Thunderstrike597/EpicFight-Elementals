package net.kenji.epic_fight_elementals.registry;

import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.blocks.entity.ElementFusionBlockEntity;
import net.kenji.epic_fight_elementals.blocks.entity.FusionPedestalBlockEntity;
import net.kenji.epic_fight_elementals.blocks.entity.PedestalBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =

            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, EpicFightElementals.MODID);

    public static final RegistryObject<BlockEntityType<ElementFusionBlockEntity>> ELEMENT_FUSION_STATION =
            BLOCK_ENTITIES.register("element_fusion_station", () -> BlockEntityType.Builder.of(ElementFusionBlockEntity::new,
                    ModBlocks.ELEMENT_FUSION_STATION.get()).build(null));

    public static final RegistryObject<BlockEntityType<PedestalBlockEntity>> PEDESTAL =
            BLOCK_ENTITIES.register("rune_fusion", () -> BlockEntityType.Builder.of(
                    PedestalBlockEntity::new, ModBlocks.PEDESTAL.get()).build(null));

    public static final RegistryObject<BlockEntityType<FusionPedestalBlockEntity>> FUSION_PEDESTAL =
            BLOCK_ENTITIES.register("fusion_pedestal", () -> BlockEntityType.Builder.of(
                    FusionPedestalBlockEntity::new, ModBlocks.FUSION_PEDESTAL.get()).build(null));


    public static void register(IEventBus eventBus){
        BLOCK_ENTITIES.register(eventBus);
    }
}
