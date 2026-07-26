package net.kenji.epic_fight_elementals.client.menu.slots;

import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;


public class ElementSlot extends SlotItemHandler {
    public ElementSlot(IItemHandler itemHandler, int index, int xPosition, int yPosition) {
        super(itemHandler, index, xPosition, yPosition);
    }
    TagKey<Item> formTemplatesTag = ItemTags.create(new ResourceLocation(EpicFightElementals.MODID, "element_item"));

    @Override
    public boolean mayPlace(@NotNull ItemStack stack) {
        return stack.is(formTemplatesTag);
    }
}
