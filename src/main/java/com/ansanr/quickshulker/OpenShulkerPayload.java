package com.ansanr.quickshulker;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** 客户端 → 服务端：请求打开背包第 slot 格的潜影盒。 */
public record OpenShulkerPayload(int slot) implements CustomPacketPayload {

    public static final Identifier ID = Identifier.fromNamespaceAndPath(SanrQuickShulker.MOD_ID, "open");
    public static final Type<OpenShulkerPayload> TYPE = new Type<>(ID);

    public static final StreamCodec<FriendlyByteBuf, OpenShulkerPayload> CODEC = StreamCodec.of(
            (buf, payload) -> buf.writeVarInt(payload.slot()),
            buf -> new OpenShulkerPayload(buf.readVarInt()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void registerServer() {
        PayloadTypeRegistry.serverboundPlay().register(TYPE, CODEC);
        PayloadTypeRegistry.clientboundPlay().register(TYPE, CODEC);
    }
}
