package net.kenji.epic_fight_elementals.gameasset;

import com.hm.efn.gameasset.animations.EFNTachiAnimations;
import net.kenji.invincible_extended_weapon_cap_lib.api.ExtendedSkillWeaponCapability;
import net.minecraft.world.item.Item;
import yesman.epicfight.api.animation.LivingMotions;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.gameasset.ColliderPreset;
import yesman.epicfight.gameasset.EpicFightSounds;
import yesman.epicfight.world.capabilities.item.CapabilityItem;

import java.util.function.Function;

public class EFEWeaponCapabilityPresets {

    public static final Function<Item, CapabilityItem.Builder> ELEMENTAL_TACHI = (item) -> {
        ExtendedSkillWeaponCapability.Builder builder = (ExtendedSkillWeaponCapability.Builder)ExtendedSkillWeaponCapability.builder()
                .category(CapabilityItem.WeaponCategories.TACHI)
                .styleProvider((playerPatch) -> {
                            return CapabilityItem.Styles.TWO_HAND;
                        }
                )
                .hitSound(EpicFightSounds.BLADE_HIT.get())
                .collider(ColliderPreset.TACHI)
                .newStyleCombo(CapabilityItem.Styles.TWO_HAND,
                        Animations.SWORD_AUTO1,
                        Animations.SWORD_AUTO2,
                        Animations.SWORD_AUTO3,
                        Animations.SWORD_DASH, Animations.SWORD_AIR_SLASH)
                .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.IDLE, EFNTachiAnimations.NF_TACHI_IDLE)
                .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.WALK, EFNTachiAnimations.NF_TACHI_WALK)
                .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.RUN, EFNTachiAnimations.NF_TACHI_RUN)
                .livingMotionModifier(CapabilityItem.Styles.TWO_HAND, LivingMotions.BLOCK, Animations.LONGSWORD_GUARD)
                .innateSkill(CapabilityItem.Styles.TWO_HAND, (itemstack) -> EpicFightElementalsSkills.ELEMENTAL_TACHI_COMBOS);
        builder.extendedInnateSkill((stack -> EpicFightElementalsSkills.ELEMENTAL_SKILL));
        return builder;
    };

}
