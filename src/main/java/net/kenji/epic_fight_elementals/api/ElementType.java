package net.kenji.epic_fight_elementals.api;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.resources.ResourceLocation;
import yesman.epicfight.api.utils.ExtendableEnum;
import yesman.epicfight.api.utils.ExtendableEnumManager;

public interface ElementType extends ExtendableEnum {
    ExtendableEnumManager<ElementType> ENUM_MANAGER = new ExtendableEnumManager<>("element_type");
    ResourceLocation getTrailLoc();
    ParticleType<?> getParticleType();
}
