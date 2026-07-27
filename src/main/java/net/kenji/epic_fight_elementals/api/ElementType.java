package net.kenji.epic_fight_elementals.api;

import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import yesman.epicfight.api.utils.ExtendableEnum;
import yesman.epicfight.api.utils.ExtendableEnumManager;

public interface ElementType extends ExtendableEnum {
    ExtendableEnumManager<ElementType> ENUM_MANAGER = new ExtendableEnumManager<>("element_type");
    String  getDisplayName();
    Component getFormattedDisplayName();
    int getTooltipColor();
    ResourceLocation getTrailLoc();
    SimpleParticleType getParticleType();
    SoundEvent getSound();
}
