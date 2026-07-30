package net.kenji.epic_fight_elementals.network;


import net.kenji.epic_fight_elementals.api.ElementalSpellHolder;
import net.kenji.epic_fight_elementals.capabilities.EFECapabilities;
import net.kenji.epic_fight_elementals.capabilities.IElementalCapability;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record ClientSyncElementalPacket(ElementalSpellHolder holder, ItemStack stack, int forSlot) {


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
        var player = Minecraft.getInstance().player;
        if (player == null) return;


        if(packet.forSlot != -1) {
            var inv = player.getInventory();
            for (int slot = 0; slot < inv.items.size(); slot++) {
                ItemStack real = inv.items.get(slot);
                if (real.getItem() == packet.stack.getItem()) { // identity by item type only
                    IElementalCapability cap = EFECapabilities.getElementalCapability(real);
                    if (cap != null) cap.setHolder(packet.holder());
                }
            }
        }
        else{
            IElementalCapability cap = EFECapabilities.getElementalCapability(packet.stack);
            if (cap != null)
                cap.setHolder(packet.holder());
        }
    }
}