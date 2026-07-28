package net.kenji.epic_fight_elementals.item.custom;

public class BlankRune extends AbstractRune{

    public BlankRune(String displayName, Properties pProperties) {
        super(displayName, pProperties);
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
