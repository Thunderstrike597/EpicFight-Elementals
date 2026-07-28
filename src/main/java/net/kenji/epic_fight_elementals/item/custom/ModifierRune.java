package net.kenji.epic_fight_elementals.item.custom;

import net.kenji.epic_fight_elementals.api.enums.RuneModifier;

public class ModifierRune extends AbstractRune {
    protected final RuneModifier modifier;
    public ModifierRune(String displayName, Properties pProperties, RuneModifier modifier) {
        super(displayName, pProperties);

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
