package net.kenji.epic_fight_elementals.api.lang;

import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.api.ITranslatableItem;
import net.kenji.epic_fight_elementals.registry.ElementalSpellRegistry;
import net.kenji.epic_fight_elementals.registry.ModItems;
import net.kenji.invincible_extended_weapon_cap_lib.api.interfaces.ITranslatableSkill;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.data.LanguageProvider;
import yesman.epicfight.api.data.reloader.SkillManager;

public class ModLanguageProvider extends LanguageProvider {

    public ModLanguageProvider(PackOutput output) {
        super(output, EpicFightElementals.MODID, "en_us");
    }

    @Override
    protected void addTranslations() {
       add("creativetab.efe", "Epic Fight - Elementals");

        ModItems.ITEMS.getEntries().forEach(item -> {
            ResourceLocation loc = item.getId();
            if(loc != null) {
                String name = loc.getPath();
                add(item.get(), toEnglishName(item.get(), name));
                add("item.efe." + item.get() + ".tooltip", toEnglishTooltip(item.get()));
            }
        });

        ElementalSpellRegistry.REGISTRY.get().getEntries().forEach(elemental -> {
            add(elemental.getValue().getTranslationKey(), elemental.getValue().getTranslationValue());
        });
        SkillManager.getSkillRegistry().getValues().forEach((skill) ->{
            String skillName = skill.getTranslationKey();
            String skillTooltip = skill.getTranslationKey() + ".tooltip";
            String skillTooltipExtra = skill.getTranslationKey() + ".tooltip.extra";
            if(skill instanceof ITranslatableSkill translatableSkill){

                String name = translatableSkill.getSkillTranslationValue();
                String tooltip = translatableSkill.getSkillTooltip();
                String tooltipExtra = translatableSkill.getSkillTooltipExtra();
                add(skillName, name);
                add(skillTooltip, tooltip);
                add(skillTooltipExtra, tooltipExtra);
            }

        });

        /// TODO: MOD CONTAINS NO ENTITIES YET!!
        /*WohEntities.ENTITYTYPES.getEntries().forEach(entity -> {
            ResourceLocation loc = entity.getId();
            if (loc != null) {
                String[] parts = loc.getPath().split("_");
                StringBuilder builder = new StringBuilder();
                for (String part : parts) {
                    builder.append(Character.toUpperCase(part.charAt(0)))
                            .append(part.substring(1))
                            .append(" ");
                }
                add("entity." + WeaponsOfHarmony.MODID + "." + loc.getPath(), builder.toString().trim());
            }
        });*/
        /// TODO: MOD CONTAINS NO EFM SKILLS YET!!
     /*   WohSkills.skills.forEach(skill -> {
            String skillName = skill.getTranslationKey();

            String skillTooltip = skill.getTranslationKey() + ".tooltip";
            String skillTooltipExtra = skill.getTranslationKey() + ".tooltip.extra";

            if(skill instanceof ITranslatableSkill translatableSkill) {
                String name = translatableSkill.getSkillName();
                String tooltip = translatableSkill.getSkillTooltip();
                String tooltipExtra = translatableSkill.getSkillTooltipExtra();
                if(!name.isEmpty())
                    add(skillName, name);
                if(!tooltip.isEmpty())
                    add(skillTooltip, tooltip);
                if(!tooltipExtra.isEmpty()){
                    add(skillTooltipExtra, tooltipExtra);
                }
            }
        });*/
    }
    private String toEnglishName(Item item, String path) {
        String[] parts = path.split("_");
        StringBuilder builder = new StringBuilder();

        if(item instanceof ITranslatableItem translatableItem){
            if(translatableItem.getItemTranslationValue() != null && !translatableItem.getItemTranslationValue().isEmpty()){
                return translatableItem.getItemTranslationValue();
            }
        }

        for (String part : parts) {
            builder.append(Character.toUpperCase(part.charAt(0)))
                    .append(part.substring(1))
                    .append(" ");
        }

        return builder.toString().trim();
    }
    private String toEnglishTooltip(Item item) {
        if(item instanceof ITranslatableItem translatableProperty){
            if(translatableProperty.getTooltipTranslationValue() != null && !translatableProperty.getTooltipTranslationValue().isEmpty()){
                return translatableProperty.getTooltipTranslationValue();
            }
        }
        return "";
    }
}