package net.kenji.epic_fight_elementals.gameasset.skills;

import net.kenji.epic_fight_elementals.api.ElementalSpellHolder;
import net.kenji.epic_fight_elementals.capabilities.EFECapabilities;
import net.kenji.epic_fight_elementals.capabilities.IElementalCapability;
import net.kenji.epic_fight_elementals.gameasset.EFEAnimations;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.kenji.invincible_extended_weapon_cap_lib.api.skill.HybridSkill;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import yesman.epicfight.api.animation.AnimationPlayer;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.gameasset.EpicFightSkills;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillBuilder;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

public class ElementalInnateSkill extends HybridSkill {

    boolean isSpellQued;
    ElementalSpellHolder.Holder elementalSpellHolder = null;
    ItemStack heldStack = null;

    public ElementalInnateSkill(SkillBuilder<? extends Skill> builder, String displayName, float stackChargeTime) {
        super(builder, displayName, stackChargeTime);
        this.maxDuration = 10;
        this.consumption = 2;
        this.maxStackSize = 3;
    }

    @Override
    public ResourceLocation getSkillTexture() {
        return EpicFightSkills.RUSHING_TEMPO.getSkillTexture();
    }

    public void setSpellQued(boolean spellQued, ElementalSpellHolder.Holder holder, ItemStack heldStack) {
        isSpellQued = spellQued;
        elementalSpellHolder = holder;
        this.heldStack = heldStack;
    }

    @Override
    public boolean canHoldInnate() {
        return true;
    }

    @Override
    public boolean canExecute(SkillContainer container) {
        return true;
    }

    @Override
    public boolean isExecutableState(PlayerPatch<?> executor) {
        return true;
    }

    @Override
    public boolean checkExecuteCondition(SkillContainer container) {
        return true;
    }

    @Override
    public void updateContainer(SkillContainer container) {
        super.updateContainer(container);
        if(isSpellQued){
            manageQuedSpell(container);
        }

    }

    @Override
    public void executeOnServer(SkillContainer container, FriendlyByteBuf args) {
        super.executeOnServer(container, args);
        PlayerPatch<?> executor = container.getExecutor();
        if(executor == null)return;
        ItemStack mainHandStack = executor.getOriginal().getMainHandItem();
        IElementalCapability elementalCapability = EFECapabilities.getElementalCapability(mainHandStack);
        if(elementalCapability == null) return;
        ElementalSpellHolder.Holder holder = elementalCapability.getElementalHolder().getCurrentHolder();

        if(holder != null){
            if(holder.getSkillSpell() != null){
                executor.playAnimationSynchronized(EFEAnimations.SPELL_CAST, 0.2F);
                setSpellQued(true, holder, mainHandStack);
            }
        }
    }

    void manageQuedSpell(SkillContainer container){
        if(container.getExecutor().getOriginal().level().isClientSide())return;

        AnimationPlayer animationPlayer = container.getExecutor().getServerAnimator().animationPlayer;
        if(animationPlayer.getAnimation() == null) return;
        AssetAccessor<? extends StaticAnimation> anim = animationPlayer.getAnimation().get().getRealAnimation();
        if(anim.get() == EFEAnimations.SPELL_CAST.get()){
            if(animationPlayer.getElapsedTime() >= anim.get().getTotalTime() / 1.9225F){
                if(elementalSpellHolder != null && this.heldStack != null) {
                    this.elementalSpellHolder.getSkillSpell().castSpell(container.getExecutor().getOriginal(), heldStack);
                    this.spawnEffects(container.getExecutor(), this.elementalSpellHolder.getSkillSpell());


                    this.setSpellQued(false, null, null);
                }
            }
        }
    }


    void spawnEffects(PlayerPatch<?> playerPatch, AbstractElementalSpell spell) {
        SimpleParticleType particleType = spell.elementalProperties.elementType.getParticleType();
        SoundEvent sound = spell.elementalProperties.elementType.getSound();
        if (playerPatch.getOriginal().level() instanceof ServerLevel serverLevel) {
            var position = playerPatch.getOriginal().position();
            var forward = playerPatch.getOriginal().getForward();
            double newX = position.x + (forward.x * 1.5F);
            double newZ = position.z + (forward.z * 2.5F);
            serverLevel.sendParticles(particleType, newX, playerPatch.getOriginal().position().y + 1.5, newZ, 45, 0.5F, 0.5F, 0.5F, 0.2);
            float randomPitch = Mth.randomBetween(playerPatch.getOriginal().getRandom(), 0.9F, 1.1F);
            serverLevel.playSound(null, playerPatch.getOriginal().blockPosition(), sound, SoundSource.PLAYERS, 1F, randomPitch);
        }
    }


}
