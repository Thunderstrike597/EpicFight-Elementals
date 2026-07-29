package net.kenji.epic_fight_elementals.blocks.entity;

import net.kenji.epic_fight_elementals.api.ElementalSpellHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Shared base for every rune_fusion in the element_fusion setup - both the central
 * {@link FusionPedestalBlockEntity} and the 8 surrounding
 * {@link PedestalBlockEntity} instances extend this.
 *
 * Handles: holding exactly one ItemStack, saving/loading it, and syncing it
 * to the client so a renderer can draw it floating above the block. Actual
 * rendering is left to you since you're placeholdering the models for now -
 * just grab getHeldItem() in your BlockEntityRenderer.
 */
public abstract class AbstractPedestalBlockEntity extends BlockEntity {

    protected ItemStack heldItem = ItemStack.EMPTY;
    protected ElementalSpellHolder cachedHolder = null;



    protected AbstractPedestalBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public ItemStack getHeldItem() {
        return heldItem;
    }

    /**
     * Sets the item on this rune_fusion. No validation is performed here -
     * e.g. "only weapons on the main rune_fusion" is enforced by the block's
     * use() method, not this class, so both rune_fusion types can share it.
     */
    public void setHeldItem(ItemStack stack) {
        this.heldItem = stack;
        syncToClient();
    }

    public ItemStack removeHeldItem() {
        ItemStack removed = this.heldItem;
        this.heldItem = ItemStack.EMPTY;
        syncToClient();
        return removed;
    }

    public boolean isEmpty() {
        return heldItem.isEmpty();
    }

    protected void syncToClient() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public ElementalSpellHolder getCachedHolder() {
        return cachedHolder;
    }

    public void cacheElementalHolder(ElementalSpellHolder holder){
        this.cachedHolder = holder;
    }
    public void cacheElementalHolderWithIndex(ElementalSpellHolder holder, int index){
        this.cachedHolder = holder;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("HeldItem", heldItem.save(new CompoundTag()));
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        heldItem = tag.contains("HeldItem") ? ItemStack.of(tag.getCompound("HeldItem")) : ItemStack.EMPTY;
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
