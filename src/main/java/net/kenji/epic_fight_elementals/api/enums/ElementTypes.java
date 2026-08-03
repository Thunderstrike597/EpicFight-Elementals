package net.kenji.epic_fight_elementals.api.enums;

import com.hm.efn.EFN;
import io.redspace.ironsspellbooks.registries.ParticleRegistry;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.kenji.epic_fight_elementals.api.ElementType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

import java.awt.*;
import java.util.function.Supplier;

public enum ElementTypes implements ElementType {
    NONE("NONE", ResourceLocation.fromNamespaceAndPath("efn", "textures/trail/broad_blade.png"),() -> ParticleTypes.ENCHANT, () -> SoundEvents.ENCHANTMENT_TABLE_USE, Color.darkGray.getRGB()),
    FIRE("Fire", ResourceLocation.fromNamespaceAndPath(EpicFightElementals.MODID, "textures/trail/fire_long.png"), () -> ParticleTypes.FLAME, () -> SoundRegistry.FIRE_CAST.get(), Color.ORANGE.getRGB()),
    ICE("Ice", ResourceLocation.fromNamespaceAndPath(EFN.MODID, "textures/trail/power7.png"), ParticleRegistry.SNOWFLAKE_PARTICLE,() -> SoundRegistry.ICE_CAST.get(), Color.CYAN.getRGB()),
    LIGHTNING("Lightning", ResourceLocation.fromNamespaceAndPath(EFN.MODID, "textures/trail/hf1.png"), ParticleRegistry.ELECTRICITY_PARTICLE, () -> SoundRegistry.LIGHTNING_LANCE_CAST.get(), Color.BLUE.getRGB());

    final String displayName;
    final ResourceLocation trailLoc;
    final Supplier<SimpleParticleType> particleType;
    final Supplier<SoundEvent> soundEvent;
    final int tooltipColor;
    final int id;

    ElementTypes(String displayName, ResourceLocation trailLoc, Supplier<SimpleParticleType> particleType, Supplier<SoundEvent> soundEvent, int tooltipColor){
        this.displayName = displayName;
        this.trailLoc = trailLoc;
        this.particleType = particleType;
        this.soundEvent = soundEvent;
        this.tooltipColor = tooltipColor;
        this.id = ElementTypes.ENUM_MANAGER.assign(this);
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public Component getFormattedDisplayName() {
        return Component.literal("Elemental: ").append(Component.literal(getDisplayName()).withStyle(Style.EMPTY.withColor(getTooltipColor())));
    }

    @Override
    public int getTooltipColor() {
        return tooltipColor;
    }

    @Override
    public ResourceLocation getTrailLoc(){
        return trailLoc;
    }

    @Override
    public SimpleParticleType getParticleType() {
        return particleType.get();
    }

    @Override
    public SoundEvent getSound() {
        return soundEvent.get();
    }

    @Override
    public int universalOrdinal() {
        return id;
    }
}
