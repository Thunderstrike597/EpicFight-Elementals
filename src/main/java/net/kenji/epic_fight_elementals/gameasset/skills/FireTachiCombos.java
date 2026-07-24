package net.kenji.epic_fight_elementals.gameasset.skills;

import com.hm.efn.comboevents.condition.state.EFNAirborneCondition;
import com.hm.efn.gameasset.EFNAnimations;
import com.hm.efn.gameasset.animations.EFNMurasamaAnimations;
import com.hm.efn.gameasset.animations.EFNScytheAnimations;
import com.hm.efn.gameasset.animations.EFNTachiAnimations;
import com.p1nero.invincible.api.events.BaseEvent;
import com.p1nero.invincible.api.events.TimeStampedEvent;
import com.p1nero.invincible.api.skill.ComboNode;
import com.p1nero.invincible.conditions.*;
import com.p1nero.invincible.skill.ComboBasicAttack;
import net.kenji.epic_fight_elementals.api.basegameassets.BaseComboBuilder;
import net.kenji.epic_fight_elementals.gameasset.EpicFightElementalsSkills;
import net.minecraft.resources.ResourceLocation;
import yesman.epicfight.api.animation.AnimationManager;
import yesman.epicfight.api.animation.property.AnimationProperty;
import yesman.epicfight.api.animation.types.AttackAnimation;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.api.forgeevent.SkillBuildEvent;
import yesman.epicfight.api.utils.TimePairList;
import yesman.epicfight.api.utils.math.ValueModifier;
import yesman.epicfight.gameasset.EpicFightSounds;
import yesman.epicfight.main.EpicFightMod;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.SkillSlots;
import yesman.epicfight.world.damagesource.StunType;

public class FireTachiCombos extends BaseComboBuilder {


    public static Skill buildSkills(SkillBuildEvent.ModRegistryWorker registryWorker) {

        ComboNode root = ComboNode.create();


        ComboNode basic1 = createComboNode(EFNTachiAnimations.NF_TACHI_AUTO1);
        ComboNode basic2 = createComboNode(EFNTachiAnimations.NF_TACHI_AUTO2);
        ComboNode basic3 = createComboNode(EFNTachiAnimations.NF_TACHI_AUTO3);
        ComboNode basic4 = createComboNode(EFNTachiAnimations.NF_TACHI_AUTO4);
        ComboNode basic5 = createComboNode(EFNAnimations.ARC_AUTO1);
        ComboNode basic6 = createComboNode(EFNAnimations.ARC_AUTO2).setPlaySpeed(0.5F);
        ComboNode basic7 = createComboNode(EFNAnimations.ARC_AUTO3).setPlaySpeed(0.5F);


        ComboNode dash = createComboNode(EFNTachiAnimations.NF_TACHI_DASH).addCondition(new SprintingCondition());
        ComboNode airSlash = createComboNode(EFNTachiAnimations.NF_TACHI_AIRSLASH).addCondition(new EFNAirborneCondition());

        /// root
        createMovementCombo(root, basic1, new ComboNodeWrapper(dash, airSlash, null, null, null, null));
        createMovementCombo(basic1, basic2, new ComboNodeWrapper(dash, airSlash, null, null, null, null));
        createMovementCombo(basic2, basic3, new ComboNodeWrapper(dash, airSlash, null, null, null, null));
        createMovementCombo(basic3, basic4, new ComboNodeWrapper(dash, airSlash, null, null, null, null));
        createMovementCombo(basic4, basic5, new ComboNodeWrapper(dash, airSlash, null, null, null, null));
        createMovementCombo(basic5, basic6, new ComboNodeWrapper(dash, airSlash, null, null, null, null));
        createMovementCombo(basic6, basic7, new ComboNodeWrapper(dash, airSlash, null, null, null, null));



        return registryWorker.build("fire_tachi_combo_skill", ComboBasicAttack::new, ComboBasicAttack
                .createComboBasicAttack()
                .setCombo(root)
                .setMaxProtectTime(22)
                .setMaxPressTime(20)
                .setReserveTime(16)
                .setShouldDrawGui(false).setSkillTextureLocation(ResourceLocation.fromNamespaceAndPath(EpicFightMod.MODID, String.format("textures/gui/skills/weapon_innate/relentless_combo.png"))));
    }
}
