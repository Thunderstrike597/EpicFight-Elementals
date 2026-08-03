package net.kenji.epic_fight_elementals.registry;

import com.mojang.datafixers.util.Pair;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.api.ElementalProperties;
import net.kenji.epic_fight_elementals.api.enums.ElementTypes;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.MeleeElementalSpell;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.RangedElementalSpell;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.SkillElementalSpell;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryBuilder;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class ElementalSpellRegistry {

    public static final ResourceKey<Registry<AbstractElementalSpell>> SPELL_REGISTRY_KEY = ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(EpicFightElementals.MODID, "elementals"));
    private static final DeferredRegister<AbstractElementalSpell> SPELLS;
    public static final Supplier<IForgeRegistry<AbstractElementalSpell>> REGISTRY;

    public static final RegistryObject<AbstractElementalSpell> FIRE_SLASH;
    public static final RegistryObject<AbstractElementalSpell> FIRE_BOLT;
    public static final RegistryObject<AbstractElementalSpell> FIRE_BALL;
    public static final RegistryObject<AbstractElementalSpell> FIRE_WALL;


    public static final RegistryObject<AbstractElementalSpell> ICE_SLASH;
    public static final RegistryObject<AbstractElementalSpell> ICE_BOLT;
    public static final RegistryObject<AbstractElementalSpell> ICE_SPIKES;

    public static final RegistryObject<AbstractElementalSpell> ELECTRIC_SLASH;
    public static final RegistryObject<AbstractElementalSpell> LIGHTNING_BOLT;
    public static final RegistryObject<AbstractElementalSpell> LIGHTNING_STRIKE;
    public static final RegistryObject<AbstractElementalSpell> LIGHTNING_BALL;




    private static RegistryObject<AbstractElementalSpell> registerSpell(AbstractElementalSpell spell) {
        return SPELLS.register(spell.getElementalId(), () -> spell);
    }

    public static AbstractElementalSpell getSpellFromRegistryName(String name){
        for(AbstractElementalSpell spell : REGISTRY.get().getValues()){
            if(spell.getElementalId().equals(name)){
                return spell;
            }
        }
        return null;
    }


    static {
        SPELLS = DeferredRegister.create(SPELL_REGISTRY_KEY, EpicFightElementals.MODID);
        REGISTRY = SPELLS.makeRegistry(() -> (new RegistryBuilder()).hasTags().disableSaving().disableOverrides());

        FIRE_SLASH = registerSpell(new MeleeElementalSpell(ElementalProperties.of(
                createPair("fire_slash", "Fire Slash"), SpellRegistry.FLAMING_STRIKE_SPELL, ElementTypes.FIRE
        ).build()));
        FIRE_BOLT = registerSpell(new RangedElementalSpell(ElementalProperties.of(
                createPair("fire_bolt", "Fire Bolt"), SpellRegistry.FIREBOLT_SPELL, ElementTypes.FIRE
        ).build()));
        FIRE_BALL = registerSpell(new SkillElementalSpell(ElementalProperties.of(
                createPair("fire_ball", "Fire Ball"), SpellRegistry.FIREBALL_SPELL, ElementTypes.FIRE
        ).build()));
        FIRE_WALL = registerSpell(new SkillElementalSpell(ElementalProperties.of(
                createPair("fire_wall", "Fire Wall"), SpellRegistry.WALL_OF_FIRE_SPELL, ElementTypes.FIRE
        ).build()));
        ELECTRIC_SLASH = registerSpell(new MeleeElementalSpell(ElementalProperties.of(
                createPair("lightning_slash", "Lightning Slash"), SpellRegistry.SHOCKWAVE_SPELL, ElementTypes.LIGHTNING
        ).build()));
        LIGHTNING_BOLT = registerSpell(new RangedElementalSpell(ElementalProperties.of(
                createPair("lightning_bolt", "Lightning Bolt"), SpellRegistry.LIGHTNING_LANCE_SPELL, ElementTypes.LIGHTNING
        ).build()));
        LIGHTNING_STRIKE = registerSpell(new SkillElementalSpell(ElementalProperties.of(
                createPair("lightning_strike", "Lightning Strike"), SpellRegistry.LIGHTNING_BOLT_SPELL, ElementTypes.LIGHTNING
        ).build()));
        LIGHTNING_BALL = registerSpell(new SkillElementalSpell(ElementalProperties.of(
                createPair("lightning_ball", "Lightning Ball"), SpellRegistry.BALL_LIGHTNING_SPELL, ElementTypes.LIGHTNING
        ).build()));
        ICE_SLASH = registerSpell(new MeleeElementalSpell(ElementalProperties.of(
                createPair("frost_slash", "Frost Slash"), SpellRegistry.FROSTBITE_SPELL, ElementTypes.ICE
        ).build()));
        ICE_BOLT = registerSpell(new RangedElementalSpell(ElementalProperties.of(
                createPair("frost_bolt", "Frost Bolt"), SpellRegistry.ICICLE_SPELL, ElementTypes.ICE
        ).build()));
        ICE_SPIKES = registerSpell(new SkillElementalSpell(ElementalProperties.of(
                createPair("ice_spikes", "Ice Spikes"), SpellRegistry.ICE_SPIKES_SPELL, ElementTypes.ICE
        ).build()));
    }

    public static Pair<String, String> createPair(String name, String displayName){
        return new Pair<>(name, displayName);
    }

    public static void register(IEventBus modEventBus) {
        SPELLS.register(modEventBus);
    }
}
