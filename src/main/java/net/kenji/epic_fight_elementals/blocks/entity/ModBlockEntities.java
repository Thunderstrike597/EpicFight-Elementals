package net.kenji.epic_fight_elementals.blocks.entity;

import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.blocks.ModBlocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCKENTITIES =

            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, EpicFightElementals.MODID);

    public static final RegistryObject<BlockEntityType<ElementFusionBlockEntity>> ELEMENT_FUSION_STATION =
            BLOCKENTITIES.register("element_fusion_station", () -> BlockEntityType.Builder.of(ElementFusionBlockEntity::new,
                    ModBlocks.ELEMENT_FUSION_STATION.get()).build(null));




    public static void register(IEventBus eventBus){
        BLOCKENTITIES.register(eventBus);
    }
}
