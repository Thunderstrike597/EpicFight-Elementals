package net.kenji.epic_fight_elementals.gameasset.spells;

import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.api.enums.ElementTypes;
import net.kenji.epic_fight_elementals.api.ElementalProperties;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.MeleeElementalSpell;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.RangedElementalSpell;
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
    public static final RegistryObject<AbstractElementalSpell> ELECTRIC_SLASH;

    public static final RegistryObject<AbstractElementalSpell> FIRE_BOLT;
    public static final RegistryObject<AbstractElementalSpell> LIGHTNING_BOLT;



    private static RegistryObject<AbstractElementalSpell> registerSpell(AbstractElementalSpell spell) {
        return SPELLS.register(spell.getElementalName(), () -> spell);
    }

    public static AbstractElementalSpell getSpellFromRegistryName(String name){
        for(AbstractElementalSpell spell : REGISTRY.get().getValues()){
            if(spell.getElementalName().equals(name)){
                return spell;
            }
        }
        return null;
    }


    static {
        SPELLS = DeferredRegister.create(SPELL_REGISTRY_KEY, EpicFightElementals.MODID);
        REGISTRY = SPELLS.makeRegistry(() -> (new RegistryBuilder()).hasTags().disableSaving().disableOverrides());

        FIRE_SLASH = registerSpell(new MeleeElementalSpell(ElementalProperties.of(
                "fire_slash", SpellRegistry.FLAMING_STRIKE_SPELL, ElementTypes.FIRE
        ).build()));
        FIRE_BOLT = registerSpell(new RangedElementalSpell(ElementalProperties.of(
                "fire_bolt", SpellRegistry.FIREBOLT_SPELL, ElementTypes.FIRE
        ).build()));
        ELECTRIC_SLASH = registerSpell(new MeleeElementalSpell(ElementalProperties.of(
                "lightning_slash", SpellRegistry.SHOCKWAVE_SPELL, ElementTypes.LIGHTNING
        ).build()));
        LIGHTNING_BOLT = registerSpell(new RangedElementalSpell(ElementalProperties.of(
                "lightning_bolt", SpellRegistry.LIGHTNING_LANCE_SPELL, ElementTypes.LIGHTNING
        ).build()));

    }
    public static void register(IEventBus modEventBus) {
        SPELLS.register(modEventBus);
    }
}
