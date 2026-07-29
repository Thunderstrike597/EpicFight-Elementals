package net.kenji.epic_fight_elementals.recipes.pedestal;

import net.kenji.epic_fight_elementals.blocks.entity.FusionPedestalBlockEntity;
import net.kenji.epic_fight_elementals.recipes.pedestal.elemental_fusion.RuneFusionRecipe;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Read-only snapshot of a element_fusion attempt, used only so {@link RuneFusionRecipe}
 * can implement vanilla's {@code Recipe<Container>} interface (which is what
 * gets it loaded/reloaded through the normal datapack recipe pipeline).
 *
 * Slot 0 = the item in the main rune_fusion. Slots 1-8 = ring indices 0-7
 * (roman numerals I-VIII in the concept art).
 */
public class PedestalContainer implements Container {

    private final NonNullList<ItemStack> items;
    private final FusionPedestalBlockEntity mainEntity;
    public PedestalContainer(FusionPedestalBlockEntity mainEntity, ItemStack mainItem, ItemStack[] ring) {
        this.items = NonNullList.withSize(9, ItemStack.EMPTY);
        this.mainEntity = mainEntity;
        this.items.set(0, mainItem);
        for (int i = 0; i < ring.length; i++) {
            this.items.set(i + 1, ring[i]);
        }
    }

    public FusionPedestalBlockEntity getMainEntity() {
        return mainEntity;
    }

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        return items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return ContainerHelper.removeItem(items, slot, amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
    }

    @Override
    public void setChanged() {
        // no-op - this is a throwaway snapshot used only for recipe matching
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void clearContent() {
        items.clear();
    }
}
