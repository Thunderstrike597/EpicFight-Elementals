package net.kenji.epic_fight_elementals.item.custom;

import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.magic.SpellSelectionManager;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import net.kenji.epic_fight_elementals.api.ElementalProperties;
import net.kenji.epic_fight_elementals.api.SpellAttackType;
import net.kenji.epic_fight_elementals.capabilities.EFECapabilities;
import net.kenji.epic_fight_elementals.capabilities.ElementalCapabilityProvider;
import net.kenji.epic_fight_elementals.capabilities.IElementalCapability;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.MeleeElementalSpell;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.RangedElementalSpell;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import org.jline.utils.Log;
import yesman.epicfight.api.animation.AnimationPlayer;
import yesman.epicfight.api.animation.types.AttackAnimation;
import yesman.epicfight.api.animation.types.DynamicAnimation;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.item.WeaponItem;

import javax.annotation.Nullable;
import java.util.*;


public class AbstractElementalWeapon extends WeaponItem {
    public Map<ItemStack, Integer> cooldownMap = new HashMap<>();
    private final Set<AttackAnimation> attackAnimationCache = new HashSet<>();

    public ElementalProperties getElementalProperties(ItemStack stack, SpellAttackType type){
        Optional<AbstractElementalSpell> elemental = getImbuedElemental(stack, type);

        return elemental.map(spell -> spell.elementalProperties).orElse(null);
    }

    public Optional<AbstractElementalSpell> getImbuedElemental(ItemStack stack, SpellAttackType type){
        IElementalCapability elemental = EFECapabilities.getElementalCapability(stack);
        if(elemental != null){
            return type == SpellAttackType.MELEE ? elemental.getImbuedElemental() : elemental.getImbuedRangedElemental();
        }
        return Optional.empty();
    }

    public void imbueElementOnItem(ItemStack stack, AbstractElementalSpell elementalId){
        if(stack.getItem() != this){
            Log.info("Item Not AbstractElementalWeapon!");
            return;
        }
        IElementalCapability elemental = EFECapabilities.getElementalCapability(stack);
        if(elemental != null){
           elemental.setImbuedElemental(elementalId);
            Log.info("Imbued Spell!");
        }else {
            Log.info("Elemental Null!!");
        }
    }
    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return new ElementalCapabilityProvider();
    }

    public void imbueElementOnItem(ItemStack stack, String elementalId){
        if(stack.getItem() != this)return;
        IElementalCapability elemental = EFECapabilities.getElementalCapability(stack);
        if(elemental != null){
            elemental.setImbuedElemental(elementalId);
        }
    }


    public int getFullCooldown(ElementalProperties elementalProperties){
        if(elementalProperties == null)return 0;
       return (int)elementalProperties.castCooldownS * 20;
    }

    public AbstractElementalWeapon(Tier tier, Properties builder) {
        super(tier, 2, 0, builder);
    }

    public int getSpellCooldown(ItemStack itemStack){
        return cooldownMap.getOrDefault(itemStack, 0);
    }
    public void setSpellCooldown(ItemStack stack, int value){
        cooldownMap.put(stack, value);
    }

    public void tickCastCooldown(Player player, SpellAttackType type){
        if(getElementalProperties(player.getMainHandItem(), type) == null)return;
        ItemStack stack = player.getMainHandItem();
        if(!(stack.getItem() == this))return;
        int currentCooldown = cooldownMap.getOrDefault(stack, 0);

        if(currentCooldown > 0){
            currentCooldown--;
            cooldownMap.put(stack, currentCooldown);
        }
    }


    public void castAttackSpellInstantly(ServerPlayer player, SpellAttackType type){
        var elemental = getElementalProperties(player.getMainHandItem(), type);
        if(elemental == null){
            Log.info("Elemental Null!");
            return;
        }
        if(getImbuedElemental(player.getMainHandItem(), type).isPresent()){
            if(getImbuedElemental(player.getMainHandItem(), type).get() instanceof RangedElementalSpell rangedSpell){
                if(!rangedSpell.isAiming)
                    return;
            }
        }

        if(getSpellCooldown(player.getMainHandItem()) > 0) return;
        var spell = elemental.weaponSpell;
        int spellLevel = elemental.spellLevel;
        var magicData = MagicData.getPlayerMagicData(player);
        magicData.initiateCast(spell.get(), spellLevel, 0, CastSource.SWORD, SpellSelectionManager.MAINHAND);
        Log.info("Logging Cast! | Spell: " + spell.get().getSpellId());
        if(getFullCooldown(elemental) > 0){
            setSpellCooldown(player.getMainHandItem(), getFullCooldown(elemental));
        }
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
