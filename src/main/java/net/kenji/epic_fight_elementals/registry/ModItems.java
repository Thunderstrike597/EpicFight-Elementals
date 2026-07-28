package net.kenji.epic_fight_elementals.registry;

import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.api.enums.RuneModifier;
import net.kenji.epic_fight_elementals.item.custom.AbstractRune;
import net.kenji.epic_fight_elementals.item.custom.BlankRune;
import net.kenji.epic_fight_elementals.item.custom.ElementalRune;
import net.kenji.epic_fight_elementals.item.custom.ModifierRune;
import net.kenji.epic_fight_elementals.item.custom.weapon.AbstractElementalWeapon;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, EpicFightElementals.MODID);

    public static final RegistryObject<Item> ELEMENTAL_TACHI = ITEMS.register("elemental_tachi", () -> new AbstractElementalWeapon("Elemental Tachi", Tiers.DIAMOND, new Item.Properties()));
    public static final RegistryObject<Item> BLANK_RUNE = ITEMS.register("blank_rune", () -> new BlankRune("Blank Rune", new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> ELEMENTAL_RUNE = ITEMS.register("elemental_rune", () -> new ElementalRune("Elemental Rune", new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> REBIRTH_RUNE = ITEMS.register("rebirth_rune", () -> new AbstractRune("Rebirth Rune", new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> MELEE_RUNE = ITEMS.register("melee_rune", () -> new ModifierRune("Rune Of Melee", new Item.Properties().stacksTo(16), RuneModifier.MELEE));
    public static final RegistryObject<Item> RANGED_RUNE = ITEMS.register("ranged_rune", () -> new ModifierRune("Rune Of Ranged", new Item.Properties().stacksTo(16), RuneModifier.RANGED));


    public static void register(IEventBus eventBus){
        ITEMS.register(eventBus);
    }
}
