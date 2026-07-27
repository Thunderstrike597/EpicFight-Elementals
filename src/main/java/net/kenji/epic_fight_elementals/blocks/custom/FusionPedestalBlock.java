package net.kenji.epic_fight_elementals.blocks.custom;

import net.kenji.epic_fight_elementals.blocks.entity.FusionPedestalBlockEntity;
import net.kenji.epic_fight_elementals.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * The central rune_fusion. Right-click with an item to place it in the middle
 * slot; right-click empty-handed once it's occupied to attempt the element_fusion
 * (this is what scans the ring and starts the timer if a recipe matches).
 */
public class FusionPedestalBlock extends BaseEntityBlock {

    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    public FusionPedestalBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FusionPedestalBlockEntity(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != ModBlockEntities.FUSION_PEDESTAL.get()) {
            return null;
        }
        return (BlockEntityTicker<T>) FusionPedestalBlockEntity.TICKER;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(pos) instanceof FusionPedestalBlockEntity fusionPedestal)) {
            return InteractionResult.PASS;
        }

        ItemStack handItem = player.getItemInHand(hand);

        if (fusionPedestal.isEmpty()) {
            if (handItem.isEmpty()) {
                return InteractionResult.PASS;
            }
            fusionPedestal.setHeldItem(handItem.copyWithCount(1));
            handItem.shrink(1);
            return InteractionResult.CONSUME;
        }
        else if(player.isCrouching()){
            ItemStack removed = fusionPedestal.removeHeldItem();
            if (!player.getInventory().add(removed)) {
                player.drop(removed, false);
            }
        }

        if (handItem.isEmpty()) {
            // Occupied rune_fusion + empty hand = try to start the element_fusion.
            fusionPedestal.startFusion(player);
            return InteractionResult.CONSUME;
        }

        // Occupied rune_fusion + item in hand: ignored. Add swap-out logic here
        // if you'd rather empty-hand-click pull the item back out instead.
        return InteractionResult.PASS;
    }
}
