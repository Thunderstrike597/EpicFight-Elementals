package net.kenji.epic_fight_elementals.item.custom;

import net.kenji.epic_fight_elementals.api.ElementalProperties;
import net.kenji.epic_fight_elementals.api.ElementalSpellHolder;
import net.kenji.epic_fight_elementals.api.enums.SpellAttackType;
import net.kenji.epic_fight_elementals.capabilities.EFECapabilities;
import net.kenji.epic_fight_elementals.capabilities.ElementalCapabilityProvider;
import net.kenji.epic_fight_elementals.capabilities.IElementalCapability;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.RangedElementalSpell;
import net.kenji.epic_fight_elementals.network.ClientSyncElementalPacket;
import net.kenji.epic_fight_elementals.network.EFEPacketHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import yesman.epicfight.api.animation.AnimationPlayer;
import yesman.epicfight.api.animation.types.AttackAnimation;
import yesman.epicfight.api.animation.types.DynamicAnimation;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.item.WeaponItem;

import javax.annotation.Nullable;
import java.util.*;


public class AbstractElementalWeapon extends WeaponItem {
    protected final Set<AttackAnimation> attackAnimationCache = new HashSet<>();
    protected boolean wasSelected = false;

    public ElementalProperties getElementalProperties(ItemStack stack, SpellAttackType type) {
        Optional<? extends AbstractElementalSpell> elemental = getImbuedElemental(stack, type);

        return elemental.map(spell -> spell.elementalProperties).orElse(null);
    }

    public Optional<? extends AbstractElementalSpell> getImbuedElemental(ItemStack stack, SpellAttackType type) {
        IElementalCapability elemental = EFECapabilities.getElementalCapability(stack);
        if (elemental != null) {
            return type == SpellAttackType.MELEE ? elemental.getElementalHolder().getStrikeSpell() :  elemental.getElementalHolder().getRangedSpell();
        }
        return Optional.empty();
    }

    public void imbueElementOnItem(ItemStack stack, ServerPlayer serverPlayer, AbstractElementalSpell elementalId, boolean force) {
        if (stack.getItem() != this)
            return;

        IElementalCapability elemental = EFECapabilities.getElementalCapability(stack);
        if (elemental != null) {
            elemental.setImbuedElemental(serverPlayer, elementalId, force);
        }
    }

    public void updateElemental(ServerPlayer serverPlayer, ElementalSpellHolder holder){
        EFEPacketHandler.sendToPlayer(new ClientSyncElementalPacket(holder), serverPlayer);
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return new ElementalCapabilityProvider();
    }

    public void imbueElementOnItem(ServerPlayer serverPlayer, ItemStack stack, String elementalId, boolean force) {
        if (stack.getItem() != this) return;
        IElementalCapability elemental = EFECapabilities.getElementalCapability(stack);
        if (elemental != null) {
            elemental.setImbuedElemental(serverPlayer, elementalId, force);
        }
    }


    public AbstractElementalWeapon(Tier tier, Properties builder) {
        super(tier, 2, 0, builder);
    }


    public void tick(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() != this) return;
        Optional<? extends AbstractElementalSpell> spell = getImbuedElemental(player.getMainHandItem(), SpellAttackType.MELEE);
        Optional<? extends AbstractElementalSpell> rangedSpell = getImbuedElemental(player.getMainHandItem(), SpellAttackType.RANGED);

        spell.ifPresent(abstractElementalSpell -> abstractElementalSpell.tick(player, stack));
        rangedSpell.ifPresent(abstractElementalSpell -> abstractElementalSpell.tick(player, stack));
        this.tickAttackAnimation(player);

    }

    @Override
    public void inventoryTick(ItemStack pStack, Level pLevel, Entity pEntity, int pSlotId, boolean pIsSelected) {
        super.inventoryTick(pStack, pLevel, pEntity, pSlotId, pIsSelected);
        if(!(pEntity instanceof ServerPlayer serverPlayer)) return;
        if(!wasSelected && pIsSelected){
            onWeaponChanged(serverPlayer, pStack);
            wasSelected = true;
        }else if(!pIsSelected){
            wasSelected = false;
        }
    }

    public void onWeaponChanged(ServerPlayer serverPlayer, ItemStack stack){
        if(stack.getItem() != this) return;
        IElementalCapability elementalCapability = EFECapabilities.getElementalCapability(stack);
        if(elementalCapability == null)return;
        ElementalSpellHolder holder = elementalCapability.getElementalHolder();
        updateElemental(serverPlayer, holder);
    }


    public void castAttackSpellInstantly(ServerPlayer player, SpellAttackType type){
        var elemental = getImbuedElemental(player.getMainHandItem(), type);
        if(elemental.isEmpty())
            return;

        if(getImbuedElemental(player.getMainHandItem(), type).isPresent()){
            if(getImbuedElemental(player.getMainHandItem(), type).get() instanceof RangedElementalSpell rangedSpell){
                if(!rangedSpell.isAiming)
                    return;
            }
        }

        if(elemental.get().getSpellCooldown(player.getMainHandItem()) > 0) return;
        elemental.get().castSpell(player, player.getMainHandItem());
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
}
