package net.kenji.epic_fight_elementals.item;

import com.hm.efn.skill.weapon_innate.BloodlustInnate;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.api.ElementalProperties;
import net.kenji.epic_fight_elementals.item.custom.AbstractElementalWeapon;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, EpicFightElementals.MODID);

    public static final RegistryObject<Item> FIRE_TACHI = ITEMS.register("fire_tachi", () -> new AbstractElementalWeapon(Tiers.DIAMOND, new Item.Properties()));

    public static void register(IEventBus eventBus){
        ITEMS.register(eventBus);
    }
}
