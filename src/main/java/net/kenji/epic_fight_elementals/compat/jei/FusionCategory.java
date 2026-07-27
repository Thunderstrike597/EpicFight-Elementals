package net.kenji.epic_fight_elementals.compat.jei;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.recipes.pedestal.ElementalFusionRecipe;
import net.kenji.epic_fight_elementals.registry.ModBlocks;
import net.kenji.epic_fight_elementals.registry.ModItems;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class FusionCategory implements IRecipeCategory<ElementalFusionRecipe> {
    public static final ResourceLocation UID = new ResourceLocation(EpicFightElementals.MODID, "element_fusion");
    public static final ResourceLocation TEXTURE = new ResourceLocation(EpicFightElementals.MODID, "textures/gui/fusion_menu_jei.png");

    public static final RecipeType<ElementalFusionRecipe> FUSION_TYPE = new RecipeType<>(UID, ElementalFusionRecipe.class);
    private static final ScaledItemStackRenderer RING_RENDERER = new ScaledItemStackRenderer(0.5f);

    private final IDrawable background;
    private final IDrawable icon;

    public FusionCategory(IGuiHelper helper) {

        IDrawableStatic iStatic = new IDrawableStatic() {
            @Override
            public void draw(GuiGraphics guiGraphics, int i, int i1, int i2, int i3, int i4, int i5) {
            }

            @Override
            public int getWidth() {
                return 7;
            }

            @Override
            public int getHeight() {
                return 26;
            }

            @Override
            public void draw(GuiGraphics guiGraphics, int i, int i1) {

            }

        };

        this.background = helper.createDrawable(TEXTURE, 0, 0 , 256 / 2, 256 / 2);
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.FUSION_PEDESTAL.get()));
    }

    @Override
    public RecipeType<ElementalFusionRecipe> getRecipeType() {
        return FUSION_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("block.efe.fusion_pedestal");
    }

    @Override
    public IDrawable getBackground() {
        return this.background;
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return this.icon;
    }

    int[] getScalePos(int i1, int i2){
        return new int[]{i1 * 2, i2 * 2};
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ElementalFusionRecipe recipe, IFocusGroup focuses) {
        int[][] slotPositions = {
                {57, 6},   // 0 N
                {88, 16},  // 1 NE
                {103, 49}, // 2 E
                {88, 83},  // 3 SE
                {57, 94},  // 4 S
                {24, 83},  // 5 SW
                {8, 49},   // 6 W
                {23, 16},  // 7 NW
        };

        builder.addSlot(RecipeIngredientRole.INPUT, 58, 40)
                .addItemStack(ModItems.ELEMENTAL_TACHI.get().getDefaultInstance())
                .setCustomRenderer(VanillaTypes.ITEM_STACK, RING_RENDERER);

        Map<Integer, Ingredient> required = recipe.requiredRingIngredientsView();
        for (int i = 0; i < 8; i++) {
            Ingredient ingredient = required.get(i);
            if (ingredient == null) continue;
            builder.addSlot(RecipeIngredientRole.INPUT, slotPositions[i][0], slotPositions[i][1])
                    .addIngredients(ingredient)
                    .setCustomRenderer(VanillaTypes.ITEM_STACK, RING_RENDERER);
        }

        builder.addSlot(RecipeIngredientRole.OUTPUT, 117, 20)
                .addItemStack(ModItems.ELEMENTAL_TACHI.get().getDefaultInstance())
                .setCustomRenderer(VanillaTypes.ITEM_STACK, RING_RENDERER);
    }

}
