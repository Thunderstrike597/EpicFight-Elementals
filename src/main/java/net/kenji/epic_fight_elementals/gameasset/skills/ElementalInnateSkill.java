package net.kenji.epic_fight_elementals.gameasset.skills;

import net.kenji.epic_fight_elementals.api.ElementalSpellHolder;
import net.kenji.epic_fight_elementals.capabilities.EFECapabilities;
import net.kenji.epic_fight_elementals.capabilities.IElementalCapability;
import net.kenji.invincible_extended_weapon_cap_lib.api.skill.HybridSkill;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillBuilder;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

public class ElementalInnateSkill extends HybridSkill {

    public ElementalInnateSkill(SkillBuilder<? extends Skill> builder, String displayName, float stackChargeTime) {
        super(builder, displayName, stackChargeTime);
        this.maxDuration = 10;
        this.consumption = 2;
        this.maxStackSize = 3;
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
    public void executeOnServer(SkillContainer container, FriendlyByteBuf args) {
        super.executeOnServer(container, args);
        Player executor = container.getExecutor().getOriginal();
        ItemStack mainHandStack = executor.getMainHandItem();
        IElementalCapability elementalCapability = EFECapabilities.getElementalCapability(mainHandStack);
        if(elementalCapability == null) return;
        ElementalSpellHolder.Holder holder = elementalCapability.getElementalHolder().getCurrentHolder();

        if(holder != null){
            if(holder.getRangedSpell() != null){
                //holder.getRangedSpell().castSpell(executor, mainHandStack);
            }
        }
    }
}
