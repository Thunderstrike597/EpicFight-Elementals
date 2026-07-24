package net.kenji.epic_fight_elementals.gameasset.spells;

import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.api.ElementalProperties;
import net.kenji.epic_fight_elementals.api.SpellAttackType;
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


    public static final RegistryObject<AbstractElementalSpell> FIRE_ELEMENTAL;
    public static final RegistryObject<AbstractElementalSpell> FIRE_ELEMENTAL_RANGED;



    private static RegistryObject<AbstractElementalSpell> registerSpell(AbstractElementalSpell spell) {
        return SPELLS.register(spell.getElementalName(), () -> spell);
    }


    static {
        SPELLS = DeferredRegister.create(SPELL_REGISTRY_KEY, EpicFightElementals.MODID);
        REGISTRY = SPELLS.makeRegistry(() -> (new RegistryBuilder()).hasTags().disableSaving().disableOverrides());

        FIRE_ELEMENTAL = registerSpell(new MeleeElementalSpell(ElementalProperties.of(
                "fire_elemental", SpellRegistry.FLAMING_STRIKE_SPELL
        ).build()));
        FIRE_ELEMENTAL_RANGED = registerSpell(new RangedElementalSpell(ElementalProperties.of(
                "fire_elemental_ranged", SpellRegistry.FIREBOLT_SPELL
        ).build()));
    }
    public static void register(IEventBus modEventBus) {
        SPELLS.register(modEventBus);
    }
}
