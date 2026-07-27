package net.kenji.epic_fight_elementals.item.custom;

import net.kenji.epic_fight_elementals.api.ITranslatableItem;
import net.kenji.epic_fight_elementals.api.enums.RuneModifier;
import net.minecraft.world.item.Item;

public class ModifierRune extends Item implements ITranslatableItem {
    protected final RuneModifier modifier;
    private final String displayName;
    public ModifierRune(String displayName, Properties pProperties, RuneModifier modifier) {
        super(pProperties);
        this.displayName = displayName;
        this.modifier = modifier;

    }

    public RuneModifier getModifier() {
        return modifier;
    }

    @Override
    public String getItemTranslationValue() {
        return displayName;
    }

    @Override
    public String getTooltipTranslationValue() {
        return "";
    }
}
