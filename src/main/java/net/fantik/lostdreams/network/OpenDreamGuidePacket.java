package net.fantik.lostdreams.network;

import io.netty.buffer.ByteBuf;
import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.client.DreamMythologyScreen;
import net.fantik.lostdreams.item.DreamKnowledge;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record OpenDreamGuidePacket(int visited) implements CustomPacketPayload {
    public static final Type<OpenDreamGuidePacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "open_dream_guide"));
    public static final StreamCodec<ByteBuf, OpenDreamGuidePacket> CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, OpenDreamGuidePacket::visited, OpenDreamGuidePacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(OpenDreamGuidePacket packet, IPayloadContext context) {
        context.enqueueWork(() -> DreamMythologyScreen.open(new DreamKnowledge(packet.visited())));
    }
}
