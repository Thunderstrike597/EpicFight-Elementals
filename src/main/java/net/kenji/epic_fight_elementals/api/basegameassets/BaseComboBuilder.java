package net.kenji.epic_fight_elementals.api.basegameassets;

import com.p1nero.invincible.api.events.TimeStampedEvent;
import com.p1nero.invincible.api.skill.ComboNode;

import com.p1nero.invincible.skill.ComboBasicAttack;
import net.kenji.epic_fight_elementals.gameasset.EpicFightElementalsSkills;
import org.jline.utils.Log;
import yesman.epicfight.api.animation.AnimationManager;
import yesman.epicfight.api.animation.property.AnimationProperty;
import yesman.epicfight.api.animation.types.AttackAnimation;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.api.utils.TimePairList;
import yesman.epicfight.data.conditions.Condition;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.SkillSlots;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public abstract class BaseComboBuilder {
    protected static final List<Supplier<?>> DEFERRED_SETUP = new ArrayList<>();
    public static void initializeComboSkills(){
        DEFERRED_SETUP.forEach(Supplier::get);
        DEFERRED_SETUP.clear();
    };
    public static class ComboNodeWrapper{

        public final ComboNode[] combos;



        public ComboNodeWrapper(ComboNode... combos){
            /*for(int i = 0; i < combos.length; i++){
                if(combos[i] == null) continue;
                ComboNode currentCombo = combos[i];
                switch (i){
                    case 0: upCombo = currentCombo;
                    case 1: downCombo = currentCombo;
                    case 2: leftCombo = currentCombo;
                    case 3: rightCombo = currentCombo;
                    case 4: jumpCombo = currentCombo;
                    case 5: dashCombo = currentCombo;
                }
            }*/
          this.combos = combos;
        }
    }

    public static ComboNode createMovementCombo(ComboNode currentCombo, ComboNode nextCombo, ComboNodeWrapper combos){
        ComboNode decision = ComboNode.create();

        for(ComboNode comboNode : combos.combos) {
            if(comboNode != null)
                decision.addConditionNode(comboNode);
        }
        if(nextCombo != null)
            decision.addConditionNode(nextCombo);
        currentCombo.key1(decision);

        return decision;
    }

    protected static ComboNode createComboNode(AnimationManager.AnimationAccessor<? extends StaticAnimation> animation){
        ComboNode node = ComboNode.createNode(animation);

        // Defer the addTimeEvent call until animation.get() is non-null
        DEFERRED_SETUP.add(() -> {
            StaticAnimation anim = animation.get();

            return null;
        });

        return node;
    }
    private static ComboNode createShotogatanaDodgeComboNode(AnimationManager.AnimationAccessor<? extends StaticAnimation> animation, ComboNode followUpCombo, boolean addSheathEvent){
        ComboNode node = ComboNode.createNode(animation);

        // Defer the addTimeEvent call until animation.get() is non-null
        DEFERRED_SETUP.add(() -> {
            StaticAnimation anim = animation.get();
            float end = anim.getTotalTime() - 0.1F;
            node.addTimeEvent(new TimeStampedEvent(end,
                    ((entityPatch, target, invinciblePlayer) -> {
                        Skill skill = entityPatch.getSkill(SkillSlots.WEAPON_INNATE).getSkill();
                        if (skill instanceof ComboBasicAttack comboAttack) {
                            SkillContainer container = entityPatch.getSkill(EpicFightElementalsSkills.FIRE_TACHI_SKILL);

                            if(container != null){
                                comboAttack.executeNodeOnServer(container, followUpCombo, 1, 1);
                            }
                        }
                    })));
            return null;
        });

        return node;
    }
    private static ComboNode createShotogatanaAirComboNode(AnimationManager.AnimationAccessor<? extends AttackAnimation> animation){
        ComboNode node = ComboNode.createNode(animation);

        // Defer the addTimeEvent call until animation.get() is non-null
        DEFERRED_SETUP.add(() -> {
            AttackAnimation anim = animation.get();
            float recovery = anim.phases[anim.phases.length - 1].end;

            ((AttackAnimation)anim).addProperty(
                    AnimationProperty.AttackAnimationProperty.NO_GRAVITY_TIME,
                    TimePairList.create(new float[]{0.1F, recovery})
            );
            return null;
        });

        return node;
    }
}
