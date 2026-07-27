package net.kenji.epic_fight_elementals.blocks.custom;

import net.kenji.epic_fight_elementals.blocks.entity.FusionPedestalBlockEntity;
import net.kenji.epic_fight_elementals.blocks.entity.PedestalBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * One of the 8 satellite pedestals. Right-click with an item to place it on
 * top, right-click empty-handed to take it back off. All element_fusion logic lives
 * on {@link FusionPedestalBlock} / {@link FusionPedestalBlockEntity} - this
 * block is just storage.
 */
public class PedestalBlock extends BaseEntityBlock {

    public PedestalBlock(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        // Swap to your real model once you have one - MODEL just tells the
        // renderer "use the blockstate/model json", which is fine to leave
        // pointing at a placeholder model for now.
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PedestalBlockEntity(pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(pos) instanceof PedestalBlockEntity pedestal)) {
            return InteractionResult.PASS;
        }

        ItemStack handItem = player.getItemInHand(hand);

        if (pedestal.isEmpty()) {
            if (handItem.isEmpty()) {
                return InteractionResult.PASS;
            }
            pedestal.setHeldItem(handItem.copyWithCount(1));
            handItem.shrink(1);
        } else {
            ItemStack removed = pedestal.removeHeldItem();
            if (!player.getInventory().add(removed)) {
                player.drop(removed, false);
            }
        }
        return InteractionResult.CONSUME;
    }
}
