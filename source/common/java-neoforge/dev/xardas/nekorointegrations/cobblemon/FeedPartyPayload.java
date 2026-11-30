package dev.xardas.nekorointegrations.cobblemon;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client to server: the "Feed a Pokemon" key was pressed with Cobblemon food in this hand. */
public record FeedPartyPayload(boolean offhand) implements CustomPacketPayload {
    public static final Type<FeedPartyPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("nekorointegrations", "feed_party"));
    public static final StreamCodec<FriendlyByteBuf, FeedPartyPayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.BOOL, FeedPartyPayload::offhand, FeedPartyPayload::new);

    @Override
    public Type<FeedPartyPayload> type() {
        return TYPE;
    }
}
