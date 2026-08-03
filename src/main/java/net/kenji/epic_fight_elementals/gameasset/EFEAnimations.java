package net.kenji.epic_fight_elementals.gameasset;

import net.kenji.epic_fight_elementals.EpicFightElementals;
import yesman.epicfight.api.animation.AnimationManager;
import yesman.epicfight.api.animation.property.AnimationProperty;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.gameasset.Armatures;

public class EFEAnimations {
    public static void registerAnimations(AnimationManager.AnimationRegistryEvent event) {
        event.newBuilder(EpicFightElementals.MODID, EFEAnimations::build);
    }

    public static AnimationManager.AnimationAccessor<StaticAnimation> SPELL_CAST;

    private static void build(AnimationManager.AnimationBuilder builder) {
        SPELL_CAST = builder.nextAccessor("biped/skill/spell_cast", (accessor -> new StaticAnimation(0.145F, false, accessor, Armatures.BIPED).addProperty(AnimationProperty.StaticAnimationProperty.PLAY_SPEED_MODIFIER, (anim, entity, speed, f2, f3 ) -> speed * 1.25F)));

    }
}
