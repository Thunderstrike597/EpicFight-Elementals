package net.kenji.epic_fight_elementals.gameasset;

import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.gameasset.skills.FireTachiCombos;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import yesman.epicfight.api.forgeevent.SkillBuildEvent;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillCategories;
import yesman.epicfight.skill.weaponinnate.WeaponInnateSkill;

public class EpicFightElementalsSkills {

    public static Skill FIRE_TACHI_SKILL;


    @SubscribeEvent
    public static void buildSkillEvent(SkillBuildEvent build){
        SkillBuildEvent.ModRegistryWorker modRegistry = build.createRegistryWorker(EpicFightElementals.MODID);


        FIRE_TACHI_SKILL = FireTachiCombos.buildSkills(modRegistry);
    }
}
