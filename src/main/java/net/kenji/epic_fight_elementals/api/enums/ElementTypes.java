package net.kenji.epic_fight_elementals.api.enums;

import com.hm.efn.EFN;
import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.api.ElementType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;

public enum ElementTypes implements ElementType {
    NONE(ResourceLocation.fromNamespaceAndPath("efn", "textures/trail/broad_blade.png"), ParticleTypes.SMOKE),
    FIRE(ResourceLocation.fromNamespaceAndPath(EpicFightElementals.MODID, "textures/trail/fire_long.png"), ParticleTypes.FLAME),
    ICE(ResourceLocation.fromNamespaceAndPath(EFN.MODID, "textures/trail/power7.png"), ParticleTypes.SNOWFLAKE),
    LIGHTNING(ResourceLocation.fromNamespaceAndPath(EFN.MODID, "textures/trail/hf1.png"), ParticleTypes.ELECTRIC_SPARK);

    final ResourceLocation trailLoc;
    final SimpleParticleType particleType;
    final int id;

    ElementTypes(ResourceLocation trailLoc,SimpleParticleType particleType){
        this.trailLoc = trailLoc;
        this.particleType = particleType;
        this.id = ElementTypes.ENUM_MANAGER.assign(this);
    }
    @Override
    public ResourceLocation getTrailLoc(){
        return trailLoc;
    }

    @Override
    public SimpleParticleType getParticleType() {
        return this.particleType;
    }

    @Override
    public int universalOrdinal() {
        return id;
    }
}
