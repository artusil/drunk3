package com.elfmcys.yesstevemodel.network.message;

import com.elfmcys.yesstevemodel.client.ClientModelManager;
import net.minecraft.network.FriendlyByteBuf;
import com.elfmcys.yesstevemodel.YesSteveModel;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;


public class RequestSyncModel implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<RequestSyncModel> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(YesSteveModel.MOD_ID, "request_sync_model"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RequestSyncModel> CODEC = new StreamCodec<>() {
        @Override
        public void encode(RegistryFriendlyByteBuf buffer, RequestSyncModel message) {
            RequestSyncModel.encode(message, buffer);
        }

        @Override
        public RequestSyncModel decode(RegistryFriendlyByteBuf buffer) {
            return RequestSyncModel.decode(buffer);
        }
    };

    @Override
    public CustomPacketPayload.Type<RequestSyncModel> type() {
        return TYPE;
    }

    public RequestSyncModel() {
    }

    public static void encode(RequestSyncModel message, FriendlyByteBuf buf) {
    }

    public static RequestSyncModel decode(FriendlyByteBuf buf) {
        return new RequestSyncModel();
    }

    public static void handle(RequestSyncModel message, IPayloadContext context) {
            context.enqueueWork(ClientModelManager::sendSyncModelMessage);
    }
}
