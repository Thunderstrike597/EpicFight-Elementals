package net.kenji.epic_fight_elementals.blocks.entity;

import net.kenji.epic_fight_elementals.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * One of the 8 satellite pedestals that surround the central
 * {@link FusionPedestalBlockEntity}. Deliberately dumb - it just holds an
 * item. All the scanning/matching/index logic lives on the main rune_fusion so
 * there's a single source of truth for the recipe state.
 */
public class PedestalBlockEntity extends AbstractPedestalBlockEntity {

    public PedestalBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PEDESTAL.get(), pos, state);
    }

}
