package net.kenji.epic_fight_elementals.api;

import net.kenji.epic_fight_elementals.api.enums.SpellAttackType;
import net.kenji.epic_fight_elementals.capabilities.IElementalCapability;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.RangedElementalSpell;
import net.minecraft.server.level.ServerPlayer;
import yesman.epicfight.api.animation.AnimationPlayer;
import yesman.epicfight.api.animation.types.AttackAnimation;
import yesman.epicfight.api.animation.types.DynamicAnimation;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

import java.util.HashSet;
import java.util.Set;

public class ElementalActionManager {
    protected final Set<AttackAnimation> attackAnimationCache = new HashSet<>();
    protected final IElementalCapability elementalCapability;

    public ElementalActionManager(IElementalCapability cap){
        this.elementalCapability = cap;
    }

    public void tickAttackAnimation(ServerPlayer player) {
        PlayerPatch<?> patch = EpicFightCapabilities.getPlayerPatch(player);
        if (patch == null) return;

        AnimationPlayer animPlayer = patch.getAnimator().getPlayerFor(null);
        if (animPlayer == null) return;
        if (animPlayer.getAnimation() == null) return;
        DynamicAnimation dynamicAnimation = animPlayer.getAnimation().get();
        if (dynamicAnimation.getRealAnimation().get() instanceof AttackAnimation attackAnim) {
            // remove any stale entries from previous anims (not the current one)
            attackAnimationCache.removeIf(a -> a != attackAnim);

            float time = patch.getAnimator().getPlayerFor(null).getElapsedTime();
            if (time >= (attackAnim.phases[0].contact + attackAnim.phases[0].start) * 0.5
                    && time < attackAnim.phases[0].recovery) {
                if (!attackAnimationCache.contains(attackAnim)) {
                    attackAnimationCache.add(attackAnim);
                    this.castAttackSpellInstantly(player, SpellAttackType.RANGED);
                }
            }
        }
    }
    public void castAttackSpellInstantly(ServerPlayer player, SpellAttackType type) {


        var elemental = elementalCapability.getImbuedElemental(player.getMainHandItem(), type);
        if(elemental.isEmpty())
            return;

        if(elementalCapability.getImbuedElemental(player.getMainHandItem(), type).isPresent()){
            if(elementalCapability.getImbuedElemental(player.getMainHandItem(), type).get() instanceof RangedElementalSpell rangedSpell){
                if(!rangedSpell.isAiming)
                    return;
            }
        }

        if(elemental.get().getSpellCooldown(player.getMainHandItem()) > 0) return;

        elemental.get().castSpell(player, player.getMainHandItem());
        elementalCapability.setLastUsedSpell(elemental.get());
    }
}
