package net.kenji.epic_fight_elementals.network;


import net.kenji.epic_fight_elementals.api.ElementalSpellHolder;
import net.kenji.epic_fight_elementals.capabilities.EFECapabilities;
import net.kenji.epic_fight_elementals.capabilities.IElementalCapability;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkEvent;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

import java.util.function.Supplier;

public record ClientSyncElementalPacket(ElementalSpellHolder holder) {

    // Encode: Write data to buffer
    public static void encode(ClientSyncElementalPacket packet, FriendlyByteBuf buf) {
        packet.holder.writeToBuf(buf);
    }

    // Decode: Read data from buffer
    public static ClientSyncElementalPacket decode(FriendlyByteBuf buf) {
        return ElementalSpellHolder.readFromBytes(buf);
    }

    // Handle: Process the packet on the receiving side
    public static void handle(ClientSyncElementalPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            if(ctx.get().getDirection().getReceptionSide().isClient()) {
                executeOnClient(packet);
            }
        });
        ctx.get().setPacketHandled(true);
    }
    @OnlyIn(Dist.CLIENT)
    private static void executeOnClient(ClientSyncElementalPacket packet){
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        PlayerPatch<?> playerPatch = EpicFightCapabilities.getEntityPatch(player, PlayerPatch.class);
        if(playerPatch == null) return;
        IElementalCapability elementalCapability = EFECapabilities.getElementalCapability(player.getMainHandItem());

        if(elementalCapability == null)return;

        elementalCapability.setHolder(packet.holder);
    }
}