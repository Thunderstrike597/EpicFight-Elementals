package net.kenji.epic_fight_elementals.item.custom;

import net.kenji.epic_fight_elementals.api.ITranslatableItem;
import net.minecraft.world.item.Item;

public class AbstractRune extends Item implements ITranslatableItem {
    protected final String displayName;
    public AbstractRune(String displayName, Properties pProperties) {
        super(pProperties);
        this.displayName = displayName;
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
