package net.kenji.epic_fight_elementals.api.enums;

import com.hm.efn.EFN;
import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.api.ElementType;
import net.minecraft.resources.ResourceLocation;

public enum ElementTypes implements ElementType {
    NONE(ResourceLocation.fromNamespaceAndPath("efn", "textures/trail/broad_blade.png")),
    FIRE(ResourceLocation.fromNamespaceAndPath(EpicFightElementals.MODID, "textures/trail/fire_long.png")),
    ICE(ResourceLocation.fromNamespaceAndPath(EFN.MODID, "textures/trail/power7.png")),
    LIGHTNING(ResourceLocation.fromNamespaceAndPath(EFN.MODID, "textures/trail/hf1.png"));

    final ResourceLocation trailLoc;
    final int id;

    ElementTypes(ResourceLocation trailLoc){
        this.trailLoc = trailLoc;

        this.id = ElementTypes.ENUM_MANAGER.assign(this);
    }
    @Override
    public ResourceLocation getTrailLoc(){
        return trailLoc;
    }

    @Override
    public int universalOrdinal() {
        return id;
    }
}
