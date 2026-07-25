package net.kenji.epic_fight_elementals.client.item_overrides;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import net.kenji.epic_fight_elementals.EpicFightElementals;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.geometry.IGeometryLoader;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jline.utils.Log;

public class WeaponGeometryLoader implements IGeometryLoader<WeaponGeometry> {
    @Override
    public WeaponGeometry read(JsonObject json, JsonDeserializationContext ctx) {
        ResourceLocation mainObj = ResourceLocation.parse(json.get("main_model").getAsString());
        ResourceLocation sheathObj = ResourceLocation.parse(json.get("sheath_model").getAsString());
        ResourceLocation inSheathObj = ResourceLocation.parse(json.get("inSheath_model").getAsString());

        ResourceLocation guiTexture = json.has("gui_texture")
                ? ResourceLocation.parse(json.get("gui_texture").getAsString())
                : null;
        return new WeaponGeometry(mainObj, sheathObj, inSheathObj, guiTexture);
    }
    @Mod.EventBusSubscriber(modid = EpicFightElementals.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class Events {  // <-- add static
        @SubscribeEvent
        public static void onModelLoad(ModelEvent.RegisterGeometryLoaders event) {
            event.register("sheathable_weapon", new WeaponGeometryLoader());
            Log.info("Logged sheathable_weapon");
        }
    }
    
}