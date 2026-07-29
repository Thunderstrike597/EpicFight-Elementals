package net.kenji.epic_fight_elementals.registry;

import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.blocks.custom.ElementFusionBlock;
import net.kenji.epic_fight_elementals.blocks.custom.FusionPedestalBlock;
import net.kenji.epic_fight_elementals.blocks.custom.PedestalBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, EpicFightElementals.MODID);

    public static final RegistryObject<Block> ELEMENT_FUSION_STATION =
            registerblock("element_fusion_table", () -> new ElementFusionBlock(BlockBehaviour.Properties.of().sound(SoundType.METAL).strength(2).requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> PEDESTAL = registerblock("pedestal",
            () -> new PedestalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(3.0f)
                    .sound(SoundType.STONE)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()));

    public static final RegistryObject<Block> FUSION_PEDESTAL = registerblock("fusion_pedestal",
            () -> new FusionPedestalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(3.0f)
                    .sound(SoundType.STONE)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()));

    public static <T extends Block>RegistryObject<T> registerblock(String name, Supplier<T> block) {
            RegistryObject<T> toReturn = BLOCKS.register(name, block);
           registerblockitem(name, toReturn);
            return toReturn;
        }


        public static <T extends Block>RegistryObject<Item> registerblockitem(String name, RegistryObject<T> block){
            return ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        };

    public static void register(IEventBus eventBus){
        BLOCKS.register(eventBus);
    }
}