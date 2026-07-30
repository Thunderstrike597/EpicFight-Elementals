package net.kenji.epic_fight_elementals.api;

public abstract class AbstractElementalSpellModifier implements ITranslatableProperty {
    private final String identifier;
    private final String displayName;
    protected int modifierLevel = 1;
    protected AbstractElementalSpellModifier(String identifier, String displayName){
        this.identifier = identifier;
        this.displayName = displayName;
    }

    public int getModifierLevel() {
        return modifierLevel;
    }

    public String getIdentifier() {
        return identifier;
    }

    @Override
    public String getTranslationValue() {
        return displayName;
    }

    @Override
    public String getTranslationKeyPost() {
        return identifier;
    }

    @Override
    public String getTranslationKey() {
        return getTranslationKeyPre() + getTranslationKeyPost();
    }

    @Override
    public String getTranslationKeyPre() {
        return "efe.elemental_modifier.";
    }
}
