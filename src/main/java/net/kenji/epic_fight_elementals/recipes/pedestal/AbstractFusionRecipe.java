package net.kenji.epic_fight_elementals.recipes.pedestal;

import net.kenji.epic_fight_elementals.blocks.entity.FusionPedestalBlockEntity;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;

public abstract class AbstractFusionRecipe implements Recipe<PedestalContainer> {

    private final ResourceLocation id;
    private final int processingTicks;

    protected AbstractFusionRecipe(ResourceLocation id, int processingTicks){
        this.id = id;
        this.processingTicks = processingTicks;
    }

    @Override public ItemStack assemble(PedestalContainer pContainer, RegistryAccess pRegistryAccess) {return ItemStack.EMPTY;}
    @Override public ResourceLocation getId() { return id; }

    public int getProcessingTicks() {
        return processingTicks;
    }

    public abstract void onCompleteFusion(ItemStack stack, FusionPedestalBlockEntity entity);

    public abstract AbstractElementalSpell getResultSpell(PedestalContainer container);
    public abstract boolean requiresIndex(int ringIndex);
    public void postFusionCompletion(PedestalContainer container){

    }
}
