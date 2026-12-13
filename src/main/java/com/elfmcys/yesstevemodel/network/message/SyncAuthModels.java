package com.elfmcys.yesstevemodel.network.message;

import com.elfmcys.yesstevemodel.capability.YsmCaps;
import com.google.common.collect.Sets;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.Set;
import com.elfmcys.yesstevemodel.YesSteveModel;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;

public class SyncAuthModels implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SyncAuthModels> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(YesSteveModel.MOD_ID, "sync_auth_models"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncAuthModels> CODEC = new StreamCodec<>() {
        @Override
        public void encode(RegistryFriendlyByteBuf buffer, SyncAuthModels message) {
            SyncAuthModels.encode(message, buffer);
        }

        @Override
        public SyncAuthModels decode(RegistryFriendlyByteBuf buffer) {
            return SyncAuthModels.decode(buffer);
        }
    };

    @Override
    public CustomPacketPayload.Type<SyncAuthModels> type() {
        return TYPE;
    }

    private final Set<ResourceLocation> authModels;

    public SyncAuthModels(Set<ResourceLocation> authModels) {
        this.authModels = authModels;
    }

    public static void encode(SyncAuthModels message, FriendlyByteBuf buf) {
        buf.writeVarInt(message.authModels.size());
        for (ResourceLocation modelId : message.authModels) {
            buf.writeResourceLocation(modelId);
        }
    }

    public static SyncAuthModels decode(FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        Set<ResourceLocation> tmp = Sets.newHashSet();
        for (int i = 0; i < size; i++) {
            tmp.add(buf.readResourceLocation());
        }
        return new SyncAuthModels(tmp);
    }

    public static void handle(SyncAuthModels message, IPayloadContext context) {
            context.enqueueWork(() -> handleCapability(message));
    }

    @OnlyIn(Dist.CLIENT)
    private static void handleCapability(SyncAuthModels message) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            YsmCaps.authModels(mc.player).ifPresent(cap -> cap.setAuthModels(message.authModels));
        }
    }
}
