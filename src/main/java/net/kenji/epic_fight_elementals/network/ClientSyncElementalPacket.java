package net.kenji.epic_fight_elementals.network;


import net.kenji.epic_fight_elementals.api.ElementalSpellHolder;
import net.kenji.epic_fight_elementals.capabilities.EFECapabilities;
import net.kenji.epic_fight_elementals.capabilities.IElementalCapability;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record ClientSyncElementalPacket(ElementalSpellHolder holder, ItemStack stack) {

    // Encode: Write data to buffer
    public static void encode(ClientSyncElementalPacket packet, FriendlyByteBuf buf) {
        packet.holder.writeToBuf(packet, buf);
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
        IElementalCapability elementalCapability = EFECapabilities.getElementalCapability(packet.stack);

        if(elementalCapability == null)return;

        elementalCapability.setHolder(packet.holder);
    }
}