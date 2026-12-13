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

public class SyncStarModels implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SyncStarModels> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(YesSteveModel.MOD_ID, "sync_star_models"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncStarModels> CODEC = new StreamCodec<>() {
        @Override
        public void encode(RegistryFriendlyByteBuf buffer, SyncStarModels message) {
            SyncStarModels.encode(message, buffer);
        }

        @Override
        public SyncStarModels decode(RegistryFriendlyByteBuf buffer) {
            return SyncStarModels.decode(buffer);
        }
    };

    @Override
    public CustomPacketPayload.Type<SyncStarModels> type() {
        return TYPE;
    }

    private final Set<ResourceLocation> starModels;

    public SyncStarModels(Set<ResourceLocation> starModels) {
        this.starModels = starModels;
    }

    public static void encode(SyncStarModels message, FriendlyByteBuf buf) {
        buf.writeVarInt(message.starModels.size());
        for (ResourceLocation modelId : message.starModels) {
            buf.writeResourceLocation(modelId);
        }
    }

    public static SyncStarModels decode(FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        Set<ResourceLocation> tmp = Sets.newHashSet();
        for (int i = 0; i < size; i++) {
            tmp.add(buf.readResourceLocation());
        }
        return new SyncStarModels(tmp);
    }

    public static void handle(SyncStarModels message, IPayloadContext context) {
            context.enqueueWork(() -> handleCapability(message));
    }

    @OnlyIn(Dist.CLIENT)
    private static void handleCapability(SyncStarModels message) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            YsmCaps.starModels(mc.player).ifPresent(cap -> cap.setStarModels(message.starModels));
        }
    }
}
