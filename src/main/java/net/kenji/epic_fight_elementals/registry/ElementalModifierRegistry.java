package net.kenji.epic_fight_elementals.registry;

import com.mojang.datafixers.util.Pair;
import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.api.AbstractElementalSpellModifier;
import net.kenji.epic_fight_elementals.api.elemental_spell_modifier.MultiElementModifier;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryBuilder;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class ElementalModifierRegistry {

    public static final ResourceKey<Registry<AbstractElementalSpellModifier>> MODIFIER_REGISTRY_KEY = ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(EpicFightElementals.MODID, "elemental_modifiers"));
    private static final DeferredRegister<AbstractElementalSpellModifier> MODIFIERS;
    public static final Supplier<IForgeRegistry<AbstractElementalSpellModifier>> REGISTRY;


    public static final RegistryObject<AbstractElementalSpellModifier> MULTI_ELEMENT;



    private static RegistryObject<AbstractElementalSpellModifier> registerModifier(AbstractElementalSpellModifier spell) {
        return MODIFIERS.register(spell.getIdentifier(), () -> spell);
    }

    public static AbstractElementalSpellModifier getSpellFromRegistryName(String name){
        for(AbstractElementalSpellModifier spell : REGISTRY.get().getValues()){
            if(spell.getIdentifier().equals(name)){
                return spell;
            }
        }
        return null;
    }


    static {
        MODIFIERS = DeferredRegister.create(MODIFIER_REGISTRY_KEY, EpicFightElementals.MODID);
        REGISTRY = MODIFIERS.makeRegistry(() -> (new RegistryBuilder()).hasTags().disableSaving().disableOverrides());

        MULTI_ELEMENT = registerModifier(new MultiElementModifier("mult_elements", "Multi Elements"));

    }

    public static Pair<String, String> createPair(String name, String displayName){
        return new Pair<>(name, displayName);
    }

    public static void register(IEventBus modEventBus) {
        MODIFIERS.register(modEventBus);
    }
}
