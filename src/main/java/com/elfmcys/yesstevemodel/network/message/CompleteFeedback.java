package com.elfmcys.yesstevemodel.network.message;

import com.elfmcys.yesstevemodel.client.upload.UploadManager;
import net.minecraft.network.FriendlyByteBuf;
import com.elfmcys.yesstevemodel.YesSteveModel;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;


public class CompleteFeedback implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<CompleteFeedback> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(YesSteveModel.MOD_ID, "complete_feedback"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CompleteFeedback> CODEC = new StreamCodec<>() {
        @Override
        public void encode(RegistryFriendlyByteBuf buffer, CompleteFeedback message) {
            CompleteFeedback.encode(buffer, message);
        }

        @Override
        public CompleteFeedback decode(RegistryFriendlyByteBuf buffer) {
            return CompleteFeedback.decode(buffer);
        }
    };

    @Override
    public CustomPacketPayload.Type<CompleteFeedback> type() {
        return TYPE;
    }

    public CompleteFeedback() {
    }

    public static void encode(CompleteFeedback message, FriendlyByteBuf buf) {
    }

    public static CompleteFeedback decode(FriendlyByteBuf buf) {
        return new CompleteFeedback();
    }

    public static void handle(CompleteFeedback message, IPayloadContext context) {
            context.enqueueWork(UploadManager::finishUpload);
    }
}
