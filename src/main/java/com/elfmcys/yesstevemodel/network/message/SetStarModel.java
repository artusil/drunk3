package com.elfmcys.yesstevemodel.network.message;

import com.elfmcys.yesstevemodel.capability.YsmCaps;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import com.elfmcys.yesstevemodel.YesSteveModel;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;


public class SetStarModel implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SetStarModel> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(YesSteveModel.MOD_ID, "set_star_model"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SetStarModel> CODEC = new StreamCodec<>() {
        @Override
        public void encode(RegistryFriendlyByteBuf buffer, SetStarModel message) {
            SetStarModel.encode(buffer, message);
        }

        @Override
        public SetStarModel decode(RegistryFriendlyByteBuf buffer) {
            return SetStarModel.decode(buffer);
        }
    };

    @Override
    public CustomPacketPayload.Type<SetStarModel> type() {
        return TYPE;
    }

    private final ResourceLocation modelId;
    private final boolean isAdd;

    private SetStarModel(ResourceLocation modelId, boolean isAdd) {
        this.modelId = modelId;
        this.isAdd = isAdd;
    }

    public static SetStarModel add(ResourceLocation modelId) {
        return new SetStarModel(modelId, true);
    }

    public static SetStarModel remove(ResourceLocation modelId) {
        return new SetStarModel(modelId, false);
    }

    public static void encode(SetStarModel message, FriendlyByteBuf buf) {
        buf.writeResourceLocation(message.modelId);
        buf.writeBoolean(message.isAdd);
    }

    public static SetStarModel decode(FriendlyByteBuf buf) {
        return new SetStarModel(buf.readResourceLocation(), buf.readBoolean());
    }

    public static void handle(SetStarModel message, IPayloadContext context) {
            context.enqueueWork(() -> {
                ServerPlayer sender = (ServerPlayer) context.player();
                if (sender == null) {
                    return;
                }
                handleCapability(message, sender);
            });
    }

    private static void handleCapability(SetStarModel message, ServerPlayer sender) {
        YsmCaps.starModels(sender).ifPresent(cap -> {
            if (message.isAdd) {
                cap.addModel(message.modelId);
            } else {
                cap.removeModel(message.modelId);
            }
        });
    }
}
