package net.kenji.epic_fight_elementals.gameasset.spells;

import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.api.ElementalProperties;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.ElementalSpell;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryBuilder;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class ElementalSpellRegistry {

    public static final ResourceKey<Registry<ElementalSpell>> SPELL_REGISTRY_KEY = ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(EpicFightElementals.MODID, "elementals"));
    private static final DeferredRegister<ElementalSpell> SPELLS;
    public static final Supplier<IForgeRegistry<ElementalSpell>> REGISTRY;


    public static final RegistryObject<ElementalSpell> FIRE_ELEMENTAL;



    private static RegistryObject<ElementalSpell> registerSpell(ElementalSpell spell) {
        return SPELLS.register(spell.getElementalName(), () -> spell);
    }



    static {
        SPELLS = DeferredRegister.create(SPELL_REGISTRY_KEY, EpicFightElementals.MODID);
        REGISTRY = SPELLS.makeRegistry(() -> (new RegistryBuilder()).hasTags().disableSaving().disableOverrides());

        FIRE_ELEMENTAL = registerSpell(new ElementalSpell(ElementalProperties.of(
                "fire_elemental", SpellRegistry.FLAMING_STRIKE_SPELL
        ).build()));

    }
}
