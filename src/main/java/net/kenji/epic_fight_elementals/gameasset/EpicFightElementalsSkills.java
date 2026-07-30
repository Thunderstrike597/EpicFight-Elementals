package net.kenji.epic_fight_elementals.gameasset;

import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.gameasset.skills.ElementalInnateSkill;
import net.kenji.epic_fight_elementals.gameasset.skills.combo.ElementalTachiCombos;
import net.kenji.invincible_extended_weapon_cap_lib.gameasset.ExtendedSkillCategories;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import yesman.epicfight.api.forgeevent.SkillBuildEvent;
import yesman.epicfight.skill.Skill;

public class EpicFightElementalsSkills {

    public static Skill ELEMENTAL_TACHI_COMBOS;
    public static Skill ELEMENTAL_SKILL;


    @SubscribeEvent
    public static void buildSkillEvent(SkillBuildEvent build){
        SkillBuildEvent.ModRegistryWorker modRegistry = build.createRegistryWorker(EpicFightElementals.MODID);


        ELEMENTAL_TACHI_COMBOS = ElementalTachiCombos.buildSkills(modRegistry);
        ELEMENTAL_SKILL = modRegistry.build("elemental_skill_innate", (builder) -> new ElementalInnateSkill(builder, "Elemental Innate", 1.0F),
                ElementalInnateSkill.createBuilder().setActivateType(Skill.ActivateType.ONE_SHOT)
                        .setCategory(ExtendedSkillCategories.WEAPON_SECONDARY)
                        .setResource(Skill.Resource.COOLDOWN));

    }
}
